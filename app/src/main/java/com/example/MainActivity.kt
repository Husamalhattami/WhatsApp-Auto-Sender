package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.ui.MainViewModel
import com.example.ui.screens.AccessibilityGuideSheet
import com.example.ui.screens.BroadcastScreen
import com.example.ui.screens.ContactsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.WhatsAppGreen

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    AppContent(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun AppContent(viewModel: MainViewModel) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentNavIndex by viewModel.currentNavIndex.collectAsState()
    val selectedCount by viewModel.selectedCount.collectAsState()
    val broadcastState by viewModel.broadcastState.collectAsState()
    val showGuide by viewModel.showAccessibilityGuide.collectAsState()

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        bottomBar = {
            NavigationBar(
                modifier = Modifier.testTag("main_bottom_nav"),
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = NavigationBarDefaultsElevation
            ) {
                // Tab 0: Home / Compose
                NavigationBarItem(
                    selected = currentNavIndex == 0,
                    onClick = { viewModel.setNavIndex(0) },
                    icon = {
                        Icon(
                            if (currentNavIndex == 0) Icons.Filled.Send else Icons.Outlined.Send,
                            contentDescription = "الرئيسية"
                        )
                    },
                    label = { Text("الرئيسية") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = WhatsAppGreen,
                        selectedTextColor = WhatsAppGreen,
                        indicatorColor = WhatsAppGreen.copy(alpha = 0.15f)
                    ),
                    modifier = Modifier.testTag("nav_home")
                )

                // Tab 1: Contacts
                NavigationBarItem(
                    selected = currentNavIndex == 1,
                    onClick = { viewModel.setNavIndex(1) },
                    icon = {
                        if (selectedCount > 0) {
                            BadgedBox(
                                badge = {
                                    Badge(
                                        containerColor = WhatsAppGreen
                                    ) {
                                        Text("$selectedCount")
                                    }
                                }
                            ) {
                                Icon(
                                    if (currentNavIndex == 1) Icons.Filled.Group else Icons.Outlined.Group,
                                    contentDescription = "المشتركون"
                                )
                            }
                        } else {
                            Icon(
                                if (currentNavIndex == 1) Icons.Filled.Group else Icons.Outlined.Group,
                                contentDescription = "المشتركون"
                            )
                        }
                    },
                    label = { Text("المشتركون") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = WhatsAppGreen,
                        selectedTextColor = WhatsAppGreen,
                        indicatorColor = WhatsAppGreen.copy(alpha = 0.15f)
                    ),
                    modifier = Modifier.testTag("nav_contacts")
                )

                // Tab 2: Broadcast Monitor
                NavigationBarItem(
                    selected = currentNavIndex == 2,
                    onClick = { viewModel.setNavIndex(2) },
                    icon = {
                        if (broadcastState.isRunning) {
                            BadgedBox(
                                badge = {
                                    Badge(
                                        containerColor = MaterialTheme.colorScheme.primary
                                    ) {
                                        Text("${broadcastState.currentIndex}/${broadcastState.totalCount}")
                                    }
                                }
                            ) {
                                Icon(
                                    if (currentNavIndex == 2) Icons.Filled.RocketLaunch else Icons.Outlined.RocketLaunch,
                                    contentDescription = "الإرسال"
                                )
                            }
                        } else {
                            Icon(
                                if (currentNavIndex == 2) Icons.Filled.RocketLaunch else Icons.Outlined.RocketLaunch,
                                contentDescription = "الإرسال"
                            )
                        }
                    },
                    label = { Text("الإرسال") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = WhatsAppGreen,
                        selectedTextColor = WhatsAppGreen,
                        indicatorColor = WhatsAppGreen.copy(alpha = 0.15f)
                    ),
                    modifier = Modifier.testTag("nav_broadcast")
                )

                // Tab 3: Settings
                NavigationBarItem(
                    selected = currentNavIndex == 3,
                    onClick = { viewModel.setNavIndex(3) },
                    icon = {
                        Icon(
                            if (currentNavIndex == 3) Icons.Filled.Settings else Icons.Outlined.Settings,
                            contentDescription = "الإعدادات"
                        )
                    },
                    label = { Text("الإعدادات") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = WhatsAppGreen,
                        selectedTextColor = WhatsAppGreen,
                        indicatorColor = WhatsAppGreen.copy(alpha = 0.15f)
                    ),
                    modifier = Modifier.testTag("nav_settings")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = currentNavIndex,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "ScreenTransition"
            ) { targetIndex ->
                when (targetIndex) {
                    0 -> HomeScreen(
                        viewModel = viewModel,
                        onNavigateToContacts = { viewModel.setNavIndex(1) },
                        onNavigateToMonitor = { viewModel.setNavIndex(2) },
                        onOpenGuide = { viewModel.setShowAccessibilityGuide(true) }
                    )
                    1 -> ContactsScreen(
                        viewModel = viewModel,
                        onConfirmSelection = { viewModel.setNavIndex(0) }
                    )
                    2 -> BroadcastScreen(
                        viewModel = viewModel,
                        onBackToHome = { viewModel.setNavIndex(0) }
                    )
                    3 -> SettingsScreen(
                        viewModel = viewModel,
                        onOpenGuide = { viewModel.setShowAccessibilityGuide(true) }
                    )
                }
            }

            if (showGuide) {
                AccessibilityGuideSheet(
                    onDismiss = { viewModel.setShowAccessibilityGuide(false) }
                )
            }
        }
    }
}

private val NavigationBarDefaultsElevation = 3.dp

