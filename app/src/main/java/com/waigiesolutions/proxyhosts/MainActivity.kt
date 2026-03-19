package com.waigiesolutions.proxyhosts

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.waigiesolutions.proxyhosts.presentation.hostlist.HostListScreen
import com.waigiesolutions.proxyhosts.presentation.settings.SettingsScreen
import com.waigiesolutions.proxyhosts.ui.theme.ProxyHostsTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProxyHostsTheme {
                ProxyHostsApp()
            }
        }
    }
}

@Composable
fun ProxyHostsApp(
    hostListScreen: @Composable () -> Unit = { HostListScreen() },
    settingsScreen: @Composable () -> Unit = { SettingsScreen() }
) {
    val navController = rememberNavController()
    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                NavigationBarItem(
                    selected = currentDestination?.hierarchy?.any { it.route == "host_list" } == true,
                    onClick = {
                        navController.navigate("host_list") {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    label = { Text("Hosts") },
                    icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = "HostsTab") }
                )
                NavigationBarItem(
                    selected = currentDestination?.hierarchy?.any { it.route == "settings" } == true,
                    onClick = {
                        navController.navigate("settings") {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    label = { Text("Settings") },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "SettingsTab") }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "host_list",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("host_list") {
                hostListScreen()
            }
            composable("settings") {
                settingsScreen()
            }
        }
    }
}
