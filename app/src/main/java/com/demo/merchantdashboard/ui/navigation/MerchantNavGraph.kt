package com.demo.merchantdashboard.ui.navigation

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.demo.merchantdashboard.ui.components.FiveDotLoaderOverlay
import com.demo.merchantdashboard.ui.components.FiveDotLoaderScreen
import com.demo.merchantdashboard.ui.screens.AdminCustomerManagementScreen
import com.demo.merchantdashboard.ui.screens.AdminDashboardScreen
import com.demo.merchantdashboard.ui.screens.AdminDisputeManagementScreen
import com.demo.merchantdashboard.ui.screens.AdminLoginScreen
import com.demo.merchantdashboard.ui.screens.AdminTransactionManagementScreen
import com.demo.merchantdashboard.ui.screens.AllDisputesListScreen
import com.demo.merchantdashboard.ui.screens.BankSettlementsScreen
import com.demo.merchantdashboard.ui.screens.CashbackScreen
import com.demo.merchantdashboard.ui.screens.CustomerEntryFormScreen
import com.demo.merchantdashboard.ui.screens.DisputeEntryFormScreen
import com.demo.merchantdashboard.ui.screens.MerchantDashboardScreen
import com.demo.merchantdashboard.ui.screens.MerchantMenuDrawerOverlay
import com.demo.merchantdashboard.ui.screens.MerchantPaymentHistoryScreen
import com.demo.merchantdashboard.ui.screens.MerchantProfileScreen
import com.demo.merchantdashboard.ui.screens.NotificationsScreen
import com.demo.merchantdashboard.ui.screens.OffersScreen
import com.demo.merchantdashboard.ui.screens.OwnerProfileFormScreen
import com.demo.merchantdashboard.ui.screens.PaymentDetailsEditFormScreen
import com.demo.merchantdashboard.ui.screens.PaymentDetailsScreen
import com.demo.merchantdashboard.ui.screens.PaymentDisputedScreen
import com.demo.merchantdashboard.ui.screens.PaymentEntryFormScreen
import com.demo.merchantdashboard.ui.screens.PaymentInformationScreen
import com.demo.merchantdashboard.ui.screens.QrPaymentScreen
import com.demo.merchantdashboard.ui.screens.ReferAndWinScreen
import com.demo.merchantdashboard.ui.screens.SplashScreen
import com.demo.merchantdashboard.ui.screens.SupportScreen
import com.demo.merchantdashboard.ui.viewmodel.MerchantViewModel
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.InputStreamReader

private sealed interface LoadableState<out T> {
    data object Loading : LoadableState<Nothing>
    data class Loaded<T>(val data: T) : LoadableState<T>
}

object Routes {
    const val SPLASH = "splash"
    const val DASHBOARD = "dashboard"
    const val PAYMENT_HISTORY = "payment_history"
    const val PAYMENT_INFO = "payment_info/{paymentId}"
    const val PAYMENT_DETAILS = "payment_details/{paymentId}"
    const val PAYMENT_DISPUTED = "payment_disputed/{disputeId}"
    const val ALL_DISPUTES = "all_disputes"
    const val BANK_SETTLEMENTS = "bank_settlements"
    const val MERCHANT_PROFILE = "merchant_profile"
    const val QR_PAYMENT = "qr_payment"
    const val NOTIFICATIONS = "notifications"
    const val OFFERS = "offers"
    const val CASHBACK = "cashback"
    const val REFER_WIN = "refer_win"
    const val SUPPORT = "support"
    const val ADMIN_LOGIN = "admin_login"
    const val ADMIN_DASHBOARD = "admin_dashboard"
    const val ADMIN_TRANSACTIONS = "admin_transactions"
    const val ADMIN_DISPUTES = "admin_disputes"
    const val ADMIN_CUSTOMERS = "admin_customers"
    const val PROFILE_FORM = "profile_form"
    const val PAYMENT_FORM = "payment_form?paymentId={paymentId}"
    const val PAYMENT_DETAILS_EDIT = "payment_details_edit/{paymentId}"
    const val DISPUTE_FORM = "dispute_form?disputeId={disputeId}&paymentId={paymentId}"
    const val CUSTOMER_FORM = "customer_form?customerId={customerId}"

    fun paymentInfo(id: Long) = "payment_info/$id"
    fun paymentDetails(id: Long) = "payment_details/$id"
    fun paymentDisputed(id: Long) = "payment_disputed/$id"
    fun paymentForm(id: Long? = null) = if (id == null) "payment_form" else "payment_form?paymentId=$id"
    fun paymentDetailsEdit(id: Long) = "payment_details_edit/$id"
    fun customerForm(id: Long? = null) = if (id == null) "customer_form" else "customer_form?customerId=$id"
    fun disputeForm(disputeId: Long? = null, paymentId: Long? = null): String {
        val params = mutableListOf<String>()
        if (disputeId != null) params.add("disputeId=$disputeId")
        if (paymentId != null) params.add("paymentId=$paymentId")
        return if (params.isEmpty()) "dispute_form" else "dispute_form?${params.joinToString("&")}"
    }
}

@Composable
fun MerchantNavGraph(viewModel: MerchantViewModel = viewModel()) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val isAdminMode by viewModel.isAdminMode.collectAsStateWithLifecycle()
    val isPasswordConfigured by viewModel.isPasswordConfigured.collectAsStateWithLifecycle()
    val ownerProfile by viewModel.ownerProfile.collectAsStateWithLifecycle()
    val allPayments by viewModel.allPaymentsWithDisputes.collectAsStateWithLifecycle()
    val filteredPayments by viewModel.filteredPayments.collectAsStateWithLifecycle()
    val allDisputes by viewModel.allDisputesWithPayment.collectAsStateWithLifecycle()
    val allCustomers by viewModel.allCustomers.collectAsStateWithLifecycle()
    val filterState by viewModel.filterState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val showDisputePopup by viewModel.showDisputePopup.collectAsStateWithLifecycle()
    val isSplashReady by viewModel.isSplashReady.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    var showDrawer by remember { mutableStateOf(false) }
    var pendingInvoiceDisputeId by remember { mutableStateOf<Long?>(null) }

    fun notify(msg: String) {
        scope.launch { snackbarHostState.showSnackbar(msg) }
    }

    fun navigateWithLoader(route: String) {
        viewModel.triggerTransitionLoader(240L)
        navController.navigate(route)
    }

    fun openAdminArea() {
        if (isAdminMode) {
            navigateWithLoader(Routes.ADMIN_DASHBOARD)
        } else {
            navController.navigate(Routes.ADMIN_LOGIN)
        }
    }

    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    val invoicePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        val disputeId = pendingInvoiceDisputeId
        if (uri != null && disputeId != null) {
            val fileName = queryFileName(context, uri) ?: "demo_invoice.pdf"
            val targetDispute = allDisputes.firstOrNull { it.dispute.id == disputeId }?.dispute
            if (targetDispute != null) {
                viewModel.attachInvoiceToDispute(targetDispute, fileName)
            }
        }
        pendingInvoiceDisputeId = null
    }

    val backupExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.exportBackup { json ->
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
            }
        }
    }

    val backupRestoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val content = context.contentResolver.openInputStream(uri)?.use { input ->
                BufferedReader(InputStreamReader(input)).readText()
            }
            if (!content.isNullOrBlank()) {
                viewModel.restoreBackup(content)
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = Routes.SPLASH,
                enterTransition = { fadeIn(animationSpec = tween(220)) },
                exitTransition = { fadeOut(animationSpec = tween(180)) },
                popEnterTransition = { fadeIn(animationSpec = tween(220)) },
                popExitTransition = { fadeOut(animationSpec = tween(180)) }
            ) {
                composable(Routes.SPLASH) {
                    SplashScreen(
                        isDataReady = isSplashReady,
                        onSplashFinished = {
                            navController.navigate(Routes.DASHBOARD) {
                                popUpTo(Routes.SPLASH) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Routes.DASHBOARD) {
                    MerchantDashboardScreen(
                        ownerProfile = ownerProfile,
                        payments = allPayments,
                        disputes = allDisputes.map { it.dispute },
                        showDisputePopup = showDisputePopup,
                        isAdminMode = isAdminMode,
                        onOpenMenu = { showDrawer = true },
                        onOpenProfile = { navController.navigate(Routes.MERCHANT_PROFILE) },
                        onOpenSearchPayments = { navigateWithLoader(Routes.PAYMENT_HISTORY) },
                        onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                        onOpenDisputePopup = { viewModel.openDisputePopup() },
                        onDismissDisputePopup = { viewModel.dismissDisputePopup() },
                        onUploadInvoiceFromPopup = { disputeId ->
                            viewModel.dismissDisputePopup()
                            navigateWithLoader(Routes.paymentDisputed(disputeId))
                        },
                        onViewAllPayments = { navigateWithLoader(Routes.PAYMENT_HISTORY) },
                        onOpenQrScreen = { navController.navigate(Routes.QR_PAYMENT) },
                        onSharePaymentLink = {
                            notify("Payment link copied to share with customers.")
                        },
                        onOpenBankSettlements = { navigateWithLoader(Routes.BANK_SETTLEMENTS) },
                        onOpenOffers = { navController.navigate(Routes.OFFERS) },
                        onOpenCashback = { navController.navigate(Routes.CASHBACK) },
                        onOpenReferAndWin = { navController.navigate(Routes.REFER_WIN) },
                        onOpenSupport = { navController.navigate(Routes.SUPPORT) }
                    )
                }

            composable(Routes.PAYMENT_HISTORY) {
                MerchantPaymentHistoryScreen(
                    ownerProfile = ownerProfile,
                    payments = filteredPayments,
                    allPaymentsRaw = allPayments,
                    disputes = allDisputes,
                    filterState = filterState,
                    searchQuery = searchQuery,
                    isAdminMode = isAdminMode,
                    onBack = { navController.popBackStack() },
                    onExportBackup = {
                        backupExportLauncher.launch("merchant_demo_backup.json")
                    },
                    onTabChange = { viewModel.setActiveTab(it) },
                    onDateFilterChange = { viewModel.setDateRangeFilter(it) },
                    onCounterFilterChange = { viewModel.setCounterFilter(it) },
                    onSourceFilterChange = { viewModel.setSourceFilter(it) },
                    onSearchQueryChange = { viewModel.setSearchQuery(it) },
                    onOpenPaymentInfo = { paymentId ->
                        navigateWithLoader(Routes.paymentInfo(paymentId))
                    },
                    onOpenDisputeDetails = { disputeId ->
                        navigateWithLoader(Routes.paymentDisputed(disputeId))
                    },
                    onAddPayment = { navController.navigate(Routes.paymentForm()) },
                    onEditPayment = { paymentId ->
                        navController.navigate(Routes.paymentForm(paymentId))
                    },
                    onDeletePayment = { paymentId ->
                        viewModel.deletePayment(paymentId)
                    },
                    onUploadDisputeInvoice = { disputeId ->
                        navigateWithLoader(Routes.paymentDisputed(disputeId))
                    },
                    onDemoLoanClick = { navController.navigate(Routes.OFFERS) },
                    onOpenAdminHub = { openAdminArea() }
                )
            }

            composable(
                route = Routes.PAYMENT_INFO,
                arguments = listOf(navArgument("paymentId") { type = NavType.LongType })
            ) { backStackEntry ->
                val paymentId = backStackEntry.arguments?.getLong("paymentId") ?: 0L
                val paymentState by remember(paymentId) {
                    viewModel.observePayment(paymentId).map { LoadableState.Loaded(it) }
                }.collectAsStateWithLifecycle(initialValue = LoadableState.Loading)

                when (val state = paymentState) {
                    LoadableState.Loading -> FiveDotLoaderScreen()
                    is LoadableState.Loaded -> {
                        PaymentInformationScreen(
                            paymentWithDisputes = state.data,
                            ownerProfile = ownerProfile,
                            isAdminMode = isAdminMode,
                            onBack = { navController.popBackStack() },
                            onEditPayment = { id -> navController.navigate(Routes.paymentForm(id)) },
                            onOpenPaymentDetails = { id -> navigateWithLoader(Routes.paymentDetails(id)) },
                            onOpenDisputeDetails = { disputeId ->
                                navigateWithLoader(Routes.paymentDisputed(disputeId))
                            },
                            onAddDisputeForPayment = { id ->
                                navController.navigate(Routes.disputeForm(paymentId = id))
                            },
                            onRefundClicked = {
                                notify("Educational Simulation: Customer refund is simulated locally.")
                            },
                            onOpenSupport = { navController.navigate(Routes.SUPPORT) },
                            onOpenAdminHub = { openAdminArea() }
                        )
                    }
                }
            }

            composable(
                route = Routes.PAYMENT_DETAILS,
                arguments = listOf(navArgument("paymentId") { type = NavType.LongType })
            ) { backStackEntry ->
                val paymentId = backStackEntry.arguments?.getLong("paymentId") ?: 0L
                val paymentState by remember(paymentId) {
                    viewModel.observePayment(paymentId).map { LoadableState.Loaded(it) }
                }.collectAsStateWithLifecycle(initialValue = LoadableState.Loading)

                when (val state = paymentState) {
                    LoadableState.Loading -> FiveDotLoaderScreen()
                    is LoadableState.Loaded -> {
                        val paymentWithDisputes = state.data
                        val hasActiveDispute = paymentWithDisputes?.disputes?.any {
                            !it.status.equals("Resolved", ignoreCase = true) &&
                                !it.status.equals("Closed", ignoreCase = true)
                        } == true

                        PaymentDetailsScreen(
                            payment = paymentWithDisputes?.payment,
                            hasActiveDispute = hasActiveDispute,
                            isAdminMode = isAdminMode,
                            onBack = { navController.popBackStack() },
                            onEditDetails = { id -> navController.navigate(Routes.paymentDetailsEdit(id)) },
                            onCopied = { value -> notify("$value\nCopied") },
                            onOpenAdminHub = { openAdminArea() }
                        )
                    }
                }
            }

            composable(
                route = Routes.PAYMENT_DISPUTED,
                arguments = listOf(navArgument("disputeId") { type = NavType.LongType })
            ) { backStackEntry ->
                val disputeId = backStackEntry.arguments?.getLong("disputeId") ?: 0L
                val disputeState by remember(disputeId) {
                    viewModel.observeDispute(disputeId).map { LoadableState.Loaded(it) }
                }.collectAsStateWithLifecycle(initialValue = LoadableState.Loading)

                when (val state = disputeState) {
                    LoadableState.Loading -> FiveDotLoaderScreen()
                    is LoadableState.Loaded -> {
                        PaymentDisputedScreen(
                            disputeWithPayment = state.data,
                            isAdminMode = isAdminMode,
                            onBack = { navController.popBackStack() },
                            onEditDispute = { id -> navController.navigate(Routes.disputeForm(disputeId = id)) },
                            onDeleteDispute = { id ->
                                viewModel.deleteDispute(id) { navController.popBackStack() }
                            },
                            onViewPaymentDetails = { paymentId ->
                                navigateWithLoader(Routes.paymentDetails(paymentId))
                            },
                            onViewAllDisputes = { navigateWithLoader(Routes.ALL_DISPUTES) },
                            onUploadInvoice = { id ->
                                pendingInvoiceDisputeId = id
                                invoicePicker.launch(arrayOf("application/pdf", "image/*"))
                            },
                            onCopied = { value -> notify("$value\nCopied") },
                            onOpenAdminHub = { openAdminArea() }
                        )
                    }
                }
            }

            composable(Routes.ALL_DISPUTES) {
                AllDisputesListScreen(
                    disputes = allDisputes,
                    isAdminMode = isAdminMode,
                    onBack = { navController.popBackStack() },
                    onOpenDispute = { id -> navController.navigate(Routes.paymentDisputed(id)) },
                    onAddDispute = { navController.navigate(Routes.disputeForm()) },
                    onEditDispute = { id -> navController.navigate(Routes.disputeForm(disputeId = id)) },
                    onDeleteDispute = { id -> viewModel.deleteDispute(id) }
                )
            }

            composable(Routes.BANK_SETTLEMENTS) {
                BankSettlementsScreen(
                    ownerProfile = ownerProfile,
                    payments = allPayments,
                    onBack = { navController.popBackStack() },
                    onOpenPaymentInfo = { paymentId -> navController.navigate(Routes.paymentInfo(paymentId)) },
                    onOpenDisputeDetails = { disputeId -> navController.navigate(Routes.paymentDisputed(disputeId)) },
                    onExportStatement = { backupExportLauncher.launch("merchant_settlement_demo.json") }
                )
            }

            composable(Routes.MERCHANT_PROFILE) {
                MerchantProfileScreen(
                    ownerProfile = ownerProfile,
                    isAdminMode = isAdminMode,
                    onBack = { navController.popBackStack() },
                    onEditProfile = { navController.navigate(Routes.PROFILE_FORM) },
                    onOpenAdminLogin = { openAdminArea() }
                )
            }

            composable(Routes.QR_PAYMENT) {
                QrPaymentScreen(
                    ownerProfile = ownerProfile,
                    onBack = { navController.popBackStack() },
                    onShareSimulated = { notify("Educational QR preview link copied.") }
                )
            }

            composable(Routes.NOTIFICATIONS) {
                NotificationsScreen(
                    disputes = allDisputes,
                    payments = allPayments,
                    onBack = { navController.popBackStack() },
                    onOpenDisputeDetails = { disputeId -> navController.navigate(Routes.paymentDisputed(disputeId)) },
                    onOpenPaymentInfo = { paymentId -> navController.navigate(Routes.paymentInfo(paymentId)) }
                )
            }

            composable(Routes.OFFERS) {
                OffersScreen(
                    onBack = { navController.popBackStack() },
                    onNotify = { notify(it) }
                )
            }

            composable(Routes.CASHBACK) {
                CashbackScreen(
                    ownerProfile = ownerProfile,
                    payments = allPayments,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.REFER_WIN) {
                ReferAndWinScreen(
                    ownerProfile = ownerProfile,
                    onBack = { navController.popBackStack() },
                    onNotify = { notify(it) }
                )
            }

            composable(Routes.SUPPORT) {
                SupportScreen(
                    disputes = allDisputes,
                    onBack = { navController.popBackStack() },
                    onOpenDisputesList = { navController.navigate(Routes.ALL_DISPUTES) },
                    onNotify = { notify(it) }
                )
            }

            composable(Routes.ADMIN_LOGIN) {
                AdminLoginScreen(
                    isPasswordConfigured = isPasswordConfigured,
                    onSetupPassword = { pwd -> viewModel.setupAdminPassword(pwd) },
                    onVerifyPassword = { pwd -> viewModel.unlockAdminMode(pwd) },
                    onAuthSuccess = {
                        navController.navigate(Routes.ADMIN_DASHBOARD) {
                            popUpTo(Routes.ADMIN_LOGIN) { inclusive = true }
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.ADMIN_DASHBOARD) {
                if (!isAdminMode) {
                    LaunchedEffect(Unit) {
                        navController.navigate(Routes.ADMIN_LOGIN) {
                            popUpTo(Routes.ADMIN_DASHBOARD) { inclusive = true }
                        }
                    }
                } else {
                    AdminDashboardScreen(
                        ownerProfile = ownerProfile,
                        payments = allPayments,
                        disputes = allDisputes,
                        customers = allCustomers,
                        onBackToMerchant = {
                            navController.popBackStack(Routes.DASHBOARD, inclusive = false)
                        },
                        onLockAndReturn = {
                            viewModel.lockAdminMode()
                            navController.popBackStack(Routes.DASHBOARD, inclusive = false)
                        },
                        onEditProfile = { navController.navigate(Routes.PROFILE_FORM) },
                        onOpenTransactions = { navController.navigate(Routes.ADMIN_TRANSACTIONS) },
                        onOpenDisputes = { navController.navigate(Routes.ADMIN_DISPUTES) },
                        onOpenCustomers = { navController.navigate(Routes.ADMIN_CUSTOMERS) },
                        onAddPayment = { navController.navigate(Routes.paymentForm()) },
                        onAddDispute = { navController.navigate(Routes.disputeForm()) },
                        onAddCustomer = { navController.navigate(Routes.customerForm()) },
                        onResetSampleData = { viewModel.loadSampleDemoDataset() },
                        onExportBackup = {
                            backupExportLauncher.launch("merchant_demo_backup.json")
                        },
                        onRestoreBackup = {
                            backupRestoreLauncher.launch(arrayOf("application/json"))
                        },
                        onClearAll = { viewModel.clearAllRecords() },
                        onChangePassword = { old, new -> viewModel.changeAdminPassword(old, new) }
                    )
                }
            }

            composable(Routes.ADMIN_TRANSACTIONS) {
                if (!isAdminMode) {
                    LaunchedEffect(Unit) { navController.navigate(Routes.ADMIN_LOGIN) }
                } else {
                    AdminTransactionManagementScreen(
                        payments = allPayments,
                        onBack = { navController.popBackStack() },
                        onAddPayment = { navController.navigate(Routes.paymentForm()) },
                        onEditPayment = { id -> navController.navigate(Routes.paymentForm(id)) },
                        onEditPaymentDetails = { id -> navController.navigate(Routes.paymentDetailsEdit(id)) },
                        onUpdatePaymentStatus = { payment, status -> viewModel.updatePaymentStatus(payment, status) },
                        onDeletePayment = { id -> viewModel.deletePayment(id) }
                    )
                }
            }

            composable(Routes.ADMIN_DISPUTES) {
                if (!isAdminMode) {
                    LaunchedEffect(Unit) { navController.navigate(Routes.ADMIN_LOGIN) }
                } else {
                    AdminDisputeManagementScreen(
                        disputes = allDisputes,
                        onBack = { navController.popBackStack() },
                        onAddDispute = { navController.navigate(Routes.disputeForm()) },
                        onEditDispute = { id -> navController.navigate(Routes.disputeForm(disputeId = id)) },
                        onUpdateDisputeStatus = { dispute, status -> viewModel.updateDisputeStatus(dispute, status) },
                        onDeleteDispute = { id -> viewModel.deleteDispute(id) },
                        onOpenDisputeDetails = { id -> navController.navigate(Routes.paymentDisputed(id)) }
                    )
                }
            }

            composable(Routes.ADMIN_CUSTOMERS) {
                if (!isAdminMode) {
                    LaunchedEffect(Unit) { navController.navigate(Routes.ADMIN_LOGIN) }
                } else {
                    AdminCustomerManagementScreen(
                        customers = allCustomers,
                        onBack = { navController.popBackStack() },
                        onAddCustomer = { navController.navigate(Routes.customerForm()) },
                        onEditCustomer = { id -> navController.navigate(Routes.customerForm(id)) },
                        onDeleteCustomer = { id -> viewModel.deleteCustomer(id) }
                    )
                }
            }

            composable(
                route = Routes.CUSTOMER_FORM,
                arguments = listOf(
                    navArgument("customerId") {
                        type = NavType.LongType
                        defaultValue = -1L
                    }
                )
            ) { backStackEntry ->
                if (!isAdminMode) {
                    LaunchedEffect(Unit) { navController.navigate(Routes.ADMIN_LOGIN) }
                } else {
                    val customerId = backStackEntry.arguments?.getLong("customerId") ?: -1L
                    val existing = allCustomers.firstOrNull { it.id == customerId }
                    CustomerEntryFormScreen(
                        existingCustomer = existing,
                        onSave = { customer ->
                            viewModel.saveCustomer(customer) { navController.popBackStack() }
                        },
                        onCancel = { navController.popBackStack() }
                    )
                }
            }

            composable(Routes.PROFILE_FORM) {
                if (!isAdminMode) {
                    LaunchedEffect(Unit) { navController.navigate(Routes.ADMIN_LOGIN) }
                } else {
                    OwnerProfileFormScreen(
                        existingProfile = ownerProfile,
                        onSave = { profile ->
                            viewModel.saveOwnerProfile(profile) { navController.popBackStack() }
                        },
                        onCancel = { navController.popBackStack() },
                        onExportBackup = {
                            backupExportLauncher.launch("merchant_demo_backup.json")
                        },
                        onRestoreBackup = {
                            backupRestoreLauncher.launch(arrayOf("application/json"))
                        },
                        onClearAll = { viewModel.clearAllRecords() }
                    )
                }
            }

            composable(
                route = Routes.PAYMENT_FORM,
                arguments = listOf(
                    navArgument("paymentId") {
                        type = NavType.LongType
                        defaultValue = -1L
                    }
                )
            ) { backStackEntry ->
                if (!isAdminMode) {
                    LaunchedEffect(Unit) { navController.navigate(Routes.ADMIN_LOGIN) }
                } else {
                    val paymentId = backStackEntry.arguments?.getLong("paymentId") ?: -1L
                    val existing = allPayments.firstOrNull { it.payment.id == paymentId }?.payment

                    PaymentEntryFormScreen(
                        existingPayment = existing,
                        defaultCounterName = ownerProfile?.defaultCounterName ?: "DEMO_POS",
                        onSave = { payment ->
                            viewModel.savePayment(payment) { navController.popBackStack() }
                        },
                        onCancel = { navController.popBackStack() }
                    )
                }
            }

            composable(
                route = Routes.PAYMENT_DETAILS_EDIT,
                arguments = listOf(navArgument("paymentId") { type = NavType.LongType })
            ) { backStackEntry ->
                if (!isAdminMode) {
                    LaunchedEffect(Unit) { navController.navigate(Routes.ADMIN_LOGIN) }
                } else {
                    val paymentId = backStackEntry.arguments?.getLong("paymentId") ?: 0L
                    val existing = allPayments.firstOrNull { it.payment.id == paymentId }?.payment
                    if (existing != null) {
                        PaymentDetailsEditFormScreen(
                            existingPayment = existing,
                            onSave = { updated ->
                                viewModel.savePayment(updated) { navController.popBackStack() }
                            },
                            onCancel = { navController.popBackStack() }
                        )
                    }
                }
            }

            composable(
                route = Routes.DISPUTE_FORM,
                arguments = listOf(
                    navArgument("disputeId") {
                        type = NavType.LongType
                        defaultValue = -1L
                    },
                    navArgument("paymentId") {
                        type = NavType.LongType
                        defaultValue = -1L
                    }
                )
            ) { backStackEntry ->
                if (!isAdminMode) {
                    LaunchedEffect(Unit) { navController.navigate(Routes.ADMIN_LOGIN) }
                } else {
                    val disputeId = backStackEntry.arguments?.getLong("disputeId") ?: -1L
                    val paymentIdArg = backStackEntry.arguments?.getLong("paymentId") ?: -1L
                    val existing = allDisputes.firstOrNull { it.dispute.id == disputeId }?.dispute

                    DisputeEntryFormScreen(
                        existingDispute = existing,
                        initialPaymentId = if (paymentIdArg > 0L) paymentIdArg else null,
                        availablePayments = allPayments,
                        onSave = { dispute ->
                            viewModel.saveDispute(dispute) { navController.popBackStack() }
                        },
                        onCancel = { navController.popBackStack() }
                    )
                }
            }
        }

        if (showDrawer) {
            MerchantMenuDrawerOverlay(
                ownerProfile = ownerProfile,
                isAdminMode = isAdminMode,
                onDismiss = { showDrawer = false },
                onOpenPayments = { navigateWithLoader(Routes.PAYMENT_HISTORY) },
                onOpenBankSettlements = { navigateWithLoader(Routes.BANK_SETTLEMENTS) },
                onOpenDisputes = { navigateWithLoader(Routes.ALL_DISPUTES) },
                onOpenProfile = { navController.navigate(Routes.MERCHANT_PROFILE) },
                onOpenQr = { navController.navigate(Routes.QR_PAYMENT) },
                onOpenOffers = { navController.navigate(Routes.OFFERS) },
                onOpenCashback = { navController.navigate(Routes.CASHBACK) },
                onOpenRefer = { navController.navigate(Routes.REFER_WIN) },
                onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                onOpenSupport = { navController.navigate(Routes.SUPPORT) },
                onOpenAdminPanel = { openAdminArea() },
                onLockAdmin = {
                    viewModel.lockAdminMode()
                    navController.popBackStack(Routes.DASHBOARD, inclusive = false)
                }
            )
        }

            FiveDotLoaderOverlay(visible = isLoading)
        }
    }
}

private fun queryFileName(context: android.content.Context, uri: Uri): String? {
    var result: String? = null
    if (uri.scheme == "content") {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0) result = cursor.getString(index)
            }
        }
    }
    return result ?: uri.lastPathSegment
}
