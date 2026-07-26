package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.AuthViewModel

@Composable
fun AdminLoginDialog(
    authViewModel: AuthViewModel,
    onDismiss: () -> Unit,
    onSuccess: () -> Unit
) {
    var usernameInput by remember { mutableStateOf("nirob11@#") }
    var passwordInput by remember { mutableStateOf("nirobtopup11@") }
    var isPasswordVisible by remember { mutableStateOf(false) }

    val adminError by authViewModel.adminLoginError.collectAsState()

    AlertDialog(
        onDismissRequest = {
            authViewModel.clearAdminError()
            onDismiss()
        },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(ElectricPurple.copy(alpha = 0.2f), shape = RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.AdminPanelSettings, contentDescription = "Admin", tint = ElectricPurple)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("Main Admin Portal", fontWeight = FontWeight.Bold, color = TextPrimaryDark, fontSize = 18.sp)
                    Text("Restricted access for Nirob Topup Admin", color = TextSecondaryDark, fontSize = 11.sp)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!adminError.isNullOrBlank()) {
                    Surface(
                        color = RejectedRed.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, RejectedRed.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Error, contentDescription = "Error", tint = RejectedRed, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(adminError!!, color = RejectedRed, fontSize = 12.sp)
                        }
                    }
                }

                OutlinedTextField(
                    value = usernameInput,
                    onValueChange = { usernameInput = it },
                    label = { Text("Admin Username", color = TextSecondaryDark) },
                    placeholder = { Text("Default: nirob11@#", color = TextMutedDark) },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Username", tint = ElectricPurple) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_username_input"),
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

                OutlinedTextField(
                    value = passwordInput,
                    onValueChange = { passwordInput = it },
                    label = { Text("Admin Password", color = TextSecondaryDark) },
                    placeholder = { Text("Default: nirobtopup11@", color = TextMutedDark) },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password", tint = ElectricPurple) },
                    trailingIcon = {
                        IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                            Icon(
                                imageVector = if (isPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle Password Visibility",
                                tint = TextSecondaryDark
                            )
                        }
                    },
                    visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_password_input"),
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
        },
        confirmButton = {
            Button(
                onClick = {
                    val success = authViewModel.loginAdmin(usernameInput, passwordInput)
                    if (success) {
                        onSuccess()
                    }
                },
                modifier = Modifier.testTag("admin_login_submit_button"),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple, contentColor = Color.White)
            ) {
                Text("Login Admin", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    authViewModel.clearAdminError()
                    onDismiss()
                }
            ) {
                Text("Cancel", color = TextSecondaryDark)
            }
        },
        containerColor = GamingSurface,
        shape = RoundedCornerShape(20.dp)
    )
}
