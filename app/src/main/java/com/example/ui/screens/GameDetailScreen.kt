package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.Game
import com.example.data.model.TopupPackage
import com.example.ui.components.NeonCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameDetailScreen(
    viewModel: MainViewModel,
    game: Game,
    onBackClick: () -> Unit,
    onProceedToCheckout: () -> Unit
) {
    val packages by viewModel.selectedGamePackages.collectAsState()
    val selectedPackage by viewModel.selectedPackage.collectAsState()
    val playerId by viewModel.playerIdInput.collectAsState()
    val serverId by viewModel.serverIdInput.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(game.title, fontWeight = FontWeight.Bold, color = TextPrimaryDark) },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("game_detail_back_button")
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = NeonBlue)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GamingSurfaceHeader)
            )
        },
        bottomBar = {
            Surface(
                color = GamingSurface,
                shadowElevation = 12.dp,
                modifier = Modifier.navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (selectedPackage != null) "Total Amount:" else "Select Package",
                            color = TextSecondaryDark,
                            fontSize = 12.sp
                        )
                        Text(
                            text = if (selectedPackage != null) "৳ ${selectedPackage?.priceBdt?.toInt()}" else "৳ 0",
                            color = NeonBlue,
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp
                        )
                    }

                    Button(
                        onClick = {
                            if (selectedPackage != null) {
                                onProceedToCheckout()
                            }
                        },
                        enabled = selectedPackage != null && (!game.requiresPlayerId || playerId.isNotBlank()),
                        modifier = Modifier
                            .testTag("proceed_to_checkout_button")
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonBlue,
                            contentColor = Color.Black,
                            disabledContainerColor = GamingSurfaceVariant,
                            disabledContentColor = TextMutedDark
                        )
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Proceed to Pay", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.Default.ArrowForward, contentDescription = "Next")
                        }
                    }
                }
            }
        },
        containerColor = GamingBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // --- GAME HERO BANNER ---
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = GamingSurface)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (game.bannerUrl.isNotBlank()) {
                        AsyncImage(
                            model = game.bannerUrl,
                            contentDescription = game.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        listOf(ElectricPurple, GamingBackground)
                                    )
                                )
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = game.title,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Text(
                            text = game.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondaryDark,
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- USER GAME ACCOUNT DETAILS INPUT CARD ---
            NeonCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = NeonBlue
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AccountBox,
                        contentDescription = "Account Details",
                        tint = NeonBlue,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Step 1: Enter Game Account ID",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryDark
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (game.requiresPlayerId) {
                    OutlinedTextField(
                        value = playerId,
                        onValueChange = { viewModel.playerIdInput.value = it },
                        label = { Text("Player ID / UID", color = TextSecondaryDark) },
                        placeholder = { Text("Enter your ${game.title} Player ID (e.g. 2940182741)", color = TextMutedDark) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("player_id_input"),
                        leadingIcon = {
                            Icon(Icons.Default.Badge, contentDescription = "UID", tint = NeonBlue)
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonBlue,
                            unfocusedBorderColor = GamingSurfaceVariant,
                            focusedContainerColor = GamingSurfaceHeader,
                            unfocusedContainerColor = GamingSurfaceHeader,
                            focusedTextColor = TextPrimaryDark,
                            unfocusedTextColor = TextPrimaryDark
                        ),
                        singleLine = true
                    )
                }

                if (game.requiresServerId) {
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = serverId,
                        onValueChange = { viewModel.serverIdInput.value = it },
                        label = { Text(game.serverIdLabel, color = TextSecondaryDark) },
                        placeholder = { Text("Enter ${game.serverIdLabel} (e.g. 1234)", color = TextMutedDark) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("server_id_input"),
                        leadingIcon = {
                            Icon(Icons.Default.Dns, contentDescription = "Server ID", tint = ElectricPurple)
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricPurple,
                            unfocusedBorderColor = GamingSurfaceVariant,
                            focusedContainerColor = GamingSurfaceHeader,
                            unfocusedContainerColor = GamingSurfaceHeader,
                            focusedTextColor = TextPrimaryDark,
                            unfocusedTextColor = TextPrimaryDark
                        ),
                        singleLine = true
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- STEP 2: SELECT TOPUP PACKAGE ---
            SectionHeader(
                title = "Step 2: Select Top-Up Package",
                subtitle = "Choose your desired recharge amount"
            )

            if (packages.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = GamingSurface)
                ) {
                    Text(
                        text = "No active packages available for this game.",
                        color = TextSecondaryDark,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    packages.forEach { pkg ->
                        PackageSelectCard(
                            pkg = pkg,
                            isSelected = selectedPackage?.id == pkg.id,
                            onSelect = { viewModel.selectPackage(pkg) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(80.dp)) // Clearance for bottom bar
        }
    }
}

@Composable
fun PackageSelectCard(
    pkg: TopupPackage,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("package_item_${pkg.id}")
            .clip(RoundedCornerShape(14.dp))
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) NeonBlue else GamingSurfaceVariant,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable { onSelect() },
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) GamingSurfaceVariant else GamingSurface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                RadioButton(
                    selected = isSelected,
                    onClick = onSelect,
                    colors = RadioButtonDefaults.colors(
                        selectedColor = NeonBlue,
                        unselectedColor = TextMutedDark
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = pkg.title,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark,
                            fontSize = 15.sp
                        )
                        if (pkg.badgeTag.isNotBlank()) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = if (pkg.badgeTag == "HOT") AccentRose else ElectricPurple,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = pkg.badgeTag,
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    if (pkg.description.isNotBlank()) {
                        Text(
                            text = pkg.description,
                            color = TextSecondaryDark,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "৳ ${pkg.priceBdt.toInt()}",
                    fontWeight = FontWeight.Black,
                    color = NeonBlue,
                    fontSize = 16.sp
                )
                if (pkg.originalPriceBdt > pkg.priceBdt) {
                    Text(
                        text = "৳ ${pkg.originalPriceBdt.toInt()}",
                        color = TextMutedDark,
                        fontSize = 11.sp,
                        textDecoration = TextDecoration.LineThrough
                    )
                }
            }
        }
    }
}
