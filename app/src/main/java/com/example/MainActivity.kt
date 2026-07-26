package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.data.repository.NirobRepository
import com.example.ui.screens.*
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.GamingBackground
import com.example.ui.theme.GamingSurfaceHeader
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.SilentTopupTheme
import com.example.ui.theme.TextPrimaryDark
import com.example.ui.theme.TextSecondaryDark
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val repository by lazy { NirobRepository() }
    private val authViewModel by lazy { AuthViewModel(repository) }
    private val mainViewModel by lazy { MainViewModel(repository) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SilentTopupTheme(darkTheme = true) {
                MainAppContent(
                    authViewModel = authViewModel,
                    mainViewModel = mainViewModel
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContent(
    authViewModel: AuthViewModel,
    mainViewModel: MainViewModel
) {
    val navController = rememberNavController()
    val context = LocalContext.current

    val currentUser by authViewModel.currentUser.collectAsState()
    val toastMessage by mainViewModel.toastMessage.collectAsState()

    var showAdminLoginDialog by remember { mutableStateOf(false) }

    // Toast message observer
    LaunchedEffect(toastMessage) {
        if (!toastMessage.isNullOrBlank()) {
            Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show()
            mainViewModel.clearToast()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in listOf("home", "order_history", "profile")

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = GamingSurfaceHeader,
                    contentColor = NeonBlue,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    NavigationBarItem(
                        selected = currentRoute == "home",
                        onClick = {
                            navController.navigate("home") {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (currentRoute == "home") Icons.Default.SportsEsports else Icons.Outlined.SportsEsports,
                                contentDescription = "Games"
                            )
                        },
                        label = { Text("Games", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NeonBlue,
                            selectedTextColor = NeonBlue,
                            indicatorColor = ElectricPurple.copy(alpha = 0.2f),
                            unselectedIconColor = TextSecondaryDark,
                            unselectedTextColor = TextSecondaryDark
                        ),
                        modifier = Modifier.testTag("nav_item_games")
                    )

                    NavigationBarItem(
                        selected = currentRoute == "order_history",
                        onClick = {
                            navController.navigate("order_history") {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (currentRoute == "order_history") Icons.Default.ReceiptLong else Icons.Outlined.ReceiptLong,
                                contentDescription = "Orders"
                            )
                        },
                        label = { Text("My Orders", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NeonBlue,
                            selectedTextColor = NeonBlue,
                            indicatorColor = ElectricPurple.copy(alpha = 0.2f),
                            unselectedIconColor = TextSecondaryDark,
                            unselectedTextColor = TextSecondaryDark
                        ),
                        modifier = Modifier.testTag("nav_item_orders")
                    )

                    NavigationBarItem(
                        selected = currentRoute == "profile",
                        onClick = {
                            navController.navigate("profile") {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (currentRoute == "profile") Icons.Default.AccountCircle else Icons.Outlined.AccountCircle,
                                contentDescription = "Profile"
                            )
                        },
                        label = { Text("Profile", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NeonBlue,
                            selectedTextColor = NeonBlue,
                            indicatorColor = ElectricPurple.copy(alpha = 0.2f),
                            unselectedIconColor = TextSecondaryDark,
                            unselectedTextColor = TextSecondaryDark
                        ),
                        modifier = Modifier.testTag("nav_item_profile")
                    )
                }
            }
        },
        containerColor = GamingBackground
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(
                navController = navController,
                startDestination = "home"
            ) {
                composable("home") {
                    UserHomeScreen(
                        viewModel = mainViewModel,
                        currentUser = currentUser,
                        onGameSelect = { game ->
                            mainViewModel.selectGame(game)
                            navController.navigate("game_detail")
                        },
                        onOpenAdminLogin = {
                            if (currentUser?.isAdmin == true) {
                                navController.navigate("admin_dashboard")
                            } else {
                                showAdminLoginDialog = true
                            }
                        },
                        onOpenProfile = { navController.navigate("profile") }
                    )
                }

                composable("game_detail") {
                    val game = mainViewModel.selectedGame.collectAsState().value
                    if (game != null) {
                        GameDetailScreen(
                            viewModel = mainViewModel,
                            game = game,
                            onBackClick = { navController.popBackStack() },
                            onProceedToCheckout = { navController.navigate("checkout") }
                        )
                    } else {
                        LaunchedEffect(Unit) { navController.popBackStack() }
                    }
                }

                composable("checkout") {
                    CheckoutScreen(
                        viewModel = mainViewModel,
                        currentUser = currentUser,
                        onBackClick = { navController.popBackStack() },
                        onOrderSuccess = {
                            navController.navigate("order_history") {
                                popUpTo("home")
                            }
                        }
                    )
                }

                composable("order_history") {
                    OrderHistoryScreen(
                        viewModel = mainViewModel,
                        currentUser = currentUser,
                        onBackClick = { navController.popBackStack() }
                    )
                }

                composable("profile") {
                    ProfileScreen(
                        authViewModel = authViewModel,
                        mainViewModel = mainViewModel,
                        currentUser = currentUser,
                        onOpenOrderHistory = { navController.navigate("order_history") },
                        onOpenAdminPanel = { navController.navigate("admin_dashboard") },
                        onOpenAdminLogin = { showAdminLoginDialog = true },
                        onBackClick = { navController.popBackStack() }
                    )
                }

                composable("admin_dashboard") {
                    if (currentUser?.isAdmin == true) {
                        AdminDashboardScreen(
                            authViewModel = authViewModel,
                            mainViewModel = mainViewModel,
                            onExitAdmin = {
                                navController.navigate("home") {
                                    popUpTo("home") { inclusive = true }
                                }
                            }
                        )
                    } else {
                        LaunchedEffect(Unit) {
                            showAdminLoginDialog = true
                            navController.navigate("home")
                        }
                    }
                }
            }
        }
    }

    // Admin Login Dialog Modal
    if (showAdminLoginDialog) {
        AdminLoginDialog(
            authViewModel = authViewModel,
            onDismiss = { showAdminLoginDialog = false },
            onSuccess = {
                showAdminLoginDialog = false
                navController.navigate("admin_dashboard")
            }
        )
    }
}
