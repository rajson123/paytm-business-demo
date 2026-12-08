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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.demo.merchantdashboard.data.local.entity.DisputeWithPayment
import com.demo.merchantdashboard.ui.components.DemoBadgePill
import com.demo.merchantdashboard.ui.components.DetailKeyValueRow
import com.demo.merchantdashboard.ui.components.ScreenshotSectionCard
import com.demo.merchantdashboard.ui.components.SoftHorizontalDivider
import com.demo.merchantdashboard.ui.components.UpiCircleBadge
import com.demo.merchantdashboard.ui.theme.AppColors
import com.demo.merchantdashboard.util.Formatters

private fun resolveFullDisputeCopyValue(label: String, displayValue: String): String {
    return when {
        label == "Dispute ID" && displayValue.contains("059226") ->
            "Dispute ID 20261203059226"
        label == "Transaction ID" && displayValue.contains("819226") ->
            "Transaction ID 20261113111060000328019450800819226"
        else -> "$label $displayValue"
    }
}

/**
 * SCREEN 3 - PAYMENT DISPUTED
 */
@Composable
fun PaymentDisputedScreen(
    disputeWithPayment: DisputeWithPayment?,
    isAdminMode: Boolean,
    onBack: () -> Unit,
    onEditDispute: (Long) -> Unit,
    onDeleteDispute: (Long) -> Unit,
    onViewPaymentDetails: (Long) -> Unit,
    onViewAllDisputes: () -> Unit,
    onUploadInvoice: (Long) -> Unit,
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
                .background(Color.White)
                .padding(horizontal = 8.dp, vertical = 6.dp),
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
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Payment Disputed",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary
                )
                if (isAdminMode) {
                    Spacer(modifier = Modifier.width(6.dp))
                    DemoBadgePill(onClick = onOpenAdminHub)
                }
            }
            if (isAdminMode && disputeWithPayment != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onEditDispute(disputeWithPayment.dispute.id) },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Edit Dispute",
                            tint = AppColors.BlueAction,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    IconButton(
                        onClick = { onDeleteDispute(disputeWithPayment.dispute.id) },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = "Delete Dispute",
                            tint = AppColors.DisputeRed,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }

        if (disputeWithPayment == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No dispute record found.",
                    color = AppColors.TextSecondary,
                    fontSize = 14.sp
                )
            }
            return
        }

        val dispute = disputeWithPayment.dispute
        val payment = disputeWithPayment.payment
        val (intPart, decPart) = Formatters.splitCurrencyParts(dispute.disputeAmount)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ScreenshotSectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(fontSize = 27.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)) {
                                append("₹$intPart")
                            }
                            withStyle(SpanStyle(fontSize = 23.sp, fontWeight = FontWeight.Normal, color = AppColors.TextSecondary)) {
                                append(decPart)
                            }
                        }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(AppColors.AmberDispute),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PriorityHigh,
                            contentDescription = "Disputed",
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = dispute.status,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppColors.AmberDispute
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "${dispute.disputeTime}, ${dispute.disputeDate}",
                    fontSize = 12.5.sp,
                    color = AppColors.TextSecondary
                )

                SoftHorizontalDivider()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("From", fontSize = 12.sp, color = AppColors.TextSecondary)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = dispute.customerName,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = payment?.paymentAppLabel ?: "Paid using Google Pay",
                            fontSize = 12.5.sp,
                            color = AppColors.TextSecondary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = payment?.upiIdMasked ?: "sabi***i05@oksbi",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = AppColors.TextPrimary
                        )
                    }
                    UpiCircleBadge()
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onViewPaymentDetails(dispute.paymentId) },
                shape = RoundedCornerShape(10.dp),
                color = AppColors.CardWhite,
                border = BorderStroke(1.dp, Color(0xFFC5D0DF))
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "View Payment Details",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = AppColors.BlueAction
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = AppColors.BlueAction,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            ScreenshotSectionCard {
                Text(
                    text = "Dispute Details",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                DetailKeyValueRow(
                    label = "Dispute ID :",
                    value = dispute.disputeIdCode,
                    showCopy = true,
                    copyValue = resolveFullDisputeCopyValue("Dispute ID", dispute.disputeIdCode),
                    onCopied = onCopied
                )
                DetailKeyValueRow(
                    label = "Transaction ID :",
                    value = dispute.transactionIdRef,
                    showCopy = true,
                    copyValue = resolveFullDisputeCopyValue("Transaction ID", dispute.transactionIdRef),
                    onCopied = onCopied
                )
                DetailKeyValueRow(
                    label = "Dispute Due Date :",
                    value = dispute.dueDate
                )
                DetailKeyValueRow(
                    label = "Disputed Amount :",
                    value = Formatters.formatIndianCurrencyAlwaysDecimals(dispute.disputeAmount)
                )
                if (!dispute.invoiceFileName.isNullOrBlank()) {
                    DetailKeyValueRow(
                        label = "Attached Invoice :",
                        value = dispute.invoiceFileName,
                        valueColor = AppColors.GreenSettled,
                        valueFontWeight = FontWeight.Medium
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onViewAllDisputes() },
                shape = RoundedCornerShape(10.dp),
                color = AppColors.CardWhite,
                border = BorderStroke(1.dp, Color(0xFFC5D0DF))
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "View All Disputes",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = AppColors.BlueAction
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = AppColors.BlueAction,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Button(
                onClick = { onUploadInvoice(dispute.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppColors.CyanPrimary,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Upload Invoice",
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
