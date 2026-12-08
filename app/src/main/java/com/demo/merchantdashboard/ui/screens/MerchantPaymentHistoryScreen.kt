package com.demo.merchantdashboard.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.demo.merchantdashboard.data.local.entity.DisputeWithPayment
import com.demo.merchantdashboard.data.local.entity.OwnerProfileEntity
import com.demo.merchantdashboard.data.local.entity.PaymentWithDisputes
import com.demo.merchantdashboard.ui.components.DemoBadgePill
import com.demo.merchantdashboard.ui.components.DisputeRaisedStatusBadge
import com.demo.merchantdashboard.ui.components.ScreenshotSectionCard
import com.demo.merchantdashboard.ui.components.SoftHorizontalDivider
import com.demo.merchantdashboard.ui.theme.AppColors
import com.demo.merchantdashboard.ui.viewmodel.HistoryFilterState
import com.demo.merchantdashboard.util.Formatters

/**
 * SCREEN 4 - MERCHANT PAYMENT HISTORY
 * Matches Paytm for Business reference screenshot.
 */
@Composable
fun MerchantPaymentHistoryScreen(
    ownerProfile: OwnerProfileEntity?,
    payments: List<PaymentWithDisputes>,
    allPaymentsRaw: List<PaymentWithDisputes>,
    disputes: List<DisputeWithPayment>,
    filterState: HistoryFilterState,
    searchQuery: String = "",
    isAdminMode: Boolean,
    initialSearchOpen: Boolean = false,
    onBack: () -> Unit,
    onExportBackup: () -> Unit,
    onTabChange: (Int) -> Unit,
    onDateFilterChange: (String) -> Unit,
    onCounterFilterChange: (String) -> Unit,
    onSourceFilterChange: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenPaymentInfo: (Long) -> Unit,
    onOpenDisputeDetails: (Long) -> Unit,
    onAddPayment: () -> Unit,
    onEditPayment: (Long) -> Unit,
    onDeletePayment: (Long) -> Unit,
    onUploadDisputeInvoice: (Long) -> Unit,
    onDemoLoanClick: () -> Unit,
    onOpenAdminHub: () -> Unit = {}
) {
    val activeDispute = disputes.firstOrNull()?.dispute
    val ownerName = ownerProfile?.ownerName?.ifBlank { "Sanjay Kumar Panth" } ?: "Sanjay Kumar Panth"

    val dateOptions = remember(allPaymentsRaw) {
        listOf("All") + allPaymentsRaw.map { it.payment.dateGroupLabel }.distinct()
    }
    val counterOptions = remember(allPaymentsRaw) {
        listOf("All") + allPaymentsRaw.map { it.payment.counterName }.distinct()
    }
    val sourceOptions = remember(allPaymentsRaw) {
        listOf("All") + allPaymentsRaw.map { it.payment.paymentMethod }.distinct()
    }

    var searchExpanded by remember(initialSearchOpen) {
        mutableStateOf(initialSearchOpen || searchQuery.isNotBlank())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = AppColors.TextPrimary,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Text(
                    text = ownerName,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (isAdminMode) {
                    Spacer(modifier = Modifier.width(6.dp))
                    DemoBadgePill(onClick = onOpenAdminHub)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isAdminMode) {
                    IconButton(
                        onClick = {
                            if (searchExpanded) onSearchQueryChange("")
                            searchExpanded = !searchExpanded
                        },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = if (searchExpanded) Icons.Filled.Close else Icons.Filled.Search,
                            contentDescription = "Search Payments",
                            tint = AppColors.TextPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(onClick = onAddPayment, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Add Payment",
                            tint = AppColors.BlueAction,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
                IconButton(onClick = onExportBackup, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = Icons.Filled.Download,
                        contentDescription = "Download / Backup Statement",
                        tint = AppColors.TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        if (searchExpanded) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Search customer, TXN ID, UPI ID, or amount...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Dispute Raised Pink Alert Card
            if (activeDispute != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = AppColors.DisputeCardPink
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(AppColors.DisputeRed),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PriorityHigh,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Dispute Raised",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.TextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        val amtText = Formatters.formatIndianCurrency(
                            activeDispute.disputeAmount,
                            withSpace = false
                        )
                        Text(
                            text = "${activeDispute.customerFullName} has disputed your $amtText payment from ${activeDispute.paymentDate}. Your money is safe. Upload invoice by ${activeDispute.dueDateDisplay} to avoid a deduction from your settlement.",
                            fontSize = 13.sp,
                            lineHeight = 18.5.sp,
                            color = AppColors.TextPrimary,
                            modifier = Modifier.padding(start = 28.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { onUploadDisputeInvoice(activeDispute.id) },
                            shape = RoundedCornerShape(20.dp),
                            color = AppColors.DisputeBtnBg
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Upload Invoice or Challan",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF0066CC)
                                )
                            }
                        }
                    }
                }
            }

            // Segmented Pill Toggle: Payments | Bank Settlements
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .padding(horizontal = 14.dp),
                shape = RoundedCornerShape(20.dp),
                color = AppColors.CardWhite,
                border = BorderStroke(1.dp, AppColors.CardBorder)
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    val isPayments = filterState.activeTab == 0
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isPayments) Color.White else Color.Transparent)
                            .then(
                                if (isPayments) Modifier.border(
                                    1.2.dp,
                                    AppColors.TabSelectedBorder,
                                    RoundedCornerShape(20.dp)
                                ) else Modifier
                            )
                            .clickable { onTabChange(0) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Payments",
                            fontSize = 13.5.sp,
                            fontWeight = if (isPayments) FontWeight.Bold else FontWeight.Medium,
                            color = if (isPayments) AppColors.TabSelectedBorder else AppColors.TextPrimary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (!isPayments) Color.White else Color.Transparent)
                            .then(
                                if (!isPayments) Modifier.border(
                                    1.2.dp,
                                    AppColors.TabSelectedBorder,
                                    RoundedCornerShape(20.dp)
                                ) else Modifier
                            )
                            .clickable { onTabChange(1) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Bank Settlements",
                            fontSize = 13.5.sp,
                            fontWeight = if (!isPayments) FontWeight.Bold else FontWeight.Medium,
                            color = if (!isPayments) AppColors.TabSelectedBorder else AppColors.TextPrimary
                        )
                    }
                }
            }

            // Filter Chips Row (Date Range primary dark navy, Counter Name & Payment Source white)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterDropdownChip(
                    label = if (filterState.dateRangeFilter == "All") "Date Range" else filterState.dateRangeFilter,
                    options = dateOptions,
                    isPrimary = true,
                    onSelected = onDateFilterChange
                )
                FilterDropdownChip(
                    label = if (filterState.counterFilter == "All") "Counter Name" else filterState.counterFilter,
                    options = counterOptions,
                    isPrimary = false,
                    onSelected = onCounterFilterChange
                )
                FilterDropdownChip(
                    label = if (filterState.sourceFilter == "All") "Payment Source" else filterState.sourceFilter,
                    options = sourceOptions,
                    isPrimary = false,
                    onSelected = onSourceFilterChange
                )
            }

            if (filterState.activeTab == 1) {
                val settledGroups = payments.groupBy { it.payment.settlementDate.ifBlank { it.payment.dateText } }
                if (settledGroups.isEmpty()) {
                    ScreenshotSectionCard(modifier = Modifier.padding(horizontal = 14.dp)) {
                        Text(
                            text = "No bank settlements found.",
                            fontSize = 13.5.sp,
                            color = AppColors.TextSecondary
                        )
                    }
                } else {
                    settledGroups.forEach { (dateLabel, items) ->
                        val totalSettled = items.sumOf { it.payment.settledAmount }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(AppColors.DateStripBg)
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = dateLabel,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.TextPrimary
                            )
                        }
                        ScreenshotSectionCard(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            cornerRadius = 14
                        ) {
                            Text(
                                text = "${Formatters.formatIndianCurrency(totalSettled, false)} settled to ${ownerProfile?.bankSettlementName ?: "CANARA BANK"} - ${ownerProfile?.bankAccountLast4 ?: "7857"}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.TextPrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            items.forEach { item ->
                                val linkedDispute = item.disputes.firstOrNull {
                                    !it.status.equals("Resolved", ignoreCase = true) &&
                                        !it.status.equals("Closed", ignoreCase = true)
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            if (linkedDispute != null) onOpenDisputeDetails(linkedDispute.id)
                                            else onOpenPaymentInfo(item.payment.id)
                                        }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Ref: ${item.payment.settlementReference} • ${item.payment.customerName} • ${Formatters.formatIndianCurrency(item.payment.settledAmount, false)}",
                                        fontSize = 12.5.sp,
                                        color = AppColors.TextSecondary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (linkedDispute != null) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        DisputeRaisedStatusBadge()
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                if (payments.isEmpty()) {
                    ScreenshotSectionCard(modifier = Modifier.padding(horizontal = 14.dp)) {
                        Text(
                            text = "No payments recorded. Open Admin Panel from the menu to add payments.",
                            fontSize = 13.5.sp,
                            color = AppColors.TextSecondary
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                    ) {
                        payments.forEachIndexed { idx, item ->
                            val p = item.payment
                            val linkedDispute = item.disputes.firstOrNull {
                                !it.status.equals("Resolved", ignoreCase = true) &&
                                    !it.status.equals("Closed", ignoreCase = true)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenPaymentInfo(p.id) }
                                    .padding(vertical = 11.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AccountBalance,
                                    contentDescription = null,
                                    tint = AppColors.NavyCta,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(21.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = p.timeText,
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = AppColors.TextPrimary
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = p.customerName,
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = AppColors.TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = Formatters.formatIndianCurrency(p.paymentAmount, false),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = AppColors.TextPrimary
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Bank Account",
                                            fontSize = 12.sp,
                                            color = AppColors.TextSecondary
                                        )
                                        if (linkedDispute != null && isAdminMode) {
                                            DisputeRaisedStatusBadge()
                                        }
                                    }
                                }
                                if (isAdminMode) {
                                    IconButton(
                                        onClick = { onEditPayment(p.id) },
                                        modifier = Modifier.size(26.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Edit,
                                            contentDescription = "Edit Payment",
                                            tint = AppColors.BlueAction,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeletePayment(p.id) },
                                        modifier = Modifier.size(26.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Delete,
                                            contentDescription = "Delete Payment",
                                            tint = AppColors.DisputeRed,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }
                            if (idx < payments.lastIndex) {
                                SoftHorizontalDivider()
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun FilterDropdownChip(
    label: String,
    options: List<String>,
    isPrimary: Boolean,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Surface(
            modifier = Modifier
                .height(34.dp)
                .clip(RoundedCornerShape(17.dp))
                .clickable { expanded = true },
            shape = RoundedCornerShape(17.dp),
            color = if (isPrimary) AppColors.NavyCta else AppColors.CardWhite,
            border = if (isPrimary) null else BorderStroke(1.dp, Color(0xFFDCE1EA))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    fontSize = 12.5.sp,
                    fontWeight = if (isPrimary) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (isPrimary) Color.White else AppColors.TextPrimary,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    tint = if (isPrimary) Color.White else AppColors.TextPrimary,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(opt) },
                    onClick = {
                        onSelected(opt)
                        expanded = false
                    }
                )
            }
        }
    }
}
