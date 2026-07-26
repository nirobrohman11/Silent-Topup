package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.User
import com.example.ui.components.NeonCard
import com.example.ui.theme.*
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    authViewModel: AuthViewModel,
    mainViewModel: MainViewModel,
    currentUser: User?,
    onOpenOrderHistory: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onOpenAdminLogin: () -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val appSettings by mainViewModel.appSettings.collectAsState()
    val orders by mainViewModel.orders.collectAsState()

    val myOrders = remember(orders, currentUser) {
        orders.filter { it.userId == currentUser?.uid }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("User Profile", fontWeight = FontWeight.Bold, color = TextPrimaryDark) },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("profile_back_button")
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
                .padding(16.dp)
        ) {
            // --- USER PROFILE HEADER ---
            NeonCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = ElectricPurple
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(NeonBlue, ElectricPurple)
                                )
                            )
                            .padding(3.dp)
                    ) {
                        if (!currentUser?.photoUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = currentUser?.photoUrl,
                                contentDescription = "Avatar",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Avatar",
                                tint = Color.White,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = currentUser?.displayName ?: "Gamer User",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryDark,
                                fontSize = 18.sp
                            )
                            if (currentUser?.isAdmin == true) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    color = ElectricPurple,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "ADMIN",
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = currentUser?.email ?: "user@gmail.com",
                            color = TextSecondaryDark,
                            fontSize = 13.sp
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Surface(
                            color = NeonBlue.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "Google Account Verified",
                                color = NeonBlue,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- SPENT & ACTIVITY RECAP ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = GamingSurface),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Total Spent", color = TextSecondaryDark, fontSize = 11.sp)
                        Text(
                            text = "৳ ${currentUser?.totalSpentBdt?.toInt() ?: 0}",
                            fontWeight = FontWeight.Black,
                            color = AccentGold,
                            fontSize = 20.sp
                        )
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = GamingSurface),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Total Orders", color = TextSecondaryDark, fontSize = 11.sp)
                        Text(
                            text = "${myOrders.size}",
                            fontWeight = FontWeight.Black,
                            color = NeonBlue,
                            fontSize = 20.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- MENU ACTIONS ---
            Text(
                text = "Account Actions",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimaryDark,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            // Main Admin Panel Button
            ProfileMenuItem(
                icon = Icons.Default.AdminPanelSettings,
                title = if (currentUser?.isAdmin == true) "Open Admin Dashboard" else "Admin Portal Login",
                subtitle = "Manage games, packages, orders & payment methods",
                tint = ElectricPurple,
                onClick = {
                    if (currentUser?.isAdmin == true) {
                        onOpenAdminPanel()
                    } else {
                        onOpenAdminLogin()
                    }
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Order History Button
            ProfileMenuItem(
                icon = Icons.Default.History,
                title = "Order History",
                subtitle = "Check your top-up status & receipts",
                tint = NeonBlue,
                onClick = onOpenOrderHistory
            )

            Spacer(modifier = Modifier.height(10.dp))

            // WhatsApp Support
            ProfileMenuItem(
                icon = Icons.Default.Chat,
                title = "WhatsApp Support 24/7",
                subtitle = appSettings.supportWhatsapp,
                tint = SuccessGreen,
                onClick = {
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/${appSettings.supportWhatsapp.replace("+", "")}"))
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        // Fallback
                    }
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Telegram Support
            ProfileMenuItem(
                icon = Icons.Default.Send,
                title = "Telegram Channel",
                subtitle = appSettings.supportTelegram,
                tint = ProcessingBlue,
                onClick = {
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/${appSettings.supportTelegram.replace("@", "")}"))
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        // Fallback
                    }
                }
            )

            Spacer(modifier = Modifier.weight(1f))

            // Google Account Switch / Sign Out Button
            Button(
                onClick = { authViewModel.logout() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GamingSurfaceVariant,
                    contentColor = RejectedRed
                )
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Logout, contentDescription = "Logout", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sign Out Google Account", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = GamingSurface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = tint)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, color = TextPrimaryDark, fontSize = 14.sp)
                Text(subtitle, color = TextSecondaryDark, fontSize = 11.sp)
            }

            Icon(Icons.Default.ChevronRight, contentDescription = "Go", tint = TextMutedDark)
        }
    }
}
