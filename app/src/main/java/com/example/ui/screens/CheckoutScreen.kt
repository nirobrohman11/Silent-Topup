package com.example.ui.screens

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentType
import com.example.data.model.User
import com.example.ui.components.NeonCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    viewModel: MainViewModel,
    currentUser: User?,
    onBackClick: () -> Unit,
    onOrderSuccess: () -> Unit
) {
    val selectedGame by viewModel.selectedGame.collectAsState()
    val selectedPackage by viewModel.selectedPackage.collectAsState()
    val playerId by viewModel.playerIdInput.collectAsState()
    val serverId by viewModel.serverIdInput.collectAsState()
    val paymentMethods by viewModel.paymentMethods.collectAsState()
    val selectedPaymentMethod by viewModel.selectedPaymentMethod.collectAsState()
    val trxId by viewModel.trxIdInput.collectAsState()
    val screenshotUri by viewModel.screenshotUri.collectAsState()

    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    // Automatically pick the first enabled payment method if none selected
    LaunchedEffect(paymentMethods) {
        if (selectedPaymentMethod == null && paymentMethods.isNotEmpty()) {
            viewModel.setPaymentMethod(paymentMethods.firstOrNull { it.enabled })
        }
    }

    // Image Picker Launcher
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.screenshotUri.value = uri
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Checkout & Payment", fontWeight = FontWeight.Bold, color = TextPrimaryDark) },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("checkout_back_button")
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // --- ORDER RECAP CARD ---
            NeonCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = NeonBlue
            ) {
                Text(
                    text = "Order Summary",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryDark
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Game:", color = TextSecondaryDark, fontSize = 13.sp)
                    Text(selectedGame?.title ?: "", fontWeight = FontWeight.Bold, color = TextPrimaryDark)
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Package:", color = TextSecondaryDark, fontSize = 13.sp)
                    Text(selectedPackage?.title ?: "", fontWeight = FontWeight.Bold, color = NeonBlue)
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Player ID / UID:", color = TextSecondaryDark, fontSize = 13.sp)
                    Text(playerId, fontWeight = FontWeight.SemiBold, color = TextPrimaryDark)
                }

                if (!serverId.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${selectedGame?.serverIdLabel}:", color = TextSecondaryDark, fontSize = 13.sp)
                        Text(serverId, fontWeight = FontWeight.SemiBold, color = TextPrimaryDark)
                    }
                }

                Divider(
                    modifier = Modifier.padding(vertical = 10.dp),
                    color = GamingSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Total Payable:", fontWeight = FontWeight.Bold, color = TextPrimaryDark, fontSize = 15.sp)
                    Text(
                        text = "৳ ${selectedPackage?.priceBdt?.toInt() ?: 0}",
                        fontWeight = FontWeight.Black,
                        color = AccentGold,
                        fontSize = 22.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- SELECT PAYMENT METHOD ---
            SectionHeader(
                title = "Select Payment Method",
                subtitle = "Choose your preferred mobile banking or bank account"
            )

            val enabledMethods = paymentMethods.filter { it.enabled }
            if (enabledMethods.isEmpty()) {
                Text("No payment methods available right now.", color = TextSecondaryDark)
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(enabledMethods) { method ->
                        val isSelected = selectedPaymentMethod?.id == method.id
                        Card(
                            modifier = Modifier
                                .width(150.dp)
                                .testTag("payment_method_${method.id}")
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) NeonBlue else GamingSurfaceVariant,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { viewModel.setPaymentMethod(method) },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) GamingSurfaceVariant else GamingSurface
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = when (method.type) {
                                        PaymentType.BKASH -> Icons.Default.AccountBalanceWallet
                                        PaymentType.NAGAD -> Icons.Default.Payments
                                        PaymentType.ROCKET -> Icons.Default.PhonelinkRing
                                        PaymentType.BANK -> Icons.Default.AccountBalance
                                    },
                                    contentDescription = method.name,
                                    tint = if (isSelected) NeonBlue else TextSecondaryDark,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = method.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = TextPrimaryDark
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- PAYMENT ACCOUNT DETAILS & INSTRUCTIONS ---
            val activePayment = selectedPaymentMethod
            if (activePayment != null) {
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
                            Text(
                                text = activePayment.name,
                                fontWeight = FontWeight.Bold,
                                color = NeonBlue,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "A/C Name: ${activePayment.accountName}",
                                color = TextSecondaryDark,
                                fontSize = 12.sp
                            )
                        }

                        // Copy Account Number Button
                        Button(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(activePayment.accountNumber))
                                Toast.makeText(context, "Account number copied!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Copy Number", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Account Number Box
                    Surface(
                        color = GamingSurfaceHeader,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = activePayment.accountNumber,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                color = AccentGold,
                                fontSize = 18.sp
                            )
                            Icon(Icons.Default.PhoneIphone, contentDescription = "Phone", tint = AccentGold)
                        }
                    }

                    if (activePayment.instructions.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Payment Instructions:",
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark,
                            fontSize = 12.sp
                        )
                        Text(
                            text = activePayment.instructions,
                            color = TextSecondaryDark,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- INPUT TRANSACTION ID & SCREENSHOT ---
            NeonCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = AccentGold
            ) {
                Text(
                    text = "Submit Payment Proof",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryDark
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = trxId,
                    onValueChange = { viewModel.trxIdInput.value = it },
                    label = { Text("Transaction ID (TrxID) *", color = TextSecondaryDark) },
                    placeholder = { Text("e.g. BK892301X9 or NG712398Y3", color = TextMutedDark) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("trx_id_input"),
                    leadingIcon = {
                        Icon(Icons.Default.ReceiptLong, contentDescription = "TrxID", tint = AccentGold)
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentGold,
                        unfocusedBorderColor = GamingSurfaceVariant,
                        focusedContainerColor = GamingSurfaceHeader,
                        unfocusedContainerColor = GamingSurfaceHeader,
                        focusedTextColor = TextPrimaryDark,
                        unfocusedTextColor = TextPrimaryDark
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Upload Screenshot
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Payment Screenshot (Optional)",
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimaryDark,
                            fontSize = 13.sp
                        )
                        Text(
                            text = if (screenshotUri != null) "Receipt Selected" else "Attach image for fast approval",
                            color = if (screenshotUri != null) SuccessGreen else TextSecondaryDark,
                            fontSize = 11.sp
                        )
                    }

                    OutlinedButton(
                        onClick = { photoPickerLauncher.launch("image/*") },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("upload_screenshot_button"),
                        border = androidx.compose.foundation.BorderStroke(1.dp, NeonBlue)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = "Upload", tint = NeonBlue, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (screenshotUri != null) "Change" else "Upload", color = NeonBlue, fontSize = 12.sp)
                        }
                    }
                }

                if (screenshotUri != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(GamingSurfaceHeader)
                    ) {
                        AsyncImage(
                            model = screenshotUri,
                            contentDescription = "Payment Receipt",
                            modifier = Modifier.fillMaxSize()
                        )
                        IconButton(
                            onClick = { viewModel.screenshotUri.value = null },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .background(Color.Black.copy(alpha = 0.6f), shape = CircleShape)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Remove", tint = Color.White)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- CONFIRM ORDER BUTTON ---
            Button(
                onClick = {
                    val success = viewModel.submitOrder(currentUser)
                    if (success) {
                        onOrderSuccess()
                    } else {
                        Toast.makeText(context, viewModel.toastMessage.value ?: "Please complete payment details", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("confirm_submit_order_button")
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SuccessGreen,
                    contentColor = Color.Black
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "Submit", modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Submit Top-Up Order",
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
