package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.local.UserEntity
import com.example.ui.components.GlassCard
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TestResultScreen
import com.example.ui.screens.TestScreen
import com.example.ui.theme.TealGlow
import com.example.ui.viewmodels.AnalyticsViewModel
import com.example.ui.viewmodels.TestViewModel
import com.example.ui.viewmodels.UserViewModel

object NavRoutes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val MAIN = "main"
    const val TEST = "test"
    const val RESULT = "result"
}

object MainTabs {
    const val HOME = "home"
    const val ANALYTICS = "analytics"
    const val PROFILE = "profile"
}

@Composable
fun AppNavigation(
    userViewModel: UserViewModel,
    testViewModel: TestViewModel,
    analyticsViewModel: AnalyticsViewModel
) {
    val rootNavController = rememberNavController()
    val userState by userViewModel.userState.collectAsState()

    NavHost(
        navController = rootNavController,
        startDestination = NavRoutes.SPLASH
    ) {
        // Splash Screen
        composable(NavRoutes.SPLASH) {
            SplashScreen(
                isLoggedIn = (userState != null),
                onNavigateNext = { isLoggedIn ->
                    val destination = if (isLoggedIn) NavRoutes.MAIN else NavRoutes.LOGIN
                    rootNavController.navigate(destination) {
                        popUpTo(NavRoutes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        // Login Screen
        composable(NavRoutes.LOGIN) {
            LoginScreen(
                userViewModel = userViewModel,
                onLoginSuccess = {
                    rootNavController.navigate(NavRoutes.MAIN) {
                        popUpTo(NavRoutes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        // Main Tab Screen (Home, Analytics, Profile)
        composable(NavRoutes.MAIN) {
            val user = userState
            if (user == null) {
                rootNavController.navigate(NavRoutes.LOGIN) {
                    popUpTo(NavRoutes.MAIN) { inclusive = true }
                }
            } else {
                MainTabHolder(
                    user = user,
                    userViewModel = userViewModel,
                    testViewModel = testViewModel,
                    analyticsViewModel = analyticsViewModel,
                    onStartTest = {
                        rootNavController.navigate(NavRoutes.TEST)
                    }
                )
            }
        }

        // Active Test Screen
        composable(NavRoutes.TEST) {
            val user = userState
            if (user == null) {
                rootNavController.navigate(NavRoutes.LOGIN)
            } else {
                TestScreen(
                    user = user,
                    testViewModel = testViewModel,
                    onFinishTest = {
                        rootNavController.navigate(NavRoutes.RESULT) {
                            popUpTo(NavRoutes.TEST) { inclusive = true }
                        }
                    },
                    onCancelTest = {
                        rootNavController.popBackStack()
                    }
                )
            }
        }

        // Test Result Screen
        composable(NavRoutes.RESULT) {
            val user = userState
            if (user == null) {
                rootNavController.navigate(NavRoutes.LOGIN)
            } else {
                TestResultScreen(
                    user = user,
                    testViewModel = testViewModel,
                    onHomeClick = {
                        rootNavController.navigate(NavRoutes.MAIN) {
                            popUpTo(NavRoutes.RESULT) { inclusive = true }
                        }
                    },
                    onAnalyticsClick = {
                        rootNavController.navigate(NavRoutes.MAIN) {
                            popUpTo(NavRoutes.RESULT) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun MainTabHolder(
    user: UserEntity,
    userViewModel: UserViewModel,
    testViewModel: TestViewModel,
    analyticsViewModel: AnalyticsViewModel,
    onStartTest: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(MainTabs.HOME) }

    Scaffold(
        bottomBar = {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                NavigationBar(
                    containerColor = Color.Transparent,
                    contentColor = Color.White
                ) {
                    NavigationBarItem(
                        selected = (selectedTab == MainTabs.HOME),
                        onClick = { selectedTab = MainTabs.HOME },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Home") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = TealGlow,
                            selectedTextColor = TealGlow,
                            indicatorColor = TealGlow.copy(alpha = 0.2f),
                            unselectedIconColor = Color.White.copy(alpha = 0.7f),
                            unselectedTextColor = Color.White.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier.testTag("nav_tab_home")
                    )

                    NavigationBarItem(
                        selected = (selectedTab == MainTabs.ANALYTICS),
                        onClick = { selectedTab = MainTabs.ANALYTICS },
                        icon = { Icon(Icons.Default.Analytics, contentDescription = "Analytics") },
                        label = { Text("Analytics") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = TealGlow,
                            selectedTextColor = TealGlow,
                            indicatorColor = TealGlow.copy(alpha = 0.2f),
                            unselectedIconColor = Color.White.copy(alpha = 0.7f),
                            unselectedTextColor = Color.White.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier.testTag("nav_tab_analytics")
                    )

                    NavigationBarItem(
                        selected = (selectedTab == MainTabs.PROFILE),
                        onClick = { selectedTab = MainTabs.PROFILE },
                        icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                        label = { Text("Profile") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = TealGlow,
                            selectedTextColor = TealGlow,
                            indicatorColor = TealGlow.copy(alpha = 0.2f),
                            unselectedIconColor = Color.White.copy(alpha = 0.7f),
                            unselectedTextColor = Color.White.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier.testTag("nav_tab_profile")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                MainTabs.HOME -> HomeScreen(
                    user = user,
                    testViewModel = testViewModel,
                    onStartTest = onStartTest
                )
                MainTabs.ANALYTICS -> AnalyticsScreen(
                    user = user,
                    analyticsViewModel = analyticsViewModel
                )
                MainTabs.PROFILE -> ProfileScreen(
                    user = user,
                    userViewModel = userViewModel,
                    onLogout = {
                        // UserViewModel logout handles session clearing
                    }
                )
            }
        }
    }
}
