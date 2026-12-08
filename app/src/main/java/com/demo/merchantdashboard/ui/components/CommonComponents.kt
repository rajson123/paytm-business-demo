package com.demo.merchantdashboard.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.demo.merchantdashboard.ui.theme.AppColors

@Composable
fun DemoBadgePill(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Surface(
        modifier = if (onClick != null) modifier.clickable { onClick() } else modifier,
        shape = RoundedCornerShape(4.dp),
        color = Color(0xFFE2E8F0),
        border = BorderStroke(0.8.dp, Color(0xFFCBD5E1))
    ) {
        Text(
            text = "DEMO",
            color = Color(0xFF334155),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
        )
    }
}

@Composable
fun DiscreetSampleDataFooter(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Sample Data • Local Preview",
            fontSize = 10.sp,
            color = Color(0xFF94A3B8),
            modifier = if (onClick != null) Modifier.clickable { onClick() } else Modifier
        )
    }
}

@Composable
fun DisputeRaisedStatusBadge(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(4.dp),
        color = Color(0xFFF8EEEE),
        border = BorderStroke(0.7.dp, Color(0xFFE3CCCC))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(11.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFD33A3A)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PriorityHigh,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(7.dp)
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Dispute Raised",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF9E3333),
                maxLines = 1
            )
        }
    }
}

@Composable
fun ScreenshotSectionCard(
    modifier: Modifier = Modifier,
    cornerRadius: Int = 12,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(cornerRadius.dp),
        color = AppColors.CardWhite,
        border = BorderStroke(1.dp, AppColors.CardBorder),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
            content = content
        )
    }
}

@Composable
fun DetailKeyValueRow(
    label: String,
    value: String,
    showCopy: Boolean = false,
    copyValue: String? = null,
    onCopied: (String) -> Unit = {},
    leadingAccessory: (@Composable () -> Unit)? = null,
    trailingAccessory: (@Composable () -> Unit)? = null,
    valueFontWeight: FontWeight = FontWeight.Normal,
    labelFontWeight: FontWeight = FontWeight.Normal,
    labelColor: Color = AppColors.TextSecondary,
    valueColor: Color = AppColors.TextPrimary
) {
    val clipboard = LocalClipboardManager.current
    val resolvedCopyText = copyValue?.takeIf { it.isNotBlank() } ?: value
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f, fill = false)
        ) {
            Text(
                text = label,
                fontSize = 13.5.sp,
                fontWeight = labelFontWeight,
                color = labelColor
            )
            if (leadingAccessory != null) {
                Spacer(modifier = Modifier.width(5.dp))
                leadingAccessory()
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = value,
                fontSize = 14.sp,
                fontWeight = valueFontWeight,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (trailingAccessory != null) {
                Spacer(modifier = Modifier.width(5.dp))
                trailingAccessory()
            }
            if (showCopy && value.isNotBlank()) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Copy",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = AppColors.BlueLink,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable {
                            clipboard.setText(AnnotatedString(resolvedCopyText))
                            onCopied(resolvedCopyText)
                        }
                        .padding(horizontal = 2.dp, vertical = 1.dp)
                )
            }
        }
    }
}

@Composable
fun UpiArrowBadge(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = "UPI",
            tint = Color(0xFFEA7A1E),
            modifier = Modifier.size(13.dp)
        )
        Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = null,
            tint = Color(0xFF1A8E3D),
            modifier = Modifier.size(12.dp)
        )
    }
}

@Composable
fun UpiCircleBadge(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color(0xFFF8F9FB))
            .border(1.dp, AppColors.CardBorder, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        UpiArrowBadge()
    }
}

@Composable
fun SoftHorizontalDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 7.dp),
        thickness = 1.dp,
        color = AppColors.DividerLight
    )
}
