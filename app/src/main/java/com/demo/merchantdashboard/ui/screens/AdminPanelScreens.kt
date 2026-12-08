package com.demo.merchantdashboard.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.demo.merchantdashboard.R
import com.demo.merchantdashboard.data.local.entity.CustomerEntity
import com.demo.merchantdashboard.data.local.entity.DisputeEntity
import com.demo.merchantdashboard.data.local.entity.DisputeWithPayment
import com.demo.merchantdashboard.data.local.entity.OwnerProfileEntity
import com.demo.merchantdashboard.data.local.entity.PaymentEntity
import com.demo.merchantdashboard.data.local.entity.PaymentWithDisputes
import com.demo.merchantdashboard.ui.components.DemoBadgePill
import com.demo.merchantdashboard.ui.components.DisputeRaisedStatusBadge
import com.demo.merchantdashboard.ui.components.ScreenshotSectionCard
import com.demo.merchantdashboard.ui.theme.AppColors
import com.demo.merchantdashboard.util.Formatters

@Composable
fun AdminLoginScreen(
    isPasswordConfigured: Boolean,
    onSetupPassword: (String) -> Boolean,
    onVerifyPassword: (String) -> Boolean,
    onAuthSuccess: () -> Unit,
    onBack: () -> Unit
) {
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.BgScreen)
    ) {
        StandardMerchantTopBar(title = "Admin Panel Access", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ScreenshotSectionCard(cornerRadius = 14) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.paytm_business_logo),
                        contentDescription = "Paytm for Business Educational Demo",
                        modifier = Modifier.height(54.dp),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = AppColors.NavyCta, modifier = Modifier.size(18.dp))
                        Text(
                            text = if (isPasswordConfigured) "Unlock Admin Panel" else "Create Admin Password",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.TextPrimary
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (isPasswordConfigured) {
                            "Enter your local Admin password to add, edit, or delete simulated merchant records."
                        } else {
                            "First-time setup: choose a local password (minimum 4 characters) to protect the educational Admin Panel."
                        },
                        fontSize = 12.5.sp,
                        color = AppColors.TextSecondary
                    )
                    Spacer(Modifier.height(14.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; errorMsg = null },
                        label = { Text(if (isPasswordConfigured) "Admin Password" else "New Admin Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (!isPasswordConfigured) {
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it; errorMsg = null },
                            label = { Text("Confirm Password") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (!errorMsg.isNullOrBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(errorMsg!!, fontSize = 12.sp, color = AppColors.DisputeRed)
                    }

                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = {
                            if (!isPasswordConfigured) {
                                if (password.trim().length < 4) {
                                    errorMsg = "Password must be at least 4 characters."
                                } else if (password.trim() != confirmPassword.trim()) {
                                    errorMsg = "Passwords do not match."
                                } else if (onSetupPassword(password)) {
                                    onAuthSuccess()
                                } else {
                                    errorMsg = "Unable to store password."
                                }
                            } else {
                                if (onVerifyPassword(password)) {
                                    onAuthSuccess()
                                } else {
                                    errorMsg = "Incorrect password. Please try again."
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.RoyalBlueButton)
                    ) {
                        Text(
                            text = if (isPasswordConfigured) "Unlock Admin Panel" else "Set Password & Enter",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = onBack) {
                        Text("Back to Merchant View", color = AppColors.TextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminDashboardScreen(
    ownerProfile: OwnerProfileEntity?,
    payments: List<PaymentWithDisputes>,
    disputes: List<DisputeWithPayment>,
    customers: List<CustomerEntity>,
    onBackToMerchant: () -> Unit,
    onLockAndReturn: () -> Unit,
    onEditProfile: () -> Unit,
    onOpenTransactions: () -> Unit,
    onOpenDisputes: () -> Unit,
    onOpenCustomers: () -> Unit,
    onAddPayment: () -> Unit,
    onAddDispute: () -> Unit,
    onAddCustomer: () -> Unit,
    onResetSampleData: () -> Unit,
    onExportBackup: () -> Unit,
    onRestoreBackup: () -> Unit,
    onClearAll: () -> Unit,
    onChangePassword: (String, String) -> Boolean
) {
    var showChangePwd by remember { mutableStateOf(false) }
    var currentPwd by remember { mutableStateOf("") }
    var newPwd by remember { mutableStateOf("") }
    var pwdFeedback by remember { mutableStateOf<String?>(null) }

    val totalAmount = payments.sumOf { it.payment.paymentAmount }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.BgScreen)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBackToMerchant, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(19.dp))
                }
                Text("Admin Dashboard", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(6.dp))
                DemoBadgePill()
            }
            TextButton(onClick = onLockAndReturn) {
                Text("Lock", color = AppColors.DisputeRed, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ScreenshotSectionCard {
                Text("Database Summary (Local Room SQLite)", fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdminStatBox("Payments", "${payments.size}", Modifier.weight(1f), AppColors.NavyCta)
                    AdminStatBox("Disputes", "${disputes.size}", Modifier.weight(1f), AppColors.DisputeRed)
                    AdminStatBox("Customers", "${customers.size}", Modifier.weight(1f), AppColors.CyanPrimary)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Total Demo Volume: ${Formatters.formatIndianCurrencyAlwaysDecimals(totalAmount)}",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = AppColors.TextSecondary
                )
            }

            ScreenshotSectionCard {
                Text("Management Modules", fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                Spacer(Modifier.height(8.dp))
                AdminModuleRow(
                    icon = Icons.Outlined.Payments,
                    title = "Transaction Management",
                    subtitle = "Add, edit, delete, or change payment status",
                    onPrimary = onOpenTransactions,
                    onQuickAdd = onAddPayment
                )
                AdminModuleRow(
                    icon = Icons.Outlined.ReportProblem,
                    title = "Dispute Management",
                    subtitle = "Raise disputes, upload invoices, resolve status",
                    onPrimary = onOpenDisputes,
                    onQuickAdd = onAddDispute
                )
                AdminModuleRow(
                    icon = Icons.Outlined.Group,
                    title = "Customer Management",
                    subtitle = "Manage fictional customer directory (${customers.size})",
                    onPrimary = onOpenCustomers,
                    onQuickAdd = onAddCustomer
                )
            }

            ScreenshotSectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Merchant Profile", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            text = "${ownerProfile?.ownerName ?: "Not set"} • ${ownerProfile?.defaultCounterName ?: "DEMO_POS"}",
                            fontSize = 12.sp,
                            color = AppColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(onClick = onEditProfile) {
                        Text("Edit Profile", fontSize = 12.sp)
                    }
                }
            }

            ScreenshotSectionCard {
                Text("Educational Data & Backup Controls", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onResetSampleData,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.CyanPrimary)
                ) {
                    Icon(Icons.Outlined.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Reset Sample Educational Dataset", color = Color.White, fontSize = 12.5.sp)
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onExportBackup, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Outlined.Backup, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Backup JSON", fontSize = 12.sp)
                    }
                    OutlinedButton(onClick = onRestoreBackup, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Outlined.Restore, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Restore JSON", fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = { showChangePwd = !showChangePwd }) {
                        Text("Change Password", fontSize = 12.sp)
                    }
                    TextButton(onClick = onClearAll) {
                        Text("Clear All Records", color = AppColors.DisputeRed, fontSize = 12.sp)
                    }
                }

                if (showChangePwd) {
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = currentPwd,
                        onValueChange = { currentPwd = it },
                        label = { Text("Current Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = newPwd,
                        onValueChange = { newPwd = it },
                        label = { Text("New Password (min 4 chars)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (!pwdFeedback.isNullOrBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(pwdFeedback!!, fontSize = 11.5.sp, color = AppColors.RoyalBlueButton)
                    }
                    Spacer(Modifier.height(6.dp))
                    Button(
                        onClick = {
                            if (onChangePassword(currentPwd, newPwd)) {
                                pwdFeedback = "Password updated."
                                currentPwd = ""
                                newPwd = ""
                                showChangePwd = false
                            } else {
                                pwdFeedback = "Check current password and min 4 chars."
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save New Password", color = Color.White)
                    }
                }
            }

            Button(
                onClick = onLockAndReturn,
                modifier = Modifier.fillMaxWidth().height(46.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.NavyCta)
            ) {
                Text("Lock & Return to Merchant View", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun AdminStatBox(label: String, count: String, modifier: Modifier = Modifier, accent: Color) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, AppColors.CardBorder)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(count, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = accent)
            Text(label, fontSize = 11.sp, color = AppColors.TextSecondary)
        }
    }
}

@Composable
private fun AdminModuleRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onPrimary: () -> Unit,
    onQuickAdd: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onPrimary() }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(icon, contentDescription = null, tint = AppColors.NavyCta, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(title, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitle, fontSize = 11.5.sp, color = AppColors.TextSecondary)
            }
        }
        IconButton(onClick = onQuickAdd, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Filled.Add, contentDescription = "Add", tint = AppColors.RoyalBlueButton, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
fun AdminTransactionManagementScreen(
    payments: List<PaymentWithDisputes>,
    onBack: () -> Unit,
    onAddPayment: () -> Unit,
    onEditPayment: (Long) -> Unit,
    onEditPaymentDetails: (Long) -> Unit,
    onUpdatePaymentStatus: (PaymentEntity, String) -> Unit,
    onDeletePayment: (Long) -> Unit
) {
    var filterQuery by remember { mutableStateOf("") }
    val filtered = remember(payments, filterQuery) {
        val q = filterQuery.trim().lowercase()
        if (q.isEmpty()) payments
        else payments.filter {
            it.payment.customerName.lowercase().contains(q) ||
                it.payment.transactionId.lowercase().contains(q) ||
                it.payment.paymentMethod.lowercase().contains(q)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.BgScreen)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(19.dp))
                }
                Text("Transactions (${filtered.size})", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(6.dp))
                DemoBadgePill()
            }
            Button(onClick = onAddPayment) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Add", fontSize = 12.sp)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = filterQuery,
                onValueChange = { filterQuery = it },
                label = { Text("Search customer, Txn ID, method") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            filtered.forEach { item ->
                val p = item.payment
                val hasActiveDispute = item.disputes.any {
                    !it.status.equals("Resolved", ignoreCase = true) &&
                        !it.status.equals("Closed", ignoreCase = true)
                }
                ScreenshotSectionCard(cornerRadius = 12) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(p.customerName, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                            Text(
                                text = "${p.dateText} • ${p.timeText} • ${p.paymentMethod}",
                                fontSize = 12.sp,
                                color = AppColors.TextSecondary
                            )
                            Text("Status: ${p.status}", fontSize = 11.5.sp, color = AppColors.RoyalBlueButton)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = Formatters.formatIndianCurrencyAlwaysDecimals(p.paymentAmount, false),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                color = if (hasActiveDispute) AppColors.TextSecondary else AppColors.GreenSettled
                            )
                            if (hasActiveDispute) {
                                Spacer(Modifier.height(3.dp))
                                DisputeRaisedStatusBadge()
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Settled", "Pending", "Disputed").forEach { st ->
                            val selected = p.status.equals(st, ignoreCase = true)
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onUpdatePaymentStatus(p, st) },
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) AppColors.TabSelectedBg else Color(0xFFF8FAFC),
                                border = BorderStroke(1.dp, if (selected) AppColors.RoyalBlueButton else AppColors.CardBorder)
                            ) {
                                Text(
                                    text = st,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (selected) AppColors.RoyalBlueButton else AppColors.TextSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { onEditPayment(p.id) }) { Text("Edit Entry", fontSize = 12.sp) }
                        TextButton(onClick = { onEditPaymentDetails(p.id) }) { Text("Edit Details", fontSize = 12.sp) }
                        IconButton(onClick = { onDeletePayment(p.id) }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = AppColors.DisputeRed, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminDisputeManagementScreen(
    disputes: List<DisputeWithPayment>,
    onBack: () -> Unit,
    onAddDispute: () -> Unit,
    onEditDispute: (Long) -> Unit,
    onUpdateDisputeStatus: (DisputeEntity, String) -> Unit,
    onDeleteDispute: (Long) -> Unit,
    onOpenDisputeDetails: (Long) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.BgScreen)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(19.dp))
                }
                Text("Disputes (${disputes.size})", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(6.dp))
                DemoBadgePill()
            }
            Button(onClick = onAddDispute) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Add", fontSize = 12.sp)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (disputes.isEmpty()) {
                ScreenshotSectionCard {
                    Text("No disputes recorded.", fontSize = 13.5.sp, color = AppColors.TextSecondary)
                }
            } else {
                disputes.forEach { item ->
                    val d = item.dispute
                    ScreenshotSectionCard(cornerRadius = 12) {
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { onOpenDisputeDetails(d.id) },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(d.customerFullName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Due ${d.dueDateDisplay} • ${d.disputeIdCode}", fontSize = 12.sp, color = AppColors.TextSecondary)
                            }
                            Text(
                                text = Formatters.formatIndianCurrencyAlwaysDecimals(d.disputeAmount, false),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                color = AppColors.AmberDispute
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("New Dispute", "Invoice Uploaded", "Under Review", "Resolved").forEach { st ->
                                val selected = d.status.equals(st, ignoreCase = true)
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onUpdateDisputeStatus(d, st) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (selected) AppColors.TabSelectedBg else Color(0xFFF8FAFC),
                                    border = BorderStroke(1.dp, if (selected) AppColors.RoyalBlueButton else AppColors.CardBorder)
                                ) {
                                    Text(
                                        text = st,
                                        fontSize = 11.sp,
                                        color = if (selected) AppColors.RoyalBlueButton else AppColors.TextSecondary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { onOpenDisputeDetails(d.id) }) { Text("View", fontSize = 12.sp) }
                            TextButton(onClick = { onEditDispute(d.id) }) { Text("Edit", fontSize = 12.sp) }
                            IconButton(onClick = { onDeleteDispute(d.id) }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = AppColors.DisputeRed, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminCustomerManagementScreen(
    customers: List<CustomerEntity>,
    onBack: () -> Unit,
    onAddCustomer: () -> Unit,
    onEditCustomer: (Long) -> Unit,
    onDeleteCustomer: (Long) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.BgScreen)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(19.dp))
                }
                Text("Customers (${customers.size})", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(6.dp))
                DemoBadgePill()
            }
            Button(onClick = onAddCustomer) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Add", fontSize = 12.sp)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (customers.isEmpty()) {
                ScreenshotSectionCard {
                    Text("No fictional customers saved yet.", fontSize = 13.5.sp, color = AppColors.TextSecondary)
                }
            } else {
                customers.forEach { c ->
                    ScreenshotSectionCard(cornerRadius = 12) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(c.fullName, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                                Text("${c.upiIdMasked} • ${c.phoneNumber}", fontSize = 12.sp, color = AppColors.TextSecondary)
                                if (c.notes.isNotBlank()) {
                                    Text(c.notes, fontSize = 11.5.sp, color = AppColors.TextMuted)
                                }
                            }
                            Row {
                                IconButton(onClick = { onEditCustomer(c.id) }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Outlined.Edit, contentDescription = "Edit", tint = AppColors.BlueAction, modifier = Modifier.size(16.dp))
                                }
                                IconButton(onClick = { onDeleteCustomer(c.id) }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = AppColors.DisputeRed, modifier = Modifier.size(16.dp))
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
fun CustomerEntryFormScreen(
    existingCustomer: CustomerEntity?,
    onSave: (CustomerEntity) -> Unit,
    onCancel: () -> Unit
) {
    var fullName by remember(existingCustomer) { mutableStateOf(existingCustomer?.fullName ?: "") }
    var shortName by remember(existingCustomer) { mutableStateOf(existingCustomer?.shortName ?: "") }
    var upiIdMasked by remember(existingCustomer) { mutableStateOf(existingCustomer?.upiIdMasked ?: "98***00@demo") }
    var phoneNumber by remember(existingCustomer) { mutableStateOf(existingCustomer?.phoneNumber ?: "9800000000") }
    var notes by remember(existingCustomer) { mutableStateOf(existingCustomer?.notes ?: "") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.BgScreen)
    ) {
        StandardMerchantTopBar(
            title = if (existingCustomer == null) "Add Customer (Demo)" else "Edit Customer",
            onBack = onCancel,
            isAdminMode = true
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(14.dp)
        ) {
            ScreenshotSectionCard {
                Text("Fictional Customer Record", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it; if (existingCustomer == null) shortName = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = shortName,
                    onValueChange = { shortName = it },
                    label = { Text("Short Display Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = upiIdMasked,
                    onValueChange = { upiIdMasked = it },
                    label = { Text("Masked UPI Handle (Demo)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    label = { Text("Demo Phone Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            val cleanFull = fullName.trim().ifEmpty { "Demo Customer" }
                            onSave(
                                CustomerEntity(
                                    id = existingCustomer?.id ?: 0L,
                                    fullName = cleanFull,
                                    shortName = shortName.trim().ifEmpty { cleanFull },
                                    upiIdMasked = upiIdMasked.trim().ifEmpty { "demo@upi" },
                                    phoneNumber = phoneNumber.trim(),
                                    notes = notes.trim(),
                                    createdAtMillis = existingCustomer?.createdAtMillis ?: System.currentTimeMillis()
                                )
                            )
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.RoyalBlueButton)
                    ) {
                        Text("Save", color = Color.White)
                    }
                }
            }
        }
    }
}
