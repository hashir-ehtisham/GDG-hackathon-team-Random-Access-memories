package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    mainViewModel: MainViewModel,
    onBackToEntry: () -> Unit,
    onBackToHome: () -> Unit
) {
    val themeMode by mainViewModel.themeMode.collectAsState()
    val language by mainViewModel.language.collectAsState()
    val isUrdu = language == "UR"

    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isUrdu) "سیٹنگز اور گائیڈ" else "Settings & Developer Setup") },
                navigationIcon = {
                    IconButton(onClick = onBackToHome) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Theme Mode Selector
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (isUrdu) "تھیم نائٹ مہم / رنگ" else "App Theme Mode (Natural Tones)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("SYSTEM", "LIGHT", "DARK").forEach { mode ->
                            FilterChip(
                                selected = themeMode == mode,
                                onClick = { mainViewModel.setThemeMode(mode) },
                                label = { Text(mode) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("theme_chip_$mode")
                            )
                        }
                    }

                    // Natural Tones palette preview
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(KombuGreen, MossGreen, TanVariant, BoneBackground, CafeNoir).forEach { col ->
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(col)
                            )
                        }
                    }
                }
            }

            // Language Selector
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (isUrdu) "زبان منتخب کریں (Language)" else "App Language / RTL Setting",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { mainViewModel.setLanguage("EN") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("lang_en_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (!isUrdu) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = if (!isUrdu) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        ) {
                            Text("English")
                        }

                        Button(
                            onClick = { mainViewModel.setLanguage("UR") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("lang_ur_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isUrdu) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = if (isUrdu) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        ) {
                            Text("اردو (Urdu RTL)")
                        }
                    }
                }
            }

            // WhatsApp Officer Recipient Number Setting
            val savedOfficerNum by mainViewModel.whatsappOfficerNumber.collectAsState()
            var officerInput by remember(savedOfficerNum) { mutableStateOf(savedOfficerNum) }
            var officerNumError by remember { mutableStateOf<String?>(null) }

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isUrdu) "ڈسٹرکٹ آفیسر واٹس ایپ نمبر" else "District Officer WhatsApp Recipient Number",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = officerInput,
                        onValueChange = { input ->
                            val digits = input.filter { it.isDigit() }
                            if (digits.length <= 11) {
                                officerInput = digits
                                officerNumError = null
                            }
                        },
                        label = { Text(if (isUrdu) "نمبر (03...)" else "Officer Phone Number (03XXXXXXXXX)") },
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                        isError = officerNumError != null,
                        supportingText = {
                            if (officerNumError != null) {
                                Text(officerNumError!!, color = MaterialTheme.colorScheme.error)
                            } else {
                                Text(if (isUrdu) "پہلے سے طے شدہ: 03355316899" else "Default: 03355316899 (11 digits)")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("officer_whatsapp_input"),
                        singleLine = true
                    )

                    Button(
                        onClick = {
                            val isNumValid = officerInput.length == 11 && officerInput.startsWith("03") && officerInput.all { it.isDigit() }
                            if (isNumValid) {
                                mainViewModel.setWhatsappOfficerNumber(officerInput)
                                officerNumError = null
                            } else {
                                officerNumError = "Phone number must be exactly 11 digits (e.g. 03355316899)"
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_officer_num_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isUrdu) "محفوظ کریں" else "Save WhatsApp Officer Number")
                    }
                }
            }

            // Developer Setup & API Keys Guide
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Code, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = "Developer & API Keys Setup Guide",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Text(
                        text = "• Groq API Key: Add GROQ_API_KEY to AI Studio Secrets panel or BuildConfig. Current status: ${if (com.example.BuildConfig.GROQ_API_KEY.isNotBlank()) "Configured ✓" else "Using AI Fallback Prompts"}\n" +
                                "• Database: Room SQLite Database auto-seeded with 4 artisan profiles, 3 UC areas, and cultural task prompts.\n" +
                                "• Multi-Pass Agent Pipeline: Pass 1 generates verbatim story critique & impact tag; Pass 2 evaluates PTV escalation suitability.",
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                }
            }

            // Logout & Reset Session Button
            Button(
                onClick = {
                    mainViewModel.clearSession()
                    onBackToEntry()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("logout_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Icon(Icons.Default.Logout, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isUrdu) "سیشن ختم کریں / پورٹل تبدیل کریں" else "Switch Portal / Change User Session",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
