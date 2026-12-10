package com.youssef.ledgerpos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.youssef.ledgerpos.ui.LedgerPosApp
import com.youssef.ledgerpos.ui.theme.LedgerPosTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LedgerPosTheme {
                LedgerPosApp()
            }
        }
    }
}
