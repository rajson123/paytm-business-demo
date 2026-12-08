package com.demo.merchantdashboard.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.demo.merchantdashboard.data.local.entity.DisputeEntity
import com.demo.merchantdashboard.data.local.entity.DisputeWithPayment
import com.demo.merchantdashboard.data.local.entity.OwnerProfileEntity
import com.demo.merchantdashboard.data.local.entity.PaymentEntity
import com.demo.merchantdashboard.data.local.entity.PaymentWithDisputes
import com.demo.merchantdashboard.ui.components.DemoBadgePill
import com.demo.merchantdashboard.ui.components.ScreenshotSectionCard
import com.demo.merchantdashboard.ui.theme.AppColors
import com.demo.merchantdashboard.util.Formatters

/**
 * SEPARATE ADMIN MODE HUB (Presentation Mode vs Admin Mode Switch + CRUD Manager)
 */
@Composable
fun AdminModeHubScreen(
    isAdminMode: Boolean,
    ownerProfile: OwnerProfileEntity?,
    payments: List<PaymentWithDisputes>,
    disputes: List<DisputeWithPayment>,
    onToggleMode: (Boolean) -> Unit,
    onBack: () -> Unit,
    onLoadSampleDemo: () -> Unit,
    onEditProfile: () -> Unit,
    onAddPayment: () -> Unit,
    onEditPayment: (Long) -> Unit,
    onEditPaymentDetails: (Long) -> Unit,
    onDeletePayment: (Long) -> Unit,
    onAddDispute: () -> Unit,
    onEditDispute: (Long) -> Unit,
    onDeleteDispute: (Long) -> Unit,
    onSwitchToPresentationAndReturn: () -> Unit = {},
    onExportBackup: () -> Unit = {},
    onRestoreBackup: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.BgScreen)
    ) {
        FormTopBar(title = "Mode & Admin Panel", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ScreenshotSectionCard {
                Text("Viewing Mode", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onToggleMode(false) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!isAdminMode) AppColors.NavyCta else AppColors.CardWhite,
                            contentColor = if (!isAdminMode) Color.White else AppColors.TextPrimary
                        ),
                        border = BorderStroke(1.dp, AppColors.CardBorder)
                    ) {
                        Text("Presentation", fontSize = 12.5.sp)
                    }
                    Button(
                        onClick = { onToggleMode(true) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isAdminMode) AppColors.RoyalBlueButton else AppColors.CardWhite,
                            contentColor = if (isAdminMode) Color.White else AppColors.TextPrimary
                        ),
                        border = BorderStroke(1.dp, AppColors.CardBorder)
                    ) {
                        Text("Admin Mode", fontSize = 12.5.sp)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Switching modes never deletes or modifies your Room SQLite records.",
                    fontSize = 11.5.sp,
                    color = AppColors.TextSecondary
                )
            }

            if (!isAdminMode) {
                ScreenshotSectionCard {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = AppColors.TextSecondary)
                        Spacer(Modifier.height(6.dp))
                        Text("Presentation Mode Active", fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Add, Edit, and Delete icons are hidden across all screens and records are read-only. Tap below to enter Admin Mode.",
                            fontSize = 12.5.sp,
                            color = AppColors.TextSecondary
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { onToggleMode(true) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.RoyalBlueButton)
                        ) {
                            Text("Enter Admin Mode", fontSize = 13.sp, color = Color.White)
                        }
                    }
                }
            } else {
                ScreenshotSectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Owner Profile", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                "${ownerProfile?.ownerName ?: "Not set"} • ${ownerProfile?.defaultCounterName ?: "PAYTM_POS"}",
                                fontSize = 12.sp,
                                color = AppColors.TextSecondary
                            )
                        }
                        OutlinedButton(onClick = onEditProfile) {
                            Text("Edit Profile", fontSize = 12.sp)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = onLoadSampleDemo, modifier = Modifier.fillMaxWidth()) {
                        Text("Load Sample Demo Dataset", fontSize = 12.5.sp)
                    }
                }

                ScreenshotSectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Payments (${payments.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Button(onClick = onAddPayment) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Add", fontSize = 12.sp)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    payments.forEach { item ->
                        val p = item.payment
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(p.customerName, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text(
                                    "${Formatters.formatIndianCurrencyAlwaysDecimals(p.paymentAmount)} • ${p.dateText}",
                                    fontSize = 11.5.sp,
                                    color = AppColors.TextSecondary
                                )
                            }
                            Row {
                                TextButton(onClick = { onEditPayment(p.id) }) { Text("Edit", fontSize = 12.sp) }
                                TextButton(onClick = { onEditPaymentDetails(p.id) }) { Text("Details", fontSize = 12.sp) }
                                IconButton(onClick = { onDeletePayment(p.id) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = AppColors.DisputeRed, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }

                ScreenshotSectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Disputes (${disputes.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Button(onClick = onAddDispute) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Add", fontSize = 12.sp)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    disputes.forEach { item ->
                        val d = item.dispute
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(d.customerName, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text(
                                    "${Formatters.formatIndianCurrencyAlwaysDecimals(d.disputeAmount)} • ${d.status}",
                                    fontSize = 11.5.sp,
                                    color = AppColors.TextSecondary
                                )
                            }
                            Row {
                                IconButton(onClick = { onEditDispute(d.id) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Outlined.Edit, contentDescription = "Edit", tint = AppColors.BlueAction, modifier = Modifier.size(16.dp))
                                }
                                IconButton(onClick = { onDeleteDispute(d.id) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = AppColors.DisputeRed, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }

                ScreenshotSectionCard {
                    Text("Backup & Presentation View", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = onExportBackup, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Outlined.Backup, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Export JSON", fontSize = 12.sp)
                        }
                        OutlinedButton(onClick = onRestoreBackup, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Outlined.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Restore JSON", fontSize = 12.sp)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = onSwitchToPresentationAndReturn,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.NavyCta)
                    ) {
                        Text("Switch to Presentation Mode & View", fontSize = 13.sp, color = Color.White)
                    }
                }
            }
        }
    }
}

/**
 * A. OWNER PROFILE FORM + LOCAL BACKUP / RESTORE
 */
@Composable
fun OwnerProfileFormScreen(
    existingProfile: OwnerProfileEntity?,
    onSave: (OwnerProfileEntity) -> Unit,
    onCancel: () -> Unit,
    onExportBackup: () -> Unit,
    onRestoreBackup: () -> Unit,
    onClearAll: () -> Unit
) {
    var ownerName by remember(existingProfile) { mutableStateOf(existingProfile?.ownerName ?: "") }
    var businessName by remember(existingProfile) { mutableStateOf(existingProfile?.businessName ?: "") }
    var shopAddress by remember(existingProfile) { mutableStateOf(existingProfile?.shopAddress ?: "") }
    var mobileNumber by remember(existingProfile) { mutableStateOf(existingProfile?.mobileNumber ?: "") }
    var cashback by remember(existingProfile) {
        mutableStateOf((existingProfile?.cashbackAmount ?: 0.0).toString())
    }
    var bankName by remember(existingProfile) {
        mutableStateOf(existingProfile?.bankSettlementName ?: "CANARA BANK")
    }
    var bankLast4 by remember(existingProfile) {
        mutableStateOf(existingProfile?.bankAccountLast4 ?: "7857")
    }
    var defaultCounter by remember(existingProfile) {
        mutableStateOf(existingProfile?.defaultCounterName ?: "PAYTM_POS")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.BgScreen)
    ) {
        FormTopBar(title = "Owner Profile & Settings", onBack = onCancel)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ScreenshotSectionCard {
                Text("A. Owner Profile (Editable)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(Modifier.height(10.dp))
                FormTextField("Owner Name", ownerName) { ownerName = it }
                FormTextField("Business Name", businessName) { businessName = it }
                FormTextField("Shop Address", shopAddress) { shopAddress = it }
                FormTextField("Mobile Number", mobileNumber, KeyboardType.Phone) { mobileNumber = it }
                FormTextField("Demo Cashback Amount (₹)", cashback, KeyboardType.Decimal) { cashback = it }
                FormTextField("Bank Settlement Name", bankName) { bankName = it }
                FormTextField("Bank Account Last 4", bankLast4, KeyboardType.Number) { bankLast4 = it }
                FormTextField("Default Counter Name (POS ID)", defaultCounter) { defaultCounter = it }

                Spacer(Modifier.height(12.dp))
                FormActionButtons(
                    onSave = {
                        onSave(
                            OwnerProfileEntity(
                                id = 1,
                                ownerName = ownerName.trim().ifEmpty { "Merchant Owner" },
                                businessName = businessName.trim(),
                                shopAddress = shopAddress.trim(),
                                mobileNumber = mobileNumber.trim(),
                                cashbackAmount = cashback.toDoubleOrNull() ?: 0.0,
                                bankSettlementName = bankName.trim().ifEmpty { "CANARA BANK" },
                                bankAccountLast4 = bankLast4.trim().take(4),
                                defaultCounterName = defaultCounter.trim().ifEmpty { "PAYTM_POS" }
                            )
                        )
                    },
                    onCancel = onCancel
                )
            }

            ScreenshotSectionCard {
                Text("Local Backup & Restore (Room SQLite)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Export all owner profile, payment, and dispute records to a local JSON file or restore from a previous backup.",
                    fontSize = 12.5.sp,
                    color = AppColors.TextSecondary
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onExportBackup,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Backup JSON")
                    }
                    OutlinedButton(
                        onClick = onRestoreBackup,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Restore JSON")
                    }
                }
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onClearAll) {
                    Text("Clear All Local Records", color = AppColors.DisputeRed)
                }
            }
        }
    }
}

/**
 * B. PAYMENT ENTRY / EDIT FORM
 */
@Composable
fun PaymentEntryFormScreen(
    existingPayment: PaymentEntity?,
    defaultCounterName: String,
    onSave: (PaymentEntity) -> Unit,
    onCancel: () -> Unit
) {
    var customerName by remember(existingPayment) { mutableStateOf(existingPayment?.customerName ?: "") }
    var amount by remember(existingPayment) {
        mutableStateOf(existingPayment?.paymentAmount?.toString() ?: "")
    }
    var settledAmount by remember(existingPayment) {
        mutableStateOf(existingPayment?.settledAmount?.toString() ?: "")
    }
    var dateText by remember(existingPayment) { mutableStateOf(existingPayment?.dateText ?: "14 Nov 2026") }
    var timeText by remember(existingPayment) { mutableStateOf(existingPayment?.timeText ?: "10:49 AM") }
    var dateGroupLabel by remember(existingPayment) {
        mutableStateOf(existingPayment?.dateGroupLabel ?: "Yesterday, 26 Nov")
    }
    var paymentMethod by remember(existingPayment) { mutableStateOf(existingPayment?.paymentMethod ?: "UPI") }
    var paymentAppLabel by remember(existingPayment) {
        mutableStateOf(existingPayment?.paymentAppLabel ?: "Paid Using Demo UPI")
    }
    var txRef by remember(existingPayment) {
        mutableStateOf(existingPayment?.transactionId ?: "DEMO-TXN-${System.currentTimeMillis().toString().takeLast(6)}")
    }
    var status by remember(existingPayment) { mutableStateOf(existingPayment?.status ?: "Settled") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.BgScreen)
    ) {
        FormTopBar(
            title = if (existingPayment == null) "Add Payment Entry (Demo)" else "Edit Payment Entry",
            onBack = onCancel
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(14.dp)
        ) {
            ScreenshotSectionCard {
                Text("B. Payment Entry (Demo)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(Modifier.height(10.dp))
                FormTextField("Customer Name", customerName) { customerName = it }
                FormTextField("Amount (₹)", amount, KeyboardType.Decimal) {
                    amount = it
                    if (existingPayment == null) settledAmount = it
                }
                FormTextField("Settled Amount (₹)", settledAmount, KeyboardType.Decimal) { settledAmount = it }
                FormTextField("Date (e.g., 14 Nov 2026)", dateText) { dateText = it }
                FormTextField("Time (e.g., 10:49 AM)", timeText) { timeText = it }
                FormTextField("Date Group Header (e.g., Yesterday, 26 Nov)", dateGroupLabel) { dateGroupLabel = it }
                FormTextField("Payment Method (UPI / Bank Account)", paymentMethod) { paymentMethod = it }
                FormTextField("Payment App Label (e.g., Paid Using Jio)", paymentAppLabel) { paymentAppLabel = it }
                FormTextField("Demo Transaction Reference", txRef) { txRef = it }
                FormTextField("Status (Settled / Disputed / Pending)", status) { status = it }

                Spacer(Modifier.height(12.dp))
                FormActionButtons(
                    onSave = {
                        val amtVal = amount.toDoubleOrNull() ?: 0.0
                        val setVal = settledAmount.toDoubleOrNull() ?: amtVal
                        onSave(
                            PaymentEntity(
                                id = existingPayment?.id ?: 0L,
                                customerName = customerName.trim().ifEmpty { "Demo Customer" },
                                paymentAmount = amtVal,
                                settledAmount = setVal,
                                dateText = dateText.trim().ifEmpty { "14 Nov 2026" },
                                timeText = timeText.trim().ifEmpty { "10:49 AM" },
                                dateGroupLabel = dateGroupLabel.trim().ifEmpty { dateText.trim() },
                                paymentMethod = paymentMethod.trim().ifEmpty { "UPI" },
                                paymentAppLabel = paymentAppLabel.trim().ifEmpty { "Paid Using Demo UPI" },
                                upiIdMasked = existingPayment?.upiIdMasked ?: "98***98@demo",
                                orderId = existingPayment?.orderId ?: "DEMO...${txRef.takeLast(6)}",
                                transactionId = txRef.trim().ifEmpty { "DEMO-TXN" },
                                rrn = existingPayment?.rrn ?: "631...185797",
                                counterName = existingPayment?.counterName ?: defaultCounterName,
                                settlementDate = existingPayment?.settlementDate ?: dateText.trim(),
                                settlementReference = existingPayment?.settlementReference ?: "802...223186",
                                settledVia = existingPayment?.settledVia ?: "Merchant Settlement",
                                comment = existingPayment?.comment ?: "Demo Entry",
                                responseCode = existingPayment?.responseCode ?: "01",
                                status = status.trim().ifEmpty { "Settled" },
                                createdAtMillis = existingPayment?.createdAtMillis ?: System.currentTimeMillis()
                            )
                        )
                    },
                    onCancel = onCancel
                )
            }
        }
    }
}

/**
 * D. PAYMENT DETAILS FULL EDIT FORM (All Screen 1 Fields)
 */
@Composable
fun PaymentDetailsEditFormScreen(
    existingPayment: PaymentEntity,
    onSave: (PaymentEntity) -> Unit,
    onCancel: () -> Unit
) {
    var customerName by remember(existingPayment) { mutableStateOf(existingPayment.customerName) }
    var paymentAmount by remember(existingPayment) { mutableStateOf(existingPayment.paymentAmount.toString()) }
    var settledAmount by remember(existingPayment) { mutableStateOf(existingPayment.settledAmount.toString()) }
    var paymentOption by remember(existingPayment) { mutableStateOf(existingPayment.paymentMethod) }
    var upiId by remember(existingPayment) { mutableStateOf(existingPayment.upiIdMasked) }
    var orderId by remember(existingPayment) { mutableStateOf(existingPayment.orderId) }
    var transactionId by remember(existingPayment) { mutableStateOf(existingPayment.transactionId) }
    var rrn by remember(existingPayment) { mutableStateOf(existingPayment.rrn) }
    var counterName by remember(existingPayment) { mutableStateOf(existingPayment.counterName) }
    var settlementDate by remember(existingPayment) { mutableStateOf(existingPayment.settlementDate) }
    var referenceNumber by remember(existingPayment) { mutableStateOf(existingPayment.settlementReference) }
    var settledVia by remember(existingPayment) { mutableStateOf(existingPayment.settledVia) }
    var comment by remember(existingPayment) { mutableStateOf(existingPayment.comment) }
    var responseCode by remember(existingPayment) { mutableStateOf(existingPayment.responseCode) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.BgScreen)
    ) {
        FormTopBar(title = "Edit Payment Details", onBack = onCancel)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(14.dp)
        ) {
            ScreenshotSectionCard {
                Text("D. Payment Details (All Fields Editable)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(Modifier.height(10.dp))
                FormTextField("Customer Name", customerName) { customerName = it }
                FormTextField("Payment Amount (₹)", paymentAmount, KeyboardType.Decimal) { paymentAmount = it }
                FormTextField("Settled Amount (₹)", settledAmount, KeyboardType.Decimal) { settledAmount = it }
                FormTextField("Payment Option", paymentOption) { paymentOption = it }
                FormTextField("UPI ID (masked demo value)", upiId) { upiId = it }
                FormTextField("Order ID (demo)", orderId) { orderId = it }
                FormTextField("Transaction ID (demo)", transactionId) { transactionId = it }
                FormTextField("RRN (demo)", rrn) { rrn = it }
                FormTextField("Counter Name (POS ID)", counterName) { counterName = it }
                FormTextField("Settlement Date", settlementDate) { settlementDate = it }
                FormTextField("Reference Number (demo)", referenceNumber) { referenceNumber = it }
                FormTextField("Settled Directly Via", settledVia) { settledVia = it }
                FormTextField("Comment", comment) { comment = it }
                FormTextField("Response Code (demo)", responseCode) { responseCode = it }

                Spacer(Modifier.height(12.dp))
                FormActionButtons(
                    onSave = {
                        onSave(
                            existingPayment.copy(
                                customerName = customerName.trim(),
                                paymentAmount = paymentAmount.toDoubleOrNull() ?: existingPayment.paymentAmount,
                                settledAmount = settledAmount.toDoubleOrNull() ?: existingPayment.settledAmount,
                                paymentMethod = paymentOption.trim(),
                                upiIdMasked = upiId.trim(),
                                orderId = orderId.trim(),
                                transactionId = transactionId.trim(),
                                rrn = rrn.trim(),
                                counterName = counterName.trim(),
                                settlementDate = settlementDate.trim(),
                                settlementReference = referenceNumber.trim(),
                                settledVia = settledVia.trim(),
                                comment = comment.trim(),
                                responseCode = responseCode.trim()
                            )
                        )
                    },
                    onCancel = onCancel
                )
            }
        }
    }
}

/**
 * C. DISPUTE ENTRY / EDIT FORM
 */
@Composable
fun DisputeEntryFormScreen(
    existingDispute: DisputeEntity?,
    initialPaymentId: Long?,
    availablePayments: List<PaymentWithDisputes>,
    onSave: (DisputeEntity) -> Unit,
    onCancel: () -> Unit
) {
    val selectedDefaultPayment = remember(existingDispute, initialPaymentId, availablePayments) {
        val targetId = existingDispute?.paymentId ?: initialPaymentId
        availablePayments.firstOrNull { it.payment.id == targetId }?.payment
            ?: availablePayments.firstOrNull()?.payment
    }

    var linkedPaymentId by remember(selectedDefaultPayment) {
        mutableStateOf(existingDispute?.paymentId ?: selectedDefaultPayment?.id ?: 0L)
    }
    var customerName by remember(existingDispute, selectedDefaultPayment) {
        mutableStateOf(existingDispute?.customerName ?: selectedDefaultPayment?.customerName ?: "")
    }
    var customerFullName by remember(existingDispute, selectedDefaultPayment) {
        mutableStateOf(existingDispute?.customerFullName ?: selectedDefaultPayment?.customerName ?: "")
    }
    var disputeAmount by remember(existingDispute, selectedDefaultPayment) {
        mutableStateOf((existingDispute?.disputeAmount ?: selectedDefaultPayment?.paymentAmount ?: 0.0).toString())
    }
    var disputeDate by remember(existingDispute) { mutableStateOf(existingDispute?.disputeDate ?: "16 Nov 2026") }
    var disputeTime by remember(existingDispute) { mutableStateOf(existingDispute?.disputeTime ?: "11:23 am") }
    var paymentDate by remember(existingDispute, selectedDefaultPayment) {
        mutableStateOf(existingDispute?.paymentDate ?: selectedDefaultPayment?.dateText ?: "14 Nov 2026")
    }
    var disputeIdCode by remember(existingDispute) { mutableStateOf(existingDispute?.disputeIdCode ?: "....... 777016") }
    var transactionIdRef by remember(existingDispute, selectedDefaultPayment) {
        mutableStateOf(existingDispute?.transactionIdRef ?: selectedDefaultPayment?.transactionId ?: "...... 577016")
    }
    var dueDate by remember(existingDispute) { mutableStateOf(existingDispute?.dueDate ?: "2026-11-26 23:59:59") }
    var dueDateDisplay by remember(existingDispute) { mutableStateOf(existingDispute?.dueDateDisplay ?: "22 Nov 2026") }
    var status by remember(existingDispute) { mutableStateOf(existingDispute?.status ?: "New Dispute") }
    var comment by remember(existingDispute) { mutableStateOf(existingDispute?.comment ?: "") }

    var paymentDropdownOpen by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.BgScreen)
    ) {
        FormTopBar(
            title = if (existingDispute == null) "Add Dispute Entry (Demo)" else "Edit Dispute Entry",
            onBack = onCancel
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(14.dp)
        ) {
            ScreenshotSectionCard {
                Text("C. Dispute Entry (Linked to Payment)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(Modifier.height(10.dp))

                if (availablePayments.isEmpty()) {
                    Text(
                        "Please create a Payment record first so the Dispute can link to it in Room SQLite.",
                        color = AppColors.DisputeRed,
                        fontSize = 13.sp
                    )
                } else {
                    Text("Linked Payment", fontSize = 12.sp, color = AppColors.TextSecondary)
                    Spacer(Modifier.height(4.dp))
                    Box {
                        val currentLabel = availablePayments.firstOrNull { it.payment.id == linkedPaymentId }?.payment?.let {
                            "#${it.id} • ${it.customerName} (${Formatters.formatIndianCurrency(it.paymentAmount)})"
                        } ?: "Select Payment"
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { paymentDropdownOpen = true },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, AppColors.CardBorder),
                            color = AppColors.CardWhite
                        ) {
                            Text(
                                text = currentLabel,
                                modifier = Modifier.padding(12.dp),
                                fontSize = 13.5.sp
                            )
                        }
                        DropdownMenu(
                            expanded = paymentDropdownOpen,
                            onDismissRequest = { paymentDropdownOpen = false }
                        ) {
                            availablePayments.forEach { item ->
                                val p = item.payment
                                DropdownMenuItem(
                                    text = { Text("#${p.id} • ${p.customerName} (${Formatters.formatIndianCurrency(p.paymentAmount)})") },
                                    onClick = {
                                        linkedPaymentId = p.id
                                        if (existingDispute == null) {
                                            customerName = p.customerName
                                            customerFullName = p.customerName
                                            disputeAmount = p.paymentAmount.toString()
                                            paymentDate = p.dateText
                                            transactionIdRef = p.transactionId
                                        }
                                        paymentDropdownOpen = false
                                    }
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }

                FormTextField("Customer Short Name", customerName) { customerName = it }
                FormTextField("Customer Full Name (for alert text)", customerFullName) { customerFullName = it }
                FormTextField("Dispute Amount (₹)", disputeAmount, KeyboardType.Decimal) { disputeAmount = it }
                FormTextField("Dispute Date (e.g., 16 Nov 2026)", disputeDate) { disputeDate = it }
                FormTextField("Dispute Time (e.g., 11:23 am)", disputeTime) { disputeTime = it }
                FormTextField("Payment Date (e.g., 14 Nov 2026)", paymentDate) { paymentDate = it }
                FormTextField("Demo Dispute ID", disputeIdCode) { disputeIdCode = it }
                FormTextField("Demo Transaction ID", transactionIdRef) { transactionIdRef = it }
                FormTextField("Due Date (e.g., 2026-11-26 23:59:59)", dueDate) { dueDate = it }
                FormTextField("Due Date Display (e.g., 22 Nov 2026)", dueDateDisplay) { dueDateDisplay = it }
                FormTextField("Status (New Dispute / Invoice Uploaded / Resolved)", status) { status = it }
                FormTextField("Comment", comment) { comment = it }

                Spacer(Modifier.height(12.dp))
                FormActionButtons(
                    saveEnabled = availablePayments.isNotEmpty() && linkedPaymentId != 0L,
                    onSave = {
                        onSave(
                            DisputeEntity(
                                id = existingDispute?.id ?: 0L,
                                paymentId = linkedPaymentId,
                                customerName = customerName.trim().ifEmpty { "Demo Customer" },
                                customerFullName = customerFullName.trim().ifEmpty { customerName.trim() },
                                disputeAmount = disputeAmount.toDoubleOrNull() ?: 0.0,
                                disputeDate = disputeDate.trim(),
                                disputeTime = disputeTime.trim(),
                                paymentDate = paymentDate.trim(),
                                disputeIdCode = disputeIdCode.trim(),
                                transactionIdRef = transactionIdRef.trim(),
                                dueDate = dueDate.trim(),
                                dueDateDisplay = dueDateDisplay.trim(),
                                status = status.trim().ifEmpty { "New Dispute" },
                                comment = comment.trim(),
                                invoiceFileName = existingDispute?.invoiceFileName,
                                createdAtMillis = existingDispute?.createdAtMillis ?: System.currentTimeMillis()
                            )
                        )
                    },
                    onCancel = onCancel
                )
            }
        }
    }
}

/**
 * ALL DISPUTES LIST SCREEN (Opened from "View All Disputes >")
 */
@Composable
fun AllDisputesListScreen(
    disputes: List<DisputeWithPayment>,
    isAdminMode: Boolean,
    onBack: () -> Unit,
    onOpenDispute: (Long) -> Unit,
    onAddDispute: () -> Unit,
    onEditDispute: (Long) -> Unit,
    onDeleteDispute: (Long) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.BgScreen)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(19.dp))
                }
                Text("All Disputes", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                if (isAdminMode) {
                    Spacer(Modifier.width(6.dp))
                    DemoBadgePill()
                }
            }
            if (isAdminMode) {
                IconButton(onClick = onAddDispute, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Filled.Add, contentDescription = "Add Dispute", tint = AppColors.RoyalBlueButton, modifier = Modifier.size(19.dp))
                }
            }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (disputes.isEmpty()) {
                ScreenshotSectionCard {
                    Text(
                        "No disputes recorded in local Room SQLite database.",
                        fontSize = 13.5.sp,
                        color = AppColors.TextSecondary
                    )
                }
            } else {
                disputes.forEach { item ->
                    val d = item.dispute
                    ScreenshotSectionCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenDispute(d.id) },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(d.customerName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(
                                    "${d.status} • Due ${d.dueDateDisplay}",
                                    fontSize = 12.5.sp,
                                    color = AppColors.AmberDispute
                                )
                                Text(
                                    "Dispute ID: ${d.disputeIdCode}",
                                    fontSize = 12.sp,
                                    color = AppColors.TextSecondary
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    Formatters.formatIndianCurrencyAlwaysDecimals(d.disputeAmount),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                if (isAdminMode) {
                                    Row {
                                        IconButton(
                                            onClick = { onEditDispute(d.id) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Outlined.Edit, contentDescription = "Edit", tint = AppColors.BlueAction, modifier = Modifier.size(15.dp))
                                        }
                                        IconButton(
                                            onClick = { onDeleteDispute(d.id) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = AppColors.DisputeRed, modifier = Modifier.size(15.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DemoQrDialog(
    ownerProfile: OwnerProfileEntity?,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Merchant QR", fontWeight = FontWeight.Bold)
                DemoBadgePill()
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Filled.QrCode2,
                    contentDescription = "Demo QR",
                    tint = AppColors.NavyCta,
                    modifier = Modifier.size(140.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = ownerProfile?.businessName?.ifBlank { ownerProfile.ownerName } ?: "Demo Merchant",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = "POS: ${ownerProfile?.defaultCounterName ?: "PAYTM_POS"}",
                    fontSize = 13.sp,
                    color = AppColors.TextSecondary
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun FormTopBar(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(36.dp)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(19.dp))
        }
        Text(
            text = title,
            fontSize = 16.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = AppColors.TextPrimary
        )
        Spacer(Modifier.width(6.dp))
        DemoBadgePill()
    }
}

@Composable
private fun FormTextField(
    label: String,
    value: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 12.5.sp) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    )
}

@Composable
private fun FormActionButtons(
    saveEnabled: Boolean = true,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedButton(
            onClick = onCancel,
            modifier = Modifier.weight(1f)
        ) {
            Text("Cancel")
        }
        Button(
            onClick = onSave,
            enabled = saveEnabled,
            modifier = Modifier.weight(1f),
            colors = ButtonDefaults.buttonColors(
                containerColor = AppColors.RoyalBlueButton,
                contentColor = Color.White
            )
        ) {
            Text("Save")
        }
    }
}
