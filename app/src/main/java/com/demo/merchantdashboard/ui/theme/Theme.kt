package com.demo.merchantdashboard.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object AppColors {
    val BgScreen = Color(0xFFF3F5F9)
    val CardWhite = Color(0xFFFFFFFF)
    val CardBorder = Color(0xFFE1E5ED)
    val DividerLight = Color(0xFFECEFF4)
    val TextPrimary = Color(0xFF141821)
    val TextSecondary = Color(0xFF535B67)
    val TextMuted = Color(0xFF7B8391)
    val BlueAction = Color(0xFF0088CC)
    val BlueLink = Color(0xFF00A7DF)
    val NavyCta = Color(0xFF002970)
    val RoyalBlueButton = Color(0xFF00BAF2)
    val CyanPrimary = Color(0xFF00BAF2)
    val DisputeCardPink = Color(0xFFFCE7E9)
    val DisputeBannerSoft = Color(0xFFFDF0F1)
    val DisputeBtnBg = Color(0xFFF1F4F8)
    val DisputeRed = Color(0xFFE53935)
    val AmberDispute = Color(0xFFDF8B14)
    val GreenSettled = Color(0xFF159C51)
    val DateStripBg = Color(0xFFDFE3ED)
    val TabSelectedBg = Color(0xFFFFFFFF)
    val TabSelectedBorder = Color(0xFF164BA8)
    val LoanBlueStart = Color(0xFF1B5EE3)
    val LoanBlueEnd = Color(0xFF0D47B8)
    val GoldRushBg = Color(0xFFFAF9F5)
    val DemoBadgeBg = Color(0xFF1E293B)
    val DemoBadgeText = Color(0xFFFDE68A)
    val AvatarBlue = Color(0xFF1967D2)
    val OfferLoanBg = Color(0xFFD6EEF8)
    val OfferGoldBg = Color(0xFFF7D547)
    val OfferCreditBg = Color(0xFFD7E8FA)
}

private val LightColorScheme = lightColorScheme(
    primary = AppColors.RoyalBlueButton,
    onPrimary = Color.White,
    secondary = AppColors.CyanPrimary,
    onSecondary = Color.White,
    background = AppColors.BgScreen,
    onBackground = AppColors.TextPrimary,
    surface = AppColors.CardWhite,
    onSurface = AppColors.TextPrimary,
    outline = AppColors.CardBorder
)

@Composable
fun MerchantDemoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography(),
        content = content
    )
}
