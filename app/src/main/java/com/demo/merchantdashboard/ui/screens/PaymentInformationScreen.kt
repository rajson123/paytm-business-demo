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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.CurrencyRupee
import androidx.compose.material.icons.outlined.Edit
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
import com.demo.merchantdashboard.data.local.entity.OwnerProfileEntity
import com.demo.merchantdashboard.data.local.entity.PaymentWithDisputes
import com.demo.merchantdashboard.ui.components.DemoBadgePill
import com.demo.merchantdashboard.ui.components.DetailKeyValueRow
import com.demo.merchantdashboard.ui.components.ScreenshotSectionCard
import com.demo.merchantdashboard.ui.components.SoftHorizontalDivider
import com.demo.merchantdashboard.ui.theme.AppColors
import com.demo.merchantdashboard.util.Formatters

/**
 * SCREEN 2 - PAYMENT RECEIVED (INFORMATION)
 */
@Composable
fun PaymentInformationScreen(
    paymentWithDisputes: PaymentWithDisputes?,
    ownerProfile: OwnerProfileEntity?,
    isAdminMode: Boolean,
    onBack: () -> Unit,
    onEditPayment: (Long) -> Unit,
    onOpenPaymentDetails: (Long) -> Unit,
    onOpenDisputeDetails: (Long) -> Unit,
    onAddDisputeForPayment: (Long) -> Unit,
    onRefundClicked: () -> Unit,
    onOpenSupport: () -> Unit = {},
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
                    text = "Payment Received",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary
                )
                if (isAdminMode) {
                    Spacer(modifier = Modifier.width(6.dp))
                    DemoBadgePill(onClick = onOpenAdminHub)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isAdminMode && paymentWithDisputes != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onEditPayment(paymentWithDisputes.payment.id) }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Edit Payment",
                            tint = AppColors.BlueAction,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Edit",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AppColors.BlueAction
                        )
                    }
                }
                Text(
                    text = "Help",
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppColors.BlueAction,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onOpenSupport() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        if (paymentWithDisputes == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Payment not found.",
                    color = AppColors.TextSecondary,
                    fontSize = 14.sp
                )
            }
            return
        }

        val payment = paymentWithDisputes.payment
        val primaryDispute = paymentWithDisputes.disputes.firstOrNull()
        val (intPart, decPart) = Formatters.splitCurrencyParts(payment.paymentAmount)
        val ownerName = ownerProfile?.ownerName?.ifBlank { "Sanjay Kumar Panth" } ?: "Sanjay Kumar Panth"

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ScreenshotSectionCard(cornerRadius = 14) {
                Text(
                    text = "Amount",
                    fontSize = 12.5.sp,
                    color = AppColors.TextSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(fontSize = 27.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)) {
                                append("₹ $intPart")
                            }
                            withStyle(SpanStyle(fontSize = 23.sp, fontWeight = FontWeight.Normal, color = AppColors.TextSecondary)) {
                                append(decPart)
                            }
                        }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(21.dp)
                            .clip(CircleShape)
                            .background(AppColors.GreenSettled),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Paid",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = Formatters.amountToIndianWords(payment.paymentAmount),
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = AppColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Paid at ${payment.timeText}, ${payment.dateText}",
                    fontSize = 12.5.sp,
                    color = AppColors.TextSecondary
                )

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onRefundClicked() },
                    shape = RoundedCornerShape(10.dp),
                    color = AppColors.CardWhite,
                    border = BorderStroke(1.dp, AppColors.CardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFF3F4F6)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CurrencyRupee,
                                    contentDescription = null,
                                    tint = AppColors.TextMuted,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Refund to Customer",
                                fontSize = 13.5.sp,
                                color = AppColors.TextMuted
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = AppColors.TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                SoftHorizontalDivider()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("From", fontSize = 12.sp, color = AppColors.TextSecondary)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = payment.customerName,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = payment.paymentAppLabel,
                            fontSize = 12.5.sp,
                            color = AppColors.TextSecondary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(AppColors.AvatarBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = Formatters.initialsFromName(payment.customerName),
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                SoftHorizontalDivider()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("To", fontSize = 12.sp, color = AppColors.TextSecondary)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = ownerName,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Counter Name (POS ID): ${payment.counterName}",
                            fontSize = 12.5.sp,
                            color = AppColors.TextSecondary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(AppColors.AvatarBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = Formatters.initialsFromName(ownerName),
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            ScreenshotSectionCard(cornerRadius = 14) {
                Text(
                    text = "Dispute Details",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (primaryDispute != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Dispute Amount", fontSize = 13.5.sp, color = AppColors.TextSecondary)
                        Text(
                            text = Formatters.formatIndianCurrencyAlwaysDecimals(
                                primaryDispute.disputeAmount,
                                withSpace = false
                            ),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = AppColors.TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = primaryDispute.disputeDate,
                        fontSize = 12.5.sp,
                        color = AppColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onOpenDisputeDetails(primaryDispute.id) }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "View Dispute Details",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = AppColors.BlueAction
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = AppColors.BlueAction,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                } else {
                    Text(
                        text = "No dispute recorded for this payment.",
                        fontSize = 13.sp,
                        color = AppColors.TextSecondary
                    )
                    if (isAdminMode) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "+ Add Dispute Record >",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = AppColors.BlueAction,
                            modifier = Modifier.clickable { onAddDisputeForPayment(payment.id) }
                        )
                    }
                }
            }

            ScreenshotSectionCard(
                modifier = Modifier.clickable { onOpenPaymentDetails(payment.id) },
                cornerRadius = 14
            ) {
                Text(
                    text = "Amount Details",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                DetailKeyValueRow(
                    label = "Payment Amount",
                    value = Formatters.formatIndianCurrencyAlwaysDecimals(payment.paymentAmount)
                )
                DetailKeyValueRow(
                    label = "Settled Amount",
                    value = Formatters.formatIndianCurrencyAlwaysDecimals(payment.settledAmount),
                    labelFontWeight = FontWeight.Bold,
                    valueFontWeight = FontWeight.Bold,
                    labelColor = AppColors.TextPrimary,
                    valueColor = AppColors.TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
