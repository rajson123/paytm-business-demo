package com.demo.merchantdashboard.data.repository

import com.demo.merchantdashboard.data.backup.BackupManager
import com.demo.merchantdashboard.data.local.dao.MerchantDao
import com.demo.merchantdashboard.data.local.entity.CustomerEntity
import com.demo.merchantdashboard.data.local.entity.DisputeEntity
import com.demo.merchantdashboard.data.local.entity.DisputeWithPayment
import com.demo.merchantdashboard.data.local.entity.OwnerProfileEntity
import com.demo.merchantdashboard.data.local.entity.PaymentEntity
import com.demo.merchantdashboard.data.local.entity.PaymentWithDisputes
import kotlinx.coroutines.flow.Flow

class MerchantRepository(private val dao: MerchantDao) {

    val ownerProfile: Flow<OwnerProfileEntity?> = dao.observeOwnerProfile()
    val allPaymentsWithDisputes: Flow<List<PaymentWithDisputes>> = dao.observeAllPaymentsWithDisputes()
    val allDisputesWithPayment: Flow<List<DisputeWithPayment>> = dao.observeAllDisputesWithPayment()
    val allCustomers: Flow<List<CustomerEntity>> = dao.observeAllCustomers()

    fun observePayment(paymentId: Long): Flow<PaymentWithDisputes?> =
        dao.observePaymentWithDisputes(paymentId)

    fun observeDispute(disputeId: Long): Flow<DisputeWithPayment?> =
        dao.observeDisputeWithPayment(disputeId)

    suspend fun getOwnerProfileOnce(): OwnerProfileEntity? = dao.getOwnerProfileOnce()
    suspend fun getAllPaymentsOnce(): List<PaymentEntity> = dao.getAllPaymentsOnce()
    suspend fun getAllCustomersOnce(): List<CustomerEntity> = dao.getAllCustomersOnce()

    suspend fun saveOwnerProfile(profile: OwnerProfileEntity) {
        dao.upsertOwnerProfile(profile.copy(id = 1))
    }

    suspend fun savePayment(payment: PaymentEntity): Long {
        return if (payment.id == 0L) {
            dao.insertPayment(payment)
        } else {
            dao.updatePayment(payment)
            payment.id
        }
    }

    suspend fun deletePayment(paymentId: Long) {
        dao.deletePaymentById(paymentId)
    }

    suspend fun saveDispute(dispute: DisputeEntity): Long {
        return if (dispute.id == 0L) {
            dao.insertDispute(dispute)
        } else {
            dao.updateDispute(dispute)
            dispute.id
        }
    }

    suspend fun deleteDispute(disputeId: Long) {
        dao.deleteDisputeById(disputeId)
    }

    suspend fun saveCustomer(customer: CustomerEntity): Long {
        return if (customer.id == 0L) {
            dao.insertCustomer(customer)
        } else {
            dao.updateCustomer(customer)
            customer.id
        }
    }

    suspend fun deleteCustomer(customerId: Long) {
        dao.deleteCustomerById(customerId)
    }

    suspend fun replaceAllData(
        profile: OwnerProfileEntity?,
        payments: List<PaymentEntity>,
        disputes: List<DisputeEntity>,
        customers: List<CustomerEntity>
    ) {
        dao.replaceAllData(profile = profile, payments = payments, disputes = disputes, customers = customers)
    }

    suspend fun exportBackupJson(): String {
        val profile = dao.getOwnerProfileOnce()
        val payments = dao.getAllPaymentsOnce()
        val disputes = dao.getAllDisputesOnce()
        val customers = dao.getAllCustomersOnce()
        return BackupManager.exportToJson(profile, payments, disputes, customers)
    }

    suspend fun restoreFromBackupJson(json: String) {
        val payload = BackupManager.importFromJson(json)
        dao.replaceAllData(
            profile = payload.profile,
            payments = payload.payments,
            disputes = payload.disputes,
            customers = payload.customers
        )
    }

    suspend fun clearAllRecords() {
        dao.replaceAllData(
            profile = null,
            payments = emptyList(),
            disputes = emptyList(),
            customers = emptyList()
        )
    }
}
