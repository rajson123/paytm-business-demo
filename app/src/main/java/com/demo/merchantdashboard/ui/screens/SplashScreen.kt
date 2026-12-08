package com.demo.merchantdashboard.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.demo.merchantdashboard.R
import com.demo.merchantdashboard.ui.components.FiveDotLoader

/**
 * Paytm for Business launch splash screen with pure white background,
 * exact Paytm for Business logo above the horizontally & vertically centered five-dot loader.
 */
@Composable
fun SplashScreen(
    isDataReady: Boolean,
    onSplashFinished: () -> Unit
) {
    val contentAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        contentAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 240)
        )
    }

    LaunchedEffect(isDataReady) {
        if (isDataReady) {
            onSplashFinished()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .graphicsLayer { alpha = contentAlpha.value },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(id = R.drawable.paytm_business_logo),
                contentDescription = "Paytm for Business",
                modifier = Modifier.width(172.dp),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.height(26.dp))
            FiveDotLoader(
                dotSize = 12.dp,
                dotSpacing = 8.dp
            )
        }
    }
}
