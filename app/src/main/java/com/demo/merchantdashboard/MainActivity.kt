package com.demo.merchantdashboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.demo.merchantdashboard.ui.navigation.MerchantNavGraph
import com.demo.merchantdashboard.ui.theme.MerchantDemoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MerchantDemoTheme {
                MerchantNavGraph()
            }
        }
    }
}
