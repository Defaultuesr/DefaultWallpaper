package com.defaultwallpaper.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.defaultwallpaper.app.ui.DetailScreen
import com.defaultwallpaper.app.ui.HomeScreen
import com.defaultwallpaper.app.ui.SettingsScreen
import com.defaultwallpaper.app.ui.WidgetsScreen
import com.defaultwallpaper.app.ui.theme.DefaultWallpaperTheme
import com.defaultwallpaper.app.widget.WidgetUpdater
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { AppContent() }
    }
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

@Composable
private fun AppContent() {
    val vm: MainViewModel = viewModel()
    val nav = rememberNavController()
    val context = LocalContext.current
    val seed by vm.seed.collectAsState()
    val dark by vm.dark.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        vm.toast.collect { msg -> scope.launch { snackbar.showSnackbar(msg) } }
    }

    // 首页当前壁纸变化时同步桌面小组件数据
    val all by vm.all.collectAsState()
    LaunchedEffect(all.firstOrNull()?.id) {
        all.firstOrNull()?.let { WidgetUpdater.sync(context, it) }
    }

    val tabs = listOf(
        Tab("home", "壁纸", Icons.Filled.Home),
        Tab("widgets", "小组件", Icons.Filled.Widgets),
        Tab("settings", "设置", Icons.Filled.Settings),
    )

    DefaultWallpaperTheme(seedIndex = seed, darkTheme = dark) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            val navBackStackEntry by nav.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route
            val showBar = currentRoute in tabs.map { it.route }

            Scaffold(
                snackbarHost = { SnackbarHost(snackbar) },
                bottomBar = {
                    if (showBar) {
                        NavigationBar {
                            tabs.forEach { tab ->
                                val selected = navBackStackEntry?.destination?.hierarchy?.any { it.route == tab.route } == true
                                NavigationBarItem(
                                    icon = { Icon(tab.icon, null) },
                                    label = { Text(tab.label) },
                                    selected = selected,
                                    onClick = {
                                        nav.navigate(tab.route) {
                                            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                )
                            }
                        }
                    }
                },
            ) { pad ->
                NavHost(
                    navController = nav,
                    startDestination = "home",
                    modifier = Modifier.padding(pad),
                ) {
                    composable("home") {
                        HomeScreen(vm, onWallpaperClick = { w ->
                            nav.currentBackStackEntry?.savedStateHandle?.set("wallpaper", w.id)
                            nav.navigate("detail")
                        })
                    }
                    composable("detail") {
                        val id = nav.previousBackStackEntry?.savedStateHandle?.get<String>("wallpaper")
                        val w = all.find { it.id == id }
                        if (w != null) DetailScreen(w = w, vm = vm, onBack = { nav.popBackStack() })
                    }
                    composable("widgets") { WidgetsScreen(vm) }
                    composable("settings") { SettingsScreen(vm) }
                }
            }
        }
    }
}
