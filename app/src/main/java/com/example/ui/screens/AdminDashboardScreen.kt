package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.components.NeonCard
import com.example.ui.components.OrderStatusBadge
import com.example.ui.theme.*
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    authViewModel: AuthViewModel,
    mainViewModel: MainViewModel,
    onExitAdmin: () -> Unit
) {
    val orders by mainViewModel.orders.collectAsState()
    val games by mainViewModel.games.collectAsState()
    val packages by mainViewModel.packages.collectAsState()
    val paymentMethods by mainViewModel.paymentMethods.collectAsState()
    val users by mainViewModel.users.collectAsState()
    val banners by mainViewModel.banners.collectAsState()
    val notices by mainViewModel.notices.collectAsState()
    val appSettings by mainViewModel.appSettings.collectAsState()

    var activeTab by remember { mutableIntStateOf(0) } // 0: Overview, 1: Orders, 2: Games/Packs, 3: Payments, 4: Users, 5: Content, 6: Settings

    // Calculate Dashboard Stats
    val totalUsersCount = users.size
    val totalOrdersCount = orders.size
    val pendingCount = orders.count { it.orderStatus == OrderStatus.PENDING }
    val processingCount = orders.count { it.orderStatus == OrderStatus.PROCESSING }
    val completedCount = orders.count { it.orderStatus == OrderStatus.COMPLETED }
    val cancelledCount = orders.count { it.orderStatus == OrderStatus.CANCELLED }
    val availableOrdersCount = orders.count { it.isAvailable }
    val soldOrdersCount = orders.count { it.isSold }
    val totalRevenueBdt = orders.filter { it.orderStatus == OrderStatus.COMPLETED }.sumOf { it.amountBdt }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Shield, contentDescription = "Admin", tint = ElectricPurple)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Main Admin Panel", fontWeight = FontWeight.Bold, color = TextPrimaryDark, fontSize = 18.sp)
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            authViewModel.exitAdminPanel()
                            onExitAdmin()
                        },
                        modifier = Modifier.testTag("exit_admin_button")
                    ) {
                        Text("Exit Admin", color = NeonBlue, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GamingSurfaceHeader)
            )
        },
        containerColor = GamingBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // --- TAB SELECTOR SCROLLABLE BAR ---
            ScrollableTabRow(
                selectedTabIndex = activeTab,
                containerColor = GamingSurface,
                contentColor = NeonBlue,
                edgePadding = 12.dp
            ) {
                val tabs = listOf("Dashboard", "Orders (${pendingCount})", "Games & Packs", "Payments", "Users", "Content", "Settings")
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = activeTab == index,
                        onClick = { activeTab = index },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (activeTab == index) FontWeight.Bold else FontWeight.Normal,
                                color = if (activeTab == index) NeonBlue else TextSecondaryDark
                            )
                        }
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                when (activeTab) {
                    0 -> AdminStatsOverviewTab(
                        totalUsers = totalUsersCount,
                        totalOrders = totalOrdersCount,
                        pending = pendingCount,
                        processing = processingCount,
                        completed = completedCount,
                        cancelled = cancelledCount,
                        available = availableOrdersCount,
                        sold = soldOrdersCount,
                        revenueBdt = totalRevenueBdt,
                        onNavigateToOrders = { activeTab = 1 }
                    )
                    1 -> AdminOrdersTab(mainViewModel, orders)
                    2 -> AdminGamesPackagesTab(mainViewModel, games, packages)
                    3 -> AdminPaymentsTab(mainViewModel, paymentMethods)
                    4 -> AdminUsersTab(mainViewModel, users)
                    5 -> AdminContentTab(mainViewModel, banners, notices)
                    6 -> AdminSettingsTab(mainViewModel, appSettings)
                }
            }
        }
    }
}

@Composable
fun AdminStatsOverviewTab(
    totalUsers: Int,
    totalOrders: Int,
    pending: Int,
    processing: Int,
    completed: Int,
    cancelled: Int,
    available: Int,
    sold: Int,
    revenueBdt: Double,
    onNavigateToOrders: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text("Real-Time Analytics", style = MaterialTheme.typography.titleMedium, color = TextPrimaryDark, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))

        // Total Revenue Card
        NeonCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = AccentGold
        ) {
            Text("Total Earnings / Payments Collected", color = TextSecondaryDark, fontSize = 12.sp)
            Text("৳ ${revenueBdt.toInt()}", fontWeight = FontWeight.Black, color = AccentGold, fontSize = 28.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Stats Grid
        val statsList = listOf(
            Pair("Total Users", totalUsers.toString()),
            Pair("Total Orders", totalOrders.toString()),
            Pair("Pending Orders", pending.toString()),
            Pair("Processing Orders", processing.toString()),
            Pair("Completed Orders", completed.toString()),
            Pair("Cancelled Orders", cancelled.toString()),
            Pair("Available Orders", available.toString()),
            Pair("Sold Orders", sold.toString())
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
        ) {
            items(statsList) { stat ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = GamingSurface),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(stat.first, color = TextSecondaryDark, fontSize = 11.sp)
                        Text(stat.second, fontWeight = FontWeight.Bold, color = TextPrimaryDark, fontSize = 18.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onNavigateToOrders,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NeonBlue, contentColor = Color.Black)
        ) {
            Text("Manage Pending Orders ($pending)", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AdminOrdersTab(
    mainViewModel: MainViewModel,
    orders: List<Order>
) {
    var selectedOrderForEdit by remember { mutableStateOf<Order?>(null) }
    var rejectionReasonInput by remember { mutableStateOf("") }

    if (orders.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No orders placed yet.", color = TextSecondaryDark)
        }
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(orders) { order ->
                NeonCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_order_item_${order.id}"),
                    borderColor = when (order.orderStatus) {
                        OrderStatus.PENDING -> PendingYellow
                        OrderStatus.PROCESSING -> ProcessingBlue
                        OrderStatus.COMPLETED -> SuccessGreen
                        OrderStatus.CANCELLED -> RejectedRed
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("${order.gameTitle} - ${order.packageTitle}", fontWeight = FontWeight.Bold, color = TextPrimaryDark)
                            Text("User: ${order.userName} (${order.userEmail})", color = TextSecondaryDark, fontSize = 11.sp)
                        }
                        OrderStatusBadge(status = order.orderStatus)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Player ID: ${order.playerId}", color = TextSecondaryDark, fontSize = 12.sp)
                        Text("TrxID: ${order.trxId}", fontWeight = FontWeight.Bold, color = AccentGold, fontSize = 12.sp)
                    }

                    if (order.serverId.isNotBlank()) {
                        Text("Server ID: ${order.serverId}", color = TextSecondaryDark, fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("৳ ${order.amountBdt.toInt()} via ${order.paymentMethodName}", color = NeonBlue, fontWeight = FontWeight.Bold)

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            IconButton(
                                onClick = {
                                    mainViewModel.updateOrderStatus(order.id, OrderStatus.COMPLETED, PaymentStatus.VERIFIED)
                                },
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(SuccessGreen.copy(alpha = 0.2f))
                            ) {
                                Icon(Icons.Default.Check, contentDescription = "Complete", tint = SuccessGreen, modifier = Modifier.size(18.dp))
                            }

                            IconButton(
                                onClick = { selectedOrderForEdit = order },
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(RejectedRed.copy(alpha = 0.2f))
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Reject", tint = RejectedRed, modifier = Modifier.size(18.dp))
                            }

                            IconButton(
                                onClick = { mainViewModel.deleteOrder(order.id) },
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(GamingSurfaceVariant)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = TextMutedDark, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    // Rejection Dialog
    val activeEdit = selectedOrderForEdit
    if (activeEdit != null) {
        AlertDialog(
            onDismissRequest = { selectedOrderForEdit = null },
            title = { Text("Reject / Update Order #${activeEdit.id}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Enter rejection reason or payment error note:")
                    OutlinedTextField(
                        value = rejectionReasonInput,
                        onValueChange = { rejectionReasonInput = it },
                        placeholder = { Text("e.g. Invalid TrxID or Screenshot Mismatch") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        mainViewModel.updateOrderStatus(
                            orderId = activeEdit.id,
                            orderStatus = OrderStatus.CANCELLED,
                            paymentStatus = PaymentStatus.REJECTED,
                            rejectionReason = rejectionReasonInput
                        )
                        selectedOrderForEdit = null
                        rejectionReasonInput = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RejectedRed)
                ) {
                    Text("Reject Order")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedOrderForEdit = null }) {
                    Text("Cancel")
                }
            },
            containerColor = GamingSurface
        )
    }
}

@Composable
fun AdminGamesPackagesTab(
    mainViewModel: MainViewModel,
    games: List<Game>,
    packages: List<TopupPackage>
) {
    var showAddGameDialog by remember { mutableStateOf(false) }
    var newGameTitle by remember { mutableStateOf("") }
    var newGameDesc by remember { mutableStateOf("") }
    var newGameBanner by remember { mutableStateOf("") }
    var reqServerId by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Games List (${games.size})", fontWeight = FontWeight.Bold, color = TextPrimaryDark)
            Button(
                onClick = { showAddGameDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = NeonBlue, contentColor = Color.Black),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Game")
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(games) { game ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = GamingSurface),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(game.title, fontWeight = FontWeight.Bold, color = TextPrimaryDark)
                            Text("${packages.count { it.gameId == game.id }} Packages Available", color = TextSecondaryDark, fontSize = 11.sp)
                        }

                        IconButton(onClick = { mainViewModel.deleteGame(game.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = RejectedRed)
                        }
                    }
                }
            }
        }
    }

    if (showAddGameDialog) {
        AlertDialog(
            onDismissRequest = { showAddGameDialog = false },
            title = { Text("Add New Supported Game") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newGameTitle,
                        onValueChange = { newGameTitle = it },
                        label = { Text("Game Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newGameDesc,
                        onValueChange = { newGameDesc = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newGameBanner,
                        onValueChange = { newGameBanner = it },
                        label = { Text("Banner Image URL (Optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = reqServerId, onCheckedChange = { reqServerId = it })
                        Text("Requires Server ID / Zone ID")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newGameTitle.isNotBlank()) {
                            val newGame = Game(
                                id = newGameTitle.lowercase().replace(" ", "_"),
                                title = newGameTitle,
                                description = newGameDesc,
                                bannerUrl = newGameBanner,
                                requiresServerId = reqServerId
                            )
                            mainViewModel.saveGame(newGame)
                            showAddGameDialog = false
                            newGameTitle = ""
                            newGameDesc = ""
                        }
                    }
                ) {
                    Text("Save Game")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddGameDialog = false }) {
                    Text("Cancel")
                }
            },
            containerColor = GamingSurface
        )
    }
}

@Composable
fun AdminPaymentsTab(
    mainViewModel: MainViewModel,
    methods: List<PaymentMethod>
) {
    var selectedMethodForEdit by remember { mutableStateOf<PaymentMethod?>(null) }
    var editAccName by remember { mutableStateOf("") }
    var editAccNum by remember { mutableStateOf("") }
    var editInstructions by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        Text("Payment Accounts Management", fontWeight = FontWeight.Bold, color = TextPrimaryDark)
        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(methods) { method ->
                NeonCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = ElectricPurple
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(method.name, fontWeight = FontWeight.Bold, color = NeonBlue)
                            Text("A/C: ${method.accountNumber}", color = TextPrimaryDark, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("Name: ${method.accountName}", color = TextSecondaryDark, fontSize = 12.sp)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Switch(
                                checked = method.enabled,
                                onCheckedChange = { mainViewModel.togglePaymentMethodEnabled(method.id, it) }
                            )
                            IconButton(onClick = {
                                selectedMethodForEdit = method
                                editAccName = method.accountName
                                editAccNum = method.accountNumber
                                editInstructions = method.instructions
                            }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = NeonBlue)
                            }
                        }
                    }
                }
            }
        }
    }

    val activeEdit = selectedMethodForEdit
    if (activeEdit != null) {
        AlertDialog(
            onDismissRequest = { selectedMethodForEdit = null },
            title = { Text("Edit ${activeEdit.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editAccName,
                        onValueChange = { editAccName = it },
                        label = { Text("Account Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editAccNum,
                        onValueChange = { editAccNum = it },
                        label = { Text("Account Number") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editInstructions,
                        onValueChange = { editInstructions = it },
                        label = { Text("Payment Instructions") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val updated = activeEdit.copy(
                            accountName = editAccName,
                            accountNumber = editAccNum,
                            instructions = editInstructions
                        )
                        mainViewModel.savePaymentMethod(updated)
                        selectedMethodForEdit = null
                    }
                ) {
                    Text("Save Changes")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedMethodForEdit = null }) {
                    Text("Cancel")
                }
            },
            containerColor = GamingSurface
        )
    }
}

@Composable
fun AdminUsersTab(
    mainViewModel: MainViewModel,
    users: List<User>
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text("Registered Application Users (${users.size})", fontWeight = FontWeight.Bold, color = TextPrimaryDark)
        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(users) { user ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = GamingSurface),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(user.displayName, fontWeight = FontWeight.Bold, color = TextPrimaryDark)
                            Text(user.email, color = TextSecondaryDark, fontSize = 12.sp)
                            Text("Spent: ৳ ${user.totalSpentBdt.toInt()}", color = AccentGold, fontSize = 12.sp)
                        }

                        Button(
                            onClick = { mainViewModel.toggleUserDisabled(user.uid, !user.isDisabled) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (user.isDisabled) SuccessGreen else RejectedRed
                            )
                        ) {
                            Text(if (user.isDisabled) "Enable" else "Disable", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminContentTab(
    mainViewModel: MainViewModel,
    banners: List<Banner>,
    notices: List<Notice>
) {
    var announcementTitle by remember { mutableStateOf("") }
    var announcementMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Broadcast Announcement Card
        NeonCard(modifier = Modifier.fillMaxWidth(), borderColor = NeonBlue) {
            Text("Send Announcement Push Broadcast", fontWeight = FontWeight.Bold, color = TextPrimaryDark)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = announcementTitle,
                onValueChange = { announcementTitle = it },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = announcementMessage,
                onValueChange = { announcementMessage = it },
                label = { Text("Message Body") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    if (announcementTitle.isNotBlank() && announcementMessage.isNotBlank()) {
                        mainViewModel.sendAnnouncement(announcementTitle, announcementMessage)
                        announcementTitle = ""
                        announcementMessage = ""
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = NeonBlue, contentColor = Color.Black)
            ) {
                Text("Broadcast to All Users", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun AdminSettingsTab(
    mainViewModel: MainViewModel,
    appSettings: AppSettings
) {
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var whatsappInput by remember { mutableStateOf(appSettings.supportWhatsapp) }
    var telegramInput by remember { mutableStateOf(appSettings.supportTelegram) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Change Admin Password Card
        NeonCard(modifier = Modifier.fillMaxWidth(), borderColor = ElectricPurple) {
            Text("Change Main Admin Password", fontWeight = FontWeight.Bold, color = TextPrimaryDark)
            Text("Current Username: ${appSettings.adminUsername}", color = TextSecondaryDark, fontSize = 12.sp)

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = newPassword,
                onValueChange = { newPassword = it },
                label = { Text("New Admin Password") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = { Text("Confirm New Password") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    if (newPassword.isNotBlank() && newPassword == confirmPassword) {
                        mainViewModel.changeAdminPassword(newPassword)
                        newPassword = ""
                        confirmPassword = ""
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple)
            ) {
                Text("Update Admin Password")
            }
        }

        // Support Links
        NeonCard(modifier = Modifier.fillMaxWidth(), borderColor = SuccessGreen) {
            Text("Customer Support Links", fontWeight = FontWeight.Bold, color = TextPrimaryDark)

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = whatsappInput,
                onValueChange = { whatsappInput = it },
                label = { Text("WhatsApp Number") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = telegramInput,
                onValueChange = { telegramInput = it },
                label = { Text("Telegram Username") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    val updated = appSettings.copy(supportWhatsapp = whatsappInput, supportTelegram = telegramInput)
                    mainViewModel.updateAppSettings(updated)
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = Color.Black)
            ) {
                Text("Save Support Contact Info")
            }
        }
    }
}
