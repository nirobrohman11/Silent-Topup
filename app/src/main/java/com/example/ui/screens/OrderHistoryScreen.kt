package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import coil.compose.AsyncImage
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.User
import com.example.ui.components.NeonCard
import com.example.ui.components.OrderStatusBadge
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderHistoryScreen(
    viewModel: MainViewModel,
    currentUser: User?,
    onBackClick: () -> Unit
) {
    val orders by viewModel.orders.collectAsState()
    var statusFilter by remember { mutableStateOf<OrderStatus?>(null) }
    var orderSearchQuery by remember { mutableStateOf("") }
    var selectedOrderForDetail by remember { mutableStateOf<Order?>(null) }

    // User should only view their own orders unless admin
    val userOrders = remember(orders, currentUser, statusFilter, orderSearchQuery) {
        orders.filter { order ->
            val matchesUser = currentUser?.isAdmin == true || order.userId == currentUser?.uid
            val matchesStatus = statusFilter == null || order.orderStatus == statusFilter
            val matchesQuery = orderSearchQuery.isBlank() ||
                    order.id.contains(orderSearchQuery, ignoreCase = true) ||
                    order.trxId.contains(orderSearchQuery, ignoreCase = true) ||
                    order.gameTitle.contains(orderSearchQuery, ignoreCase = true)
            matchesUser && matchesStatus && matchesQuery
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Top-Up Orders", fontWeight = FontWeight.Bold, color = TextPrimaryDark) },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("order_history_back_button")
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = NeonBlue)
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
                .padding(horizontal = 16.dp)
        ) {
            // --- SEARCH BAR ---
            OutlinedTextField(
                value = orderSearchQuery,
                onValueChange = { orderSearchQuery = it },
                placeholder = { Text("Search Order ID, TrxID, or Game...", color = TextMutedDark, fontSize = 13.sp) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("order_history_search_input")
                    .padding(vertical = 8.dp),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = NeonBlue) },
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonBlue,
                    unfocusedBorderColor = GamingSurfaceVariant,
                    focusedContainerColor = GamingSurface,
                    unfocusedContainerColor = GamingSurface,
                    focusedTextColor = TextPrimaryDark,
                    unfocusedTextColor = TextPrimaryDark
                ),
                singleLine = true
            )

            // --- FILTER CHIPS ---
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 6.dp)
            ) {
                item {
                    FilterChip(
                        selected = statusFilter == null,
                        onClick = { statusFilter = null },
                        label = { Text("All Orders (${userOrders.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonBlue,
                            selectedLabelColor = Color.Black
                        )
                    )
                }
                items(OrderStatus.entries.toTypedArray()) { status ->
                    FilterChip(
                        selected = statusFilter == status,
                        onClick = { statusFilter = status },
                        label = { Text(status.name) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricPurple,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // --- ORDERS LIST ---
            if (userOrders.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.ReceiptLong,
                            contentDescription = "No Orders",
                            tint = TextMutedDark,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No top-up orders found",
                            color = TextSecondaryDark,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(userOrders) { order ->
                        UserOrderCard(
                            order = order,
                            onClick = { selectedOrderForDetail = order }
                        )
                    }
                }
            }
        }
    }

    // --- ORDER DETAIL DIALOG ---
    val activeDetail = selectedOrderForDetail
    if (activeDetail != null) {
        AlertDialog(
            onDismissRequest = { selectedOrderForDetail = null },
            confirmButton = {
                TextButton(onClick = { selectedOrderForDetail = null }) {
                    Text("Close", color = NeonBlue, fontWeight = FontWeight.Bold)
                }
            },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Order Receipt", fontWeight = FontWeight.Bold, color = TextPrimaryDark)
                    OrderStatusBadge(status = activeDetail.orderStatus)
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DetailRow("Order ID:", activeDetail.id)
                    DetailRow("Game:", activeDetail.gameTitle)
                    DetailRow("Package:", activeDetail.packageTitle)
                    DetailRow("Amount Paid:", "৳ ${activeDetail.amountBdt.toInt()}")
                    DetailRow("Player ID:", activeDetail.playerId)
                    if (activeDetail.serverId.isNotBlank()) {
                        DetailRow("Server ID:", activeDetail.serverId)
                    }
                    DetailRow("Payment Method:", activeDetail.paymentMethodName)
                    DetailRow("Transaction ID:", activeDetail.trxId)
                    DetailRow("Date:", SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(activeDetail.createdAt)))

                    if (activeDetail.rejectionReason.isNotBlank()) {
                        Surface(
                            color = RejectedRed.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Text(
                                text = "Note: ${activeDetail.rejectionReason}",
                                color = RejectedRed,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }

                    if (activeDetail.screenshotUrl.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Payment Screenshot:", fontWeight = FontWeight.Bold, color = TextPrimaryDark, fontSize = 12.sp)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(GamingSurfaceHeader)
                        ) {
                            AsyncImage(
                                model = activeDetail.screenshotUrl,
                                contentDescription = "Receipt Screenshot",
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            },
            containerColor = GamingSurface,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
fun UserOrderCard(
    order: Order,
    onClick: () -> Unit
) {
    NeonCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("order_card_${order.id}")
            .clickable { onClick() },
        borderColor = when (order.orderStatus) {
            OrderStatus.COMPLETED -> SuccessGreen
            OrderStatus.PROCESSING -> ProcessingBlue
            OrderStatus.PENDING -> PendingYellow
            OrderStatus.CANCELLED -> RejectedRed
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = order.gameTitle,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryDark,
                    fontSize = 16.sp
                )
                Text(
                    text = order.packageTitle,
                    color = NeonBlue,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            OrderStatusBadge(status = order.orderStatus)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Player ID: ${order.playerId}", color = TextSecondaryDark, fontSize = 12.sp)
            Text("TrxID: ${order.trxId}", color = TextSecondaryDark, fontSize = 12.sp)
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(order.createdAt)),
                color = TextMutedDark,
                fontSize = 11.sp
            )

            Text(
                text = "৳ ${order.amountBdt.toInt()}",
                fontWeight = FontWeight.Black,
                color = AccentGold,
                fontSize = 16.sp
            )
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = TextSecondaryDark, fontSize = 12.sp)
        Text(value, fontWeight = FontWeight.Bold, color = TextPrimaryDark, fontSize = 12.sp)
    }
}
