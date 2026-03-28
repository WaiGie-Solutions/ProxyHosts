package com.waigiesolutions.proxyhosts

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.waigiesolutions.proxyhosts.presentation.hostlist.HostListScreen
import com.waigiesolutions.proxyhosts.ui.theme.ProxyHostsTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProxyHostsTheme {
                HostListScreen()
            }
        }
    }
}
