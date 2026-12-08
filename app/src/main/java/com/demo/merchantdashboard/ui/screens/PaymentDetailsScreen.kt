package com.demo.merchantdashboard.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.demo.merchantdashboard.data.local.entity.PaymentEntity
import com.demo.merchantdashboard.ui.components.DemoBadgePill
import com.demo.merchantdashboard.ui.components.DetailKeyValueRow
import com.demo.merchantdashboard.ui.components.DisputeRaisedStatusBadge
import com.demo.merchantdashboard.ui.components.ScreenshotSectionCard
import com.demo.merchantdashboard.ui.components.SoftHorizontalDivider
import com.demo.merchantdashboard.ui.components.UpiArrowBadge
import com.demo.merchantdashboard.ui.theme.AppColors
import com.demo.merchantdashboard.util.Formatters

private fun resolveFullCopyValue(label: String, displayValue: String): String {
    return when {
        label == "Order ID" && displayValue == "SBI...510fa2" ->
            "Order ID SBI99506be5b3d54f4b937afa24e2510fa2"
        label == "Transaction ID" && displayValue == "202...819226" ->
            "Transaction ID 20261113111060000328019450800819226"
        label == "RRN" && displayValue == "631...764823" ->
            "RRN 631737764823"
        label == "Reference Number" && displayValue == "631...303579" ->
            "Reference Number 631737303579"
        else -> "$label $displayValue"
    }
}

/**
 * SCREEN 1 - PAYMENT DETAILS
 */
@Composable
fun PaymentDetailsScreen(
    payment: PaymentEntity?,
    hasActiveDispute: Boolean = false,
    isAdminMode: Boolean,
    onBack: () -> Unit,
    onEditDetails: (Long) -> Unit,
    onCopied: (String) -> Unit,
    onOpenAdminHub: () -> Unit = {}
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
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = AppColors.TextPrimary,
                        modifier = Modifier.size(19.dp)
                    )
                }
                if (isAdminMode) {
                    Spacer(modifier = Modifier.width(4.dp))
                    DemoBadgePill(onClick = onOpenAdminHub)
                }
            }
            if (isAdminMode && payment != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onEditDetails(payment.id) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Edit Payment Details",
                        tint = AppColors.BlueAction,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Edit",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AppColors.BlueAction
                    )
                }
            }
        }

        if (payment == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No payment record selected.",
                    color = AppColors.TextSecondary,
                    fontSize = 14.sp
                )
            }
            return
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ScreenshotSectionCard {
                Text(
                    text = "Amount Details",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                DetailKeyValueRow(
                    label = "Payment Amount",
                    value = Formatters.formatIndianCurrencyAlwaysDecimals(payment.paymentAmount),
                    labelColor = AppColors.TextSecondary,
                    valueColor = AppColors.TextPrimary
                )
                SoftHorizontalDivider()
                DetailKeyValueRow(
                    label = "Settled Amount",
                    value = Formatters.formatIndianCurrencyAlwaysDecimals(payment.settledAmount),
                    labelFontWeight = FontWeight.Bold,
                    valueFontWeight = FontWeight.Bold,
                    labelColor = AppColors.TextPrimary,
                    valueColor = AppColors.TextPrimary
                )
                if (hasActiveDispute) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        DisputeRaisedStatusBadge()
                    }
                }
            }

            ScreenshotSectionCard {
                Text(
                    text = "Customer Details",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Name:",
                        fontSize = 13.5.sp,
                        color = AppColors.TextSecondary
                    )
                    Text(
                        text = payment.customerName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal,
                        color = AppColors.TextPrimary
                    )
                }
            }

            ScreenshotSectionCard {
                Text(
                    text = "Payment Details",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                DetailKeyValueRow(
                    label = "Payment Option:",
                    value = payment.paymentMethod,
                    trailingAccessory = { UpiArrowBadge() }
                )
                DetailKeyValueRow(
                    label = "UPI ID:",
                    value = payment.upiIdMasked
                )
                DetailKeyValueRow(
                    label = "Order ID:",
                    value = payment.orderId,
                    showCopy = true,
                    copyValue = resolveFullCopyValue("Order ID", payment.orderId),
                    onCopied = onCopied
                )
                DetailKeyValueRow(
                    label = "Transaction ID:",
                    value = payment.transactionId,
                    showCopy = true,
                    copyValue = resolveFullCopyValue("Transaction ID", payment.transactionId),
                    onCopied = onCopied
                )
                DetailKeyValueRow(
                    label = "RRN",
                    value = payment.rrn,
                    showCopy = true,
                    copyValue = resolveFullCopyValue("RRN", payment.rrn),
                    onCopied = onCopied,
                    leadingAccessory = {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = "RRN Info",
                            tint = AppColors.BlueLink,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                )
                DetailKeyValueRow(
                    label = "Counter Name (POS ID):",
                    value = payment.counterName
                )
            }

            ScreenshotSectionCard {
                Text(
                    text = "Settlement Details",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                DetailKeyValueRow(
                    label = "Settlement Date :",
                    value = payment.settlementDate
                )
                DetailKeyValueRow(
                    label = "Reference Number :",
                    value = payment.settlementReference,
                    showCopy = true,
                    copyValue = resolveFullCopyValue("Reference Number", payment.settlementReference),
                    onCopied = onCopied
                )
                DetailKeyValueRow(
                    label = "Settled Directly Via :",
                    value = payment.settledVia
                )
            }

            ScreenshotSectionCard {
                Text(
                    text = "Other Details",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                DetailKeyValueRow(
                    label = "Comment:",
                    value = payment.comment
                )
                DetailKeyValueRow(
                    label = "Response Code:",
                    value = payment.responseCode
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
