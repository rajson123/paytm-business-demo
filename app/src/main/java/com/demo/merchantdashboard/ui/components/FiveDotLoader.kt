package com.demo.merchantdashboard.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.demo.merchantdashboard.R
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min

/**
 * Native Jetpack Compose five-dot loading indicator.
 * - Exactly 5 circular dots: first 2 dark navy blue, last 3 cyan and blue.
 * - Smooth left-to-right sequential scaling, opacity, and brightness transitions.
 * - Single periodic phase [0f, 1f) ensures seamless continuous looping without jumps or flicker.
 */
@Composable
fun FiveDotLoader(
    modifier: Modifier = Modifier,
    dotSize: Dp = 12.dp,
    dotSpacing: Dp = 8.dp
) {
    val dotColors = remember {
        listOf(
            Color(0xFF002970), // Dot 1: Dark Navy Blue
            Color(0xFF002970), // Dot 2: Dark Navy Blue
            Color(0xFF00BAF2), // Dot 3: Cyan
            Color(0xFF00A8EB), // Dot 4: Cyan-Blue
            Color(0xFF008EE0)  // Dot 5: Blue
        )
    }
    val highlightColors = remember {
        listOf(
            Color(0xFF0B46A8),
            Color(0xFF0B46A8),
            Color(0xFF33D1FF),
            Color(0xFF28C3FF),
            Color(0xFF19ACFA)
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "five_dot_loader_transition")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "five_dot_phase"
    )

    val maxScale = 1.38f
    val minScale = 0.62f
    val slotSize = dotSize * maxScale
    val pulseHalfWidth = 0.22f

    Row(
        modifier = modifier.semantics { contentDescription = "Loading" },
        horizontalArrangement = Arrangement.spacedBy(dotSpacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        dotColors.forEachIndexed { index, dotColor ->
            val center = 0.14f + index * 0.145f
            val rawDist = abs(phase - center)
            val circularDist = min(rawDist, 1f - rawDist)
            val wave = if (circularDist < pulseHalfWidth) {
                (1f + cos(PI.toFloat() * circularDist / pulseHalfWidth)) * 0.5f
            } else {
                0f
            }
            val scale = minScale + (maxScale - minScale) * wave
            val dotAlpha = 0.58f + 0.42f * wave
            val activeColor = lerp(dotColor, highlightColors[index], wave * 0.85f)

            Box(
                modifier = Modifier.size(slotSize),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(dotSize)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            alpha = dotAlpha
                        }
                        .clip(CircleShape)
                        .background(activeColor)
                )
            }
        }
    }
}

/**
 * Full-screen centered white loading container with the Paytm for Business logo above the five-dot loader.
 */
@Composable
fun FiveDotLoaderScreen(
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color.White,
    showBranding: Boolean = true
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (showBranding) {
                Image(
                    painter = painterResource(id = R.drawable.paytm_business_logo),
                    contentDescription = "Paytm for Business",
                    modifier = Modifier.width(156.dp),
                    contentScale = ContentScale.Fit
                )
                Spacer(modifier = Modifier.height(22.dp))
            }
            FiveDotLoader()
        }
    }
}

/**
 * Animated overlay displaying the Paytm for Business logo and five-dot loader on a clean white background
 * during screen transitions and data loading operations.
 */
@Composable
fun FiveDotLoaderOverlay(
    visible: Boolean,
    modifier: Modifier = Modifier,
    showBranding: Boolean = true
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(durationMillis = 160)),
        exit = fadeOut(animationSpec = tween(durationMillis = 220)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (showBranding) {
                    Image(
                        painter = painterResource(id = R.drawable.paytm_business_logo),
                        contentDescription = "Paytm for Business",
                        modifier = Modifier.width(156.dp),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(modifier = Modifier.height(22.dp))
                }
                FiveDotLoader()
            }
        }
    }
}
