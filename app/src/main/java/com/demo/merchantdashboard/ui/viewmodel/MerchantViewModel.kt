package com.demo.merchantdashboard.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.demo.merchantdashboard.data.local.MerchantDatabase
import com.demo.merchantdashboard.data.local.entity.CustomerEntity
import com.demo.merchantdashboard.data.local.entity.DisputeEntity
import com.demo.merchantdashboard.data.local.entity.DisputeWithPayment
import com.demo.merchantdashboard.data.local.entity.OwnerProfileEntity
import com.demo.merchantdashboard.data.local.entity.PaymentEntity
import com.demo.merchantdashboard.data.local.entity.PaymentWithDisputes
import com.demo.merchantdashboard.data.repository.MerchantRepository
import com.demo.merchantdashboard.util.AdminAuthHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HistoryFilterState(
    val activeTab: Int = 0, // 0 = Payments, 1 = Bank Settlements
    val dateRangeFilter: String = "All",
    val counterFilter: String = "All",
    val sourceFilter: String = "All"
)

class MerchantViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MerchantRepository
    private val authHelper = AdminAuthHelper(application)

    private val _isAdminMode = MutableStateFlow(false)
    val isAdminMode: StateFlow<Boolean> = _isAdminMode.asStateFlow()

    private val _isPasswordConfigured = MutableStateFlow(authHelper.isPasswordConfigured())
    val isPasswordConfigured: StateFlow<Boolean> = _isPasswordConfigured.asStateFlow()

    val ownerProfile: StateFlow<OwnerProfileEntity?>
    val allPaymentsWithDisputes: StateFlow<List<PaymentWithDisputes>>
    val allDisputesWithPayment: StateFlow<List<DisputeWithPayment>>
    val allCustomers: StateFlow<List<CustomerEntity>>

    private val _filterState = MutableStateFlow(HistoryFilterState())
    val filterState: StateFlow<HistoryFilterState> = _filterState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val filteredPayments: StateFlow<List<PaymentWithDisputes>>

    private val _showDisputePopup = MutableStateFlow(false)
    val showDisputePopup: StateFlow<Boolean> = _showDisputePopup.asStateFlow()

    private val _isSplashReady = MutableStateFlow(false)
    val isSplashReady: StateFlow<Boolean> = _isSplashReady.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    init {
        val db = MerchantDatabase.getInstance(application)
        repository = MerchantRepository(db.merchantDao())

        ownerProfile = repository.ownerProfile
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
        allPaymentsWithDisputes = repository.allPaymentsWithDisputes
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        allDisputesWithPayment = repository.allDisputesWithPayment
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        allCustomers = repository.allCustomers
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        filteredPayments = combine(
            allPaymentsWithDisputes,
            _filterState,
            _searchQuery
        ) { list, filters, query ->
            val q = query.trim().lowercase()
            list.filter { item ->
                val p = item.payment
                val dateOk = filters.dateRangeFilter == "All" ||
                    p.dateGroupLabel == filters.dateRangeFilter ||
                    p.dateText == filters.dateRangeFilter
                val counterOk = filters.counterFilter == "All" ||
                    p.counterName == filters.counterFilter
                val sourceOk = filters.sourceFilter == "All" ||
                    p.paymentMethod == filters.sourceFilter
                val searchOk = q.isEmpty() ||
                    p.customerName.lowercase().contains(q) ||
                    p.paymentMethod.lowercase().contains(q) ||
                    p.orderId.lowercase().contains(q) ||
                    p.transactionId.lowercase().contains(q) ||
                    p.counterName.lowercase().contains(q) ||
                    p.dateText.lowercase().contains(q) ||
                    p.status.lowercase().contains(q)
                dateOk && counterOk && sourceOk && searchOk
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        viewModelScope.launch {
            val startedAt = System.currentTimeMillis()
            val profile = repository.getOwnerProfileOnce()
            val payments = repository.getAllPaymentsOnce()
            val customers = repository.getAllCustomersOnce()
            if (profile == null && payments.isEmpty() && customers.isEmpty()) {
                seedEducationalDemoDataset()
            }
            val elapsed = System.currentTimeMillis() - startedAt
            val minSplashMs = 1550L
            if (elapsed < minSplashMs) {
                delay(minSplashMs - elapsed)
            }
            _isSplashReady.value = true
        }
    }

    fun triggerTransitionLoader(durationMs: Long = 260L) {
        viewModelScope.launch {
            _isLoading.value = true
            delay(durationMs)
            _isLoading.value = false
        }
    }

    fun setupAdminPassword(password: String): Boolean {
        val ok = authHelper.setupInitialPassword(password)
        if (ok) {
            _isPasswordConfigured.value = true
            _isAdminMode.value = true
            _statusMessage.value = "Admin password created and Admin Mode unlocked."
        }
        return ok
    }

    fun unlockAdminMode(password: String): Boolean {
        val ok = authHelper.verifyPassword(password)
        if (ok) {
            _isAdminMode.value = true
            _statusMessage.value = "Admin Panel unlocked."
        }
        return ok
    }

    fun lockAdminMode() {
        _isAdminMode.value = false
        _statusMessage.value = "Returned to Merchant View."
    }

    fun changeAdminPassword(currentPassword: String, newPassword: String): Boolean {
        val ok = authHelper.changePassword(currentPassword, newPassword)
        if (ok) {
            _statusMessage.value = "Admin password updated."
        }
        return ok
    }

    fun observePayment(paymentId: Long): Flow<PaymentWithDisputes?> =
        repository.observePayment(paymentId)

    fun observeDispute(disputeId: Long): Flow<DisputeWithPayment?> =
        repository.observeDispute(disputeId)

    fun setActiveTab(tabIndex: Int) {
        _filterState.value = _filterState.value.copy(activeTab = tabIndex)
    }

    fun setDateRangeFilter(value: String) {
        _filterState.value = _filterState.value.copy(dateRangeFilter = value)
    }

    fun setCounterFilter(value: String) {
        _filterState.value = _filterState.value.copy(counterFilter = value)
    }

    fun setSourceFilter(value: String) {
        _filterState.value = _filterState.value.copy(sourceFilter = value)
    }

    fun setSearchQuery(value: String) {
        _searchQuery.value = value
    }

    fun openDisputePopup() {
        _showDisputePopup.value = true
    }

    fun dismissDisputePopup() {
        _showDisputePopup.value = false
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun notifyMessage(msg: String) {
        _statusMessage.value = msg
    }

    fun saveOwnerProfile(profile: OwnerProfileEntity, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveOwnerProfile(profile)
            _statusMessage.value = "Merchant profile saved locally."
            onDone()
        }
    }

    fun savePayment(payment: PaymentEntity, onDone: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.savePayment(payment)
            _statusMessage.value = "Payment record saved locally."
            onDone(id)
        }
    }

    fun updatePaymentStatus(payment: PaymentEntity, newStatus: String) {
        viewModelScope.launch {
            repository.savePayment(payment.copy(status = newStatus))
            _statusMessage.value = "Payment status updated to $newStatus."
        }
    }

    fun deletePayment(paymentId: Long, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deletePayment(paymentId)
            _statusMessage.value = "Payment deleted."
            onDone()
        }
    }

    fun saveDispute(dispute: DisputeEntity, onDone: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.saveDispute(dispute)
            _statusMessage.value = "Dispute record saved locally."
            onDone(id)
        }
    }

    fun updateDisputeStatus(dispute: DisputeEntity, newStatus: String) {
        viewModelScope.launch {
            repository.saveDispute(dispute.copy(status = newStatus))
            _statusMessage.value = "Dispute status updated to $newStatus."
        }
    }

    fun deleteDispute(disputeId: Long, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteDispute(disputeId)
            _statusMessage.value = "Dispute deleted."
            onDone()
        }
    }

    fun saveCustomer(customer: CustomerEntity, onDone: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.saveCustomer(customer)
            _statusMessage.value = "Customer record saved locally."
            onDone(id)
        }
    }

    fun deleteCustomer(customerId: Long, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteCustomer(customerId)
            _statusMessage.value = "Customer deleted."
            onDone()
        }
    }

    fun attachInvoiceToDispute(dispute: DisputeEntity, fileName: String) {
        viewModelScope.launch {
            repository.saveDispute(
                dispute.copy(
                    invoiceFileName = fileName,
                    status = "Invoice Uploaded"
                )
            )
            _statusMessage.value = "Simulated invoice uploaded: $fileName"
        }
    }

    fun exportBackup(onJsonReady: (String) -> Unit) {
        viewModelScope.launch {
            val json = repository.exportBackupJson()
            onJsonReady(json)
            _statusMessage.value = "Backup JSON prepared."
        }
    }

    fun restoreBackup(json: String, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.restoreFromBackupJson(json)
                delay(420L)
                _statusMessage.value = "Local database restored from backup."
                onDone(true)
            } catch (e: Exception) {
                _statusMessage.value = "Invalid backup file: ${e.message}"
                onDone(false)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearAllRecords() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.clearAllRecords()
                delay(420L)
                _statusMessage.value = "All local records cleared."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadSampleDemoDataset() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                seedEducationalDemoDataset()
                delay(450L)
                _statusMessage.value = "Sample educational dataset restored locally."
            } finally {
                _isLoading.value = false
            }
        }
    }

    private suspend fun seedEducationalDemoDataset() {
        val now = System.currentTimeMillis()
        val profile = OwnerProfileEntity(
            id = 1,
            ownerName = "Sanjay Kumar Panth",
            businessName = "Panth General Store",
            shopAddress = "Shop: 1, Bhopal Mandi, Bhanpur, Bhopal, MP",
            mobileNumber = "9800000098",
            cashbackAmount = 200.0,
            bankSettlementName = "CANARA BANK",
            bankAccountLast4 = "7857",
            defaultCounterName = "PAYTM_POS"
        )

        val customers = listOf(
            CustomerEntity(1L, "Deepak Kumar Singh", "DEEPAK K S", "sabi***i05@oksbi", "9800000098", "Disputed sample payment", now - 40000L),
            CustomerEntity(2L, "Mahendiraza Ari", "Mahendiraza Ari...", "mahi***21@okaxis", "9700000012", "Regular grocery buyer", now - 60000L),
            CustomerEntity(3L, "Asip Ikbal", "Asip Ikbal", "asip***44@upi", "9100000044", "Daily counter buyer", now - 50000L),
            CustomerEntity(4L, "Vishnubhai Dev", "Vishnubhai Dev...", "vish***85@paytm", "9600000085", "Walk-in customer", now - 30000L),
            CustomerEntity(5L, "Nissar Ahmad R", "Nissar Ahmad R...", "niss***30@ybl", "9500000030", "Monthly supply customer", now - 20000L),
            CustomerEntity(6L, "Abul Basar Molla", "Abul Basar Molla", "abul***19@okicici", "9900000019", "Counter customer", now - 10000L)
        )

        val payments = listOf(
            PaymentEntity(
                id = 6L,
                customerName = "Mahendiraza Ari...",
                paymentAmount = 9.97,
                settledAmount = 9.97,
                dateText = "13 November 2026",
                timeText = "03:15 PM",
                dateGroupLabel = "13 Nov 2026",
                paymentMethod = "Bank Account",
                paymentAppLabel = "Paid Using UPI",
                upiIdMasked = "mahi***21@okaxis",
                orderId = "SBI...110fa1",
                transactionId = "202...110011",
                rrn = "631...764811",
                counterName = "PAYTM_POS",
                settlementDate = "13 Nov 2026",
                settlementReference = "631...303511",
                settledVia = "Paytm",
                comment = "1545Mahe",
                responseCode = "01",
                status = "Settled",
                createdAtMillis = now
            ),
            PaymentEntity(
                id = 5L,
                customerName = "Asip Ikbal",
                paymentAmount = 49.92,
                settledAmount = 49.92,
                dateText = "13 November 2026",
                timeText = "03:15 PM",
                dateGroupLabel = "13 Nov 2026",
                paymentMethod = "Bank Account",
                paymentAppLabel = "Paid Using UPI",
                upiIdMasked = "asip***44@upi",
                orderId = "SBI...220fa2",
                transactionId = "202...220022",
                rrn = "631...764812",
                counterName = "PAYTM_POS",
                settlementDate = "13 Nov 2026",
                settlementReference = "631...303512",
                settledVia = "Paytm",
                comment = "1545Asip",
                responseCode = "01",
                status = "Settled",
                createdAtMillis = now - 5000L
            ),
            PaymentEntity(
                id = 1L,
                customerName = "Deepak Kumar Singh",
                paymentAmount = 9998.99,
                settledAmount = 9998.99,
                dateText = "13 November 2026",
                timeText = "03:15 PM",
                dateGroupLabel = "13 Nov 2026",
                paymentMethod = "UPI",
                paymentAppLabel = "Paid Using Google Pay",
                upiIdMasked = "sabi***i05@oksbi",
                orderId = "SBI...510fa2",
                transactionId = "202...819226",
                rrn = "631...764823",
                counterName = "PAYTM_POS",
                settlementDate = "13 Nov 2026",
                settlementReference = "631...303579",
                settledVia = "Paytm",
                comment = "1545Vvic",
                responseCode = "01",
                status = "Disputed",
                createdAtMillis = now - 10000L
            ),
            PaymentEntity(
                id = 4L,
                customerName = "Vishnubhai Dev...",
                paymentAmount = 29.97,
                settledAmount = 29.97,
                dateText = "13 November 2026",
                timeText = "03:15 PM",
                dateGroupLabel = "13 Nov 2026",
                paymentMethod = "Bank Account",
                paymentAppLabel = "Paid Using UPI",
                upiIdMasked = "vish***85@paytm",
                orderId = "SBI...330fa3",
                transactionId = "202...330033",
                rrn = "631...764813",
                counterName = "PAYTM_POS",
                settlementDate = "13 Nov 2026",
                settlementReference = "631...303513",
                settledVia = "Paytm",
                comment = "1545Vish",
                responseCode = "01",
                status = "Settled",
                createdAtMillis = now - 15000L
            ),
            PaymentEntity(
                id = 3L,
                customerName = "Nissar Ahmad R...",
                paymentAmount = 69.99,
                settledAmount = 69.99,
                dateText = "13 November 2026",
                timeText = "03:15 PM",
                dateGroupLabel = "13 Nov 2026",
                paymentMethod = "Bank Account",
                paymentAppLabel = "Paid Using UPI",
                upiIdMasked = "niss***30@ybl",
                orderId = "SBI...440fa4",
                transactionId = "202...440044",
                rrn = "631...764814",
                counterName = "PAYTM_POS",
                settlementDate = "13 Nov 2026",
                settlementReference = "631...303514",
                settledVia = "Paytm",
                comment = "1545Niss",
                responseCode = "01",
                status = "Settled",
                createdAtMillis = now - 20000L
            ),
            PaymentEntity(
                id = 2L,
                customerName = "Abul Basar Molla",
                paymentAmount = 49.93,
                settledAmount = 49.93,
                dateText = "13 November 2026",
                timeText = "03:14 PM",
                dateGroupLabel = "13 Nov 2026",
                paymentMethod = "Bank Account",
                paymentAppLabel = "Paid Using UPI",
                upiIdMasked = "abul***19@okicici",
                orderId = "SBI...550fa5",
                transactionId = "202...550055",
                rrn = "631...764815",
                counterName = "PAYTM_POS",
                settlementDate = "13 Nov 2026",
                settlementReference = "631...303515",
                settledVia = "Paytm",
                comment = "1545Abul",
                responseCode = "01",
                status = "Settled",
                createdAtMillis = now - 25000L
            )
        )

        val disputes = listOf(
            DisputeEntity(
                id = 1L,
                paymentId = 1L,
                customerName = "DEEPAK K S",
                customerFullName = "DEEPAK KUMAR  SINGH",
                disputeAmount = 9998.99,
                disputeDate = "03 Dec 2026",
                disputeTime = "09:13 am",
                paymentDate = "13 Nov 2026",
                disputeIdCode = "....... 059226",
                transactionIdRef = "....... 819226",
                dueDate = "2026-12-10 23:59:59",
                dueDateDisplay = "09 Dec 2026",
                status = "New Dispute",
                comment = "Invoice requested for transaction defense",
                invoiceFileName = null,
                createdAtMillis = now - 3000L
            )
        )

        repository.replaceAllData(
            profile = profile,
            payments = payments,
            disputes = disputes,
            customers = customers
        )
    }
}
