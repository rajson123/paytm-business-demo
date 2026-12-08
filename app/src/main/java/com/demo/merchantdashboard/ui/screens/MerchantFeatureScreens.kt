package com.demo.merchantdashboard.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.demo.merchantdashboard.R
import com.demo.merchantdashboard.data.local.entity.DisputeWithPayment
import com.demo.merchantdashboard.data.local.entity.OwnerProfileEntity
import com.demo.merchantdashboard.data.local.entity.PaymentWithDisputes
import com.demo.merchantdashboard.ui.components.DemoBadgePill
import com.demo.merchantdashboard.ui.components.DetailKeyValueRow
import com.demo.merchantdashboard.ui.components.DisputeRaisedStatusBadge
import com.demo.merchantdashboard.ui.components.ScreenshotSectionCard
import com.demo.merchantdashboard.ui.components.SoftHorizontalDivider
import com.demo.merchantdashboard.ui.theme.AppColors
import com.demo.merchantdashboard.util.Formatters

@Composable
fun StandardMerchantTopBar(
    title: String,
    onBack: () -> Unit,
    isAdminMode: Boolean = false,
    onOpenAdminHub: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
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
                text = title,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = AppColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (isAdminMode) {
                Spacer(modifier = Modifier.width(6.dp))
                DemoBadgePill(onClick = onOpenAdminHub)
            }
        }
    }
}

@Composable
fun EducationalDisclaimerCard(compact: Boolean = false) {
    ScreenshotSectionCard(cornerRadius = 14) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.paytm_business_logo),
                contentDescription = "Paytm for Business Educational Demo",
                modifier = Modifier
                    .size(if (compact) 44.dp else 54.dp)
                    .clip(RoundedCornerShape(10.dp)),
                contentScale = ContentScale.Fit
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Paytm for Business – Educational Demo",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.NavyCta
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "College educational demonstration project using fictional sample data and local Room SQLite storage only. Does not connect to live Paytm APIs or process real money.",
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp,
                    color = AppColors.TextSecondary
                )
            }
        }
    }
}

@Composable
fun MerchantMenuDrawerOverlay(
    ownerProfile: OwnerProfileEntity?,
    isAdminMode: Boolean,
    onDismiss: () -> Unit,
    onOpenPayments: () -> Unit,
    onOpenBankSettlements: () -> Unit,
    onOpenDisputes: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenQr: () -> Unit,
    onOpenOffers: () -> Unit,
    onOpenCashback: () -> Unit,
    onOpenRefer: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onLockAdmin: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable { onDismiss() }
    ) {
        Surface(
            modifier = Modifier
                .fillMaxHeight()
                .width(292.dp)
                .clickable(enabled = false) {},
            color = AppColors.CardWhite,
            shadowElevation = 10.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AppColors.NavyCta)
                        .padding(horizontal = 16.dp, vertical = 18.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.paytm_business_logo),
                                contentDescription = "App Logo",
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                                contentScale = ContentScale.Fit
                            )
                            IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Close Menu",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = ownerProfile?.businessName?.ifBlank { "Panth General Store" }
                                ?: "Panth General Store",
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = ownerProfile?.ownerName?.ifBlank { "Merchant Owner" }
                                ?: "Merchant Owner",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }

                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    DrawerNavRow(Icons.Outlined.Payments, "All Payments") {
                        onDismiss(); onOpenPayments()
                    }
                    DrawerNavRow(Icons.Filled.AccountBalance, "Bank Settlements") {
                        onDismiss(); onOpenBankSettlements()
                    }
                    DrawerNavRow(Icons.Outlined.ReportProblem, "All Disputes") {
                        onDismiss(); onOpenDisputes()
                    }
                    DrawerNavRow(Icons.Filled.QrCode2, "Receive Payments QR") {
                        onDismiss(); onOpenQr()
                    }
                    DrawerNavRow(Icons.Outlined.WorkspacePremium, "My Cashback") {
                        onDismiss(); onOpenCashback()
                    }
                    DrawerNavRow(Icons.Outlined.LocalOffer, "Offers For You") {
                        onDismiss(); onOpenOffers()
                    }
                    DrawerNavRow(Icons.Outlined.Group, "Refer & Win") {
                        onDismiss(); onOpenRefer()
                    }
                    DrawerNavRow(Icons.Filled.Notifications, "Notifications") {
                        onDismiss(); onOpenNotifications()
                    }
                    DrawerNavRow(Icons.Outlined.Person, "Merchant Profile & About") {
                        onDismiss(); onOpenProfile()
                    }
                    DrawerNavRow(Icons.Outlined.SupportAgent, "Help & Support") {
                        onDismiss(); onOpenSupport()
                    }
                }

                HorizontalDivider(color = AppColors.DividerLight)

                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            onDismiss()
                            onOpenAdminPanel()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppColors.RoyalBlueButton,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isAdminMode) "Open Admin Dashboard" else "Admin Panel (Password Protected)",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (isAdminMode) {
                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onLockAdmin()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Lock Admin Session", fontSize = 12.5.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerNavRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = AppColors.NavyCta,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = AppColors.TextPrimary
        )
    }
}

@Composable
fun BankSettlementsScreen(
    ownerProfile: OwnerProfileEntity?,
    payments: List<PaymentWithDisputes>,
    onBack: () -> Unit,
    onOpenPaymentInfo: (Long) -> Unit,
    onOpenDisputeDetails: (Long) -> Unit,
    onExportStatement: () -> Unit
) {
    val totalSettledAll = payments.sumOf { it.payment.settledAmount }
    val bankName = ownerProfile?.bankSettlementName?.ifBlank { "CANARA BANK" } ?: "CANARA BANK"
    val bankLast4 = ownerProfile?.bankAccountLast4?.ifBlank { "7857" } ?: "7857"
    val groups = payments.groupBy { it.payment.settlementDate.ifBlank { it.payment.dateText } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.BgScreen)
    ) {
        StandardMerchantTopBar(title = "Bank Settlements", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ScreenshotSectionCard(cornerRadius = 14) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Settlement Account", fontSize = 12.sp, color = AppColors.TextSecondary)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "$bankName •••• $bankLast4",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.TextPrimary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE7EFFA)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccountBalance,
                            contentDescription = null,
                            tint = AppColors.NavyCta,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
                SoftHorizontalDivider()
                DetailKeyValueRow(
                    label = "Total Settled (Sample)",
                    value = Formatters.formatIndianCurrencyAlwaysDecimals(totalSettledAll),
                    valueFontWeight = FontWeight.Bold,
                    valueColor = AppColors.GreenSettled
                )
                Spacer(Modifier.height(6.dp))
                OutlinedButton(
                    onClick = onExportStatement,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Export Settlement JSON Statement", fontSize = 13.sp)
                }
            }

            if (groups.isEmpty()) {
                ScreenshotSectionCard {
                    Text("No bank settlements available.", fontSize = 13.5.sp, color = AppColors.TextSecondary)
                }
            } else {
                groups.forEach { (dateLabel, items) ->
                    val dayTotal = items.sumOf { it.payment.settledAmount }
                    ScreenshotSectionCard(cornerRadius = 14) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(dateLabel, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
                            Text(
                                text = Formatters.formatIndianCurrencyAlwaysDecimals(dayTotal, false),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.NavyCta
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        items.forEachIndexed { idx, item ->
                            val activeDispute = item.disputes.firstOrNull {
                                !it.status.equals("Resolved", ignoreCase = true) &&
                                    !it.status.equals("Closed", ignoreCase = true)
                            }
                            val hasActiveDispute = activeDispute != null
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (activeDispute != null) {
                                            onOpenDisputeDetails(activeDispute.id)
                                        } else {
                                            onOpenPaymentInfo(item.payment.id)
                                        }
                                    }
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.payment.customerName, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                                    Text(
                                        text = "Ref: ${item.payment.settlementReference} • ${item.payment.settledVia}",
                                        fontSize = 11.5.sp,
                                        color = AppColors.TextSecondary
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = Formatters.formatIndianCurrencyAlwaysDecimals(item.payment.settledAmount, false),
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (hasActiveDispute) AppColors.TextSecondary else AppColors.GreenSettled
                                    )
                                    if (hasActiveDispute) {
                                        Spacer(Modifier.height(3.dp))
                                        DisputeRaisedStatusBadge()
                                    }
                                }
                            }
                            if (idx < items.lastIndex) SoftHorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MerchantProfileScreen(
    ownerProfile: OwnerProfileEntity?,
    isAdminMode: Boolean,
    onBack: () -> Unit,
    onEditProfile: () -> Unit,
    onOpenAdminLogin: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.BgScreen)
    ) {
        StandardMerchantTopBar(title = "Merchant Profile", onBack = onBack, isAdminMode = isAdminMode)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ScreenshotSectionCard(cornerRadius = 14) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(AppColors.AvatarBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = Formatters.initialsFromName(ownerProfile?.ownerName ?: "MP"),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = ownerProfile?.ownerName ?: "Merchant Owner",
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.TextPrimary
                        )
                        Text(
                            text = ownerProfile?.businessName ?: "Educational Store",
                            fontSize = 13.sp,
                            color = AppColors.TextSecondary
                        )
                    }
                }
                SoftHorizontalDivider()
                DetailKeyValueRow(label = "Shop Address", value = ownerProfile?.shopAddress ?: "-")
                DetailKeyValueRow(label = "Mobile Number", value = ownerProfile?.mobileNumber ?: "-")
                DetailKeyValueRow(label = "Default Counter (POS)", value = ownerProfile?.defaultCounterName ?: "PAYTM_POS")
                DetailKeyValueRow(
                    label = "Linked Bank",
                    value = "${ownerProfile?.bankSettlementName ?: "CANARA BANK"} - ${ownerProfile?.bankAccountLast4 ?: "7857"}"
                )

                Spacer(Modifier.height(10.dp))
                if (isAdminMode) {
                    Button(
                        onClick = onEditProfile,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.RoyalBlueButton)
                    ) {
                        Text("Edit Merchant Profile", color = Color.White)
                    }
                } else {
                    OutlinedButton(
                        onClick = onOpenAdminLogin,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Unlock Admin Panel to Edit", fontSize = 12.5.sp)
                    }
                }
            }

            EducationalDisclaimerCard()
        }
    }
}

@Composable
fun QrPaymentScreen(
    ownerProfile: OwnerProfileEntity?,
    onBack: () -> Unit,
    onShareSimulated: () -> Unit
) {
    val businessName = ownerProfile?.businessName?.ifBlank { ownerProfile.ownerName } ?: "Panth General Store"
    val counterName = ownerProfile?.defaultCounterName?.ifBlank { "PAYTM_POS" } ?: "PAYTM_POS"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.BgScreen)
    ) {
        StandardMerchantTopBar(title = "My Business QR", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ScreenshotSectionCard(cornerRadius = 18) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.paytm_business_logo),
                        contentDescription = "Paytm for Business Educational Logo",
                        modifier = Modifier.height(52.dp),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = businessName,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "POS ID: $counterName • demo.merchant@upi",
                        fontSize = 12.sp,
                        color = AppColors.TextSecondary
                    )
                    Spacer(Modifier.height(16.dp))
                    SimulatedQrMatrix(
                        seedText = "$businessName-$counterName",
                        modifier = Modifier.size(205.dp)
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "Simulated Educational QR Code (Non-transactional)",
                        fontSize = 11.5.sp,
                        color = AppColors.TextMuted,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = onShareSimulated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = RoundedCornerShape(22.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.NavyCta)
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Share QR Preview", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            EducationalDisclaimerCard(compact = true)
        }
    }
}

@Composable
private fun SimulatedQrMatrix(seedText: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.5.dp, AppColors.NavyCta)
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
            val grid = 15
            val cell = size.width / grid
            val hash = seedText.hashCode()

            fun drawFinder(startCol: Int, startRow: Int) {
                val x = startCol * cell
                val y = startRow * cell
                drawRect(Color(0xFF0E2C6E), Offset(x, y), Size(cell * 4, cell * 4))
                drawRect(Color.White, Offset(x + cell * 0.7f, y + cell * 0.7f), Size(cell * 2.6f, cell * 2.6f))
                drawRect(Color(0xFF00A7DF), Offset(x + cell * 1.3f, y + cell * 1.3f), Size(cell * 1.4f, cell * 1.4f))
            }

            drawFinder(0, 0)
            drawFinder(grid - 4, 0)
            drawFinder(0, grid - 4)

            for (r in 0 until grid) {
                for (c in 0 until grid) {
                    val inTopLeft = r < 5 && c < 5
                    val inTopRight = r < 5 && c >= grid - 5
                    val inBottomLeft = r >= grid - 5 && c < 5
                    if (!inTopLeft && !inTopRight && !inBottomLeft) {
                        val bit = ((r * 31 + c * 17 + hash) and 0x7)
                        if (bit % 2 == 0) {
                            drawRect(
                                color = Color(0xFF141821),
                                topLeft = Offset(c * cell + 1f, r * cell + 1f),
                                size = Size(cell - 2f, cell - 2f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsScreen(
    disputes: List<DisputeWithPayment>,
    payments: List<PaymentWithDisputes>,
    onBack: () -> Unit,
    onOpenDisputeDetails: (Long) -> Unit,
    onOpenPaymentInfo: (Long) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.BgScreen)
    ) {
        StandardMerchantTopBar(title = "Notifications", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            disputes.forEach { item ->
                val d = item.dispute
                ScreenshotSectionCard(
                    modifier = Modifier.clickable { onOpenDisputeDetails(d.id) },
                    cornerRadius = 14
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(AppColors.DisputeRed),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.PriorityHigh, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Dispute Raised • ${d.customerName}", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${Formatters.formatIndianCurrencyAlwaysDecimals(d.disputeAmount, false)} • Due ${d.dueDateDisplay}",
                                fontSize = 12.sp,
                                color = AppColors.TextSecondary
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = AppColors.BlueAction)
                    }
                }
            }

            payments.take(3).forEach { item ->
                val p = item.payment
                ScreenshotSectionCard(
                    modifier = Modifier.clickable { onOpenPaymentInfo(p.id) },
                    cornerRadius = 14
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(AppColors.GreenSettled),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Notifications, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Payment ${p.status}: ${p.customerName}", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "${Formatters.formatIndianCurrencyAlwaysDecimals(p.paymentAmount, false)} • ${p.timeText}, ${p.dateText}",
                                fontSize = 12.sp,
                                color = AppColors.TextSecondary
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = AppColors.TextMuted)
                    }
                }
            }
        }
    }
}

@Composable
fun OffersScreen(
    onBack: () -> Unit,
    onNotify: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.BgScreen)
    ) {
        StandardMerchantTopBar(title = "Merchant Offers & Plans", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OfferFeatureCard(
                title = "Merchant Loan (Educational Preview)",
                subtitle = "Paperless business credit preview up to ₹10 Lakh with flexible daily settlement repayment.",
                cta = "Check Sample Eligibility",
                bg = AppColors.OfferLoanBg,
                onClick = { onNotify("Educational Preview: Sample Merchant Loan offer viewed.") }
            )
            OfferFeatureCard(
                title = "Merchant Gold Savings",
                subtitle = "Digital business gold allocation preview with promotional ₹5000 sample discount banner.",
                cta = "View Gold Offer",
                bg = AppColors.OfferGoldBg,
                onClick = { onNotify("Educational Preview: Buy Gold simulation opened.") }
            )
            OfferFeatureCard(
                title = "Soundbox Voice Alert",
                subtitle = "Instant audio confirmation simulator banner for retail merchant counters.",
                cta = "Explore Soundbox",
                bg = AppColors.OfferCreditBg,
                onClick = { onNotify("Educational Preview: Soundbox hardware demo banner.") }
            )
            EducationalDisclaimerCard(compact = true)
        }
    }
}

@Composable
private fun OfferFeatureCard(
    title: String,
    subtitle: String,
    cta: String,
    bg: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = bg
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontSize = 15.5.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, fontSize = 12.5.sp, color = AppColors.TextSecondary, lineHeight = 18.sp)
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onClick,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.NavyCta)
            ) {
                Text(cta, fontSize = 12.5.sp, color = Color.White)
            }
        }
    }
}

@Composable
fun CashbackScreen(
    ownerProfile: OwnerProfileEntity?,
    payments: List<PaymentWithDisputes>,
    onBack: () -> Unit
) {
    val totalCashback = ownerProfile?.cashbackAmount ?: 200.0
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.BgScreen)
    ) {
        StandardMerchantTopBar(title = "My Cashback", onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ScreenshotSectionCard(cornerRadius = 14) {
                Text("Total Cashback Earned (Demo)", fontSize = 12.5.sp, color = AppColors.TextSecondary)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = Formatters.formatIndianCurrencyAlwaysDecimals(totalCashback),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.GreenSettled
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Based on ${payments.size} simulated merchant transactions.",
                    fontSize = 12.sp,
                    color = AppColors.TextSecondary
                )
            }
            ScreenshotSectionCard(cornerRadius = 14) {
                Text("Milestone Rewards", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                DetailKeyValueRow("Accept 5 UPI Demo Payments", "₹ 100", valueColor = AppColors.GreenSettled)
                DetailKeyValueRow("Daily Settlement Streak", "₹ 100", valueColor = AppColors.GreenSettled)
            }
        }
    }
}

@Composable
fun ReferAndWinScreen(
    ownerProfile: OwnerProfileEntity?,
    onBack: () -> Unit,
    onNotify: (String) -> Unit
) {
    val code = "DEMO-${ownerProfile?.defaultCounterName?.take(5) ?: "POS01"}"
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.BgScreen)
    ) {
        StandardMerchantTopBar(title = "Refer & Win", onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ScreenshotSectionCard(cornerRadius = 14) {
                Text("Invite Fellow Store Owners (Demo)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Share your sample referral code for classroom demonstration. No real referral payout occurs.",
                    fontSize = 13.sp,
                    color = AppColors.TextSecondary
                )
                Spacer(Modifier.height(12.dp))
                DetailKeyValueRow(label = "Sample Referral Code", value = code, showCopy = true, onCopied = onNotify)
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { onNotify("Simulated referral invite shared ($code).") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.CyanPrimary)
                ) {
                    Text("Share Demo Invite", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun SupportScreen(
    disputes: List<DisputeWithPayment>,
    onBack: () -> Unit,
    onOpenDisputesList: () -> Unit,
    onNotify: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.BgScreen)
    ) {
        StandardMerchantTopBar(title = "Help & Support", onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ScreenshotSectionCard(cornerRadius = 14) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.SupportAgent, contentDescription = null, tint = AppColors.NavyCta)
                    Spacer(Modifier.width(8.dp))
                    Text("Dispute & Settlement Help", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${disputes.size} active/recorded dispute(s) in local Room SQLite database.",
                    fontSize = 13.sp,
                    color = AppColors.TextSecondary
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onOpenDisputesList,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.RoyalBlueButton)
                ) {
                    Text("Manage / View All Disputes", color = Color.White)
                }
            }

            ScreenshotSectionCard(cornerRadius = 14) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.HelpOutline, contentDescription = null, tint = AppColors.BlueAction)
                    Spacer(Modifier.width(8.dp))
                    Text("Frequently Asked Questions", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                Text("• How do I test disputes?", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text(
                    "Open the Menu drawer -> Admin Panel (Password Protected) to add/edit payments, disputes, and customers locally.",
                    fontSize = 12.sp,
                    color = AppColors.TextSecondary
                )
                Spacer(Modifier.height(8.dp))
                Text("• Is any real money transferred?", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text(
                    "No. This is an offline college educational demonstration project with local Room database storage only.",
                    fontSize = 12.sp,
                    color = AppColors.TextSecondary
                )
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { onNotify("Educational Helpdesk: Demo ticket logged locally.") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.Info, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Submit Demo Support Query")
                }
            }

            EducationalDisclaimerCard()
        }
    }
}
