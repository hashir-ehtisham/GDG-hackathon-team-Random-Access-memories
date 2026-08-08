package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserEntity
import com.example.ui.theme.CafeNoir
import com.example.ui.theme.KombuGreen
import com.example.ui.theme.MossGreen
import com.example.ui.theme.TanVariant
import com.example.ui.viewmodel.GovernmentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GovernmentDashboardScreen(
    governmentViewModel: GovernmentViewModel,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit = {},
    isUrdu: Boolean
) {
    val allCitizens by governmentViewModel.allCitizens.collectAsState()
    val pendingCitizens by governmentViewModel.pendingCitizens.collectAsState()
    val allAreas by governmentViewModel.allAreas.collectAsState()
    val allReports by governmentViewModel.allReports.collectAsState()
    val isAnalyzing by governmentViewModel.isAnalyzing.collectAsState()
    val currentReport by governmentViewModel.currentReport.collectAsState()
    val officerNumber by governmentViewModel.whatsappOfficerNumber.collectAsState()

    var activeTab by remember { mutableStateOf(0) } // 0 = Verification & Boundary, 1 = Weekly AI Reports, 2 = Monthly Ratings & Awards

    var areaNameInput by remember { mutableStateOf("UC-12 Model Town, Lahore") }
    var areaLatInput by remember { mutableStateOf("31.4822") }
    var areaLngInput by remember { mutableStateOf("74.3210") }
    var areaRadiusInput by remember { mutableStateOf("3.5") }

    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (isUrdu) "یونین کونسل حکومتی ڈیش بورڈ" else "UC Government Portal",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = if (isUrdu) "ثقافتی تحفظ اور AI رپورٹنگ" else "Union Council Area Boundaries & AI Escalation",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("gov_back_button")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("gov_settings_icon")) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Tab Selector Row
            PrimaryTabRow(
                selectedTabIndex = activeTab,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            ) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = { Text(if (isUrdu) "تصدیق و حدود" else "Boundary & Review", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("gov_tab_verification")
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    text = { Text(if (isUrdu) "ہفتہ وار AI رپورٹ" else "Weekly AI Report", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("gov_tab_reports")
                )
                Tab(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    text = { Text(if (isUrdu) "ریٹنگز و انعامات" else "Ratings & Awards", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("gov_tab_ratings")
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (activeTab == 0) {
                    // Section 1: UC Area Boundary Setup
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Map, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(
                                    text = if (isUrdu) "یونین کونسل کے حدود سیٹ کریں" else "Set Union Council Area Boundaries",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            OutlinedTextField(
                                value = areaNameInput,
                                onValueChange = { areaNameInput = it },
                                label = { Text("UC Area Name") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = areaLatInput,
                                    onValueChange = { areaLatInput = it },
                                    label = { Text("Center Lat") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = areaLngInput,
                                    onValueChange = { areaLngInput = it },
                                    label = { Text("Center Lng") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = areaRadiusInput,
                                    onValueChange = { areaRadiusInput = it },
                                    label = { Text("Radius (km)") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                            }

                            Button(
                                onClick = {
                                    val lat = areaLatInput.toDoubleOrNull() ?: 31.4822
                                    val lng = areaLngInput.toDoubleOrNull() ?: 74.3210
                                    val rad = areaRadiusInput.toDoubleOrNull() ?: 3.5
                                    governmentViewModel.saveAreaBoundary(areaNameInput, lat, lng, rad)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("save_area_boundary_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            ) {
                                Icon(Icons.Default.Save, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Save UC Area Boundary Coordinates")
                            }
                        }
                    }

                    // Section 2: Pending Citizen Verification Queue
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = if (isUrdu) "شہری پروفائل کی شناختی کارڈ تصدیق (${pendingCitizens.size})" else "Pending CNIC Verification Queue (${pendingCitizens.size})",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            if (pendingCitizens.isEmpty()) {
                                Text(
                                    text = if (isUrdu) "تصدیق کے لیے کوئی نیا شہری موجود نہیں ہے۔" else "No pending citizen registration files to review.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                )
                            } else {
                                pendingCitizens.forEach { citizen ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = citizen.name,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "CNIC: ${citizen.cnic} | Phone: ${citizen.phone}",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                            )
                                            Text(
                                                text = "Profession: ${citizen.profession} (${citizen.yearsExperience} yrs exp)",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Button(
                                                    onClick = { governmentViewModel.verifyCitizen(citizen.id, true) },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .testTag("approve_user_${citizen.id}"),
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = MaterialTheme.colorScheme.primary,
                                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                                    ),
                                                    shape = RoundedCornerShape(10.dp)
                                                ) {
                                                    Text("Approve ✓", fontSize = 12.sp)
                                                }
                                                OutlinedButton(
                                                    onClick = { governmentViewModel.verifyCitizen(citizen.id, false) },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .testTag("reject_user_${citizen.id}"),
                                                    shape = RoundedCornerShape(10.dp)
                                                ) {
                                                    Text("Reject ✕", fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else if (activeTab == 1) {
                    // Weekly AI Report Generation (Agent 1 & Agent 2 Groq Pipeline)
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = if (isUrdu) "ہفتہ وار AI تجزیاتی رپورٹس" else "Weekly Multi-Pass AI Report Generator",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = if (isUrdu) "ایجنٹ 1: زبانی تحریر کا تجزیہ اور ایجنٹ 2: پی ٹی وی / قومی آرکائیو کے لیے سفارشات" else "Runs Agent 1 (Verbatim Story Analysis & Cultural Impact Tags) and Agent 2 (National PTV/Archive Escalation Recommendations).",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )

                            Button(
                                onClick = {
                                    val areaId = allAreas.firstOrNull()?.id ?: "area_uc12"
                                    governmentViewModel.runWeeklyAiAnalysis(areaId)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("run_weekly_ai_analysis_button"),
                                enabled = !isAnalyzing,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            ) {
                                if (isAnalyzing) {
                                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(22.dp))
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text("Running Groq LLM Agent Analysis...")
                                } else {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(if (isUrdu) "نئی ہفتہ وار AI رپورٹ تیار کریں" else "Run Weekly AI Analysis Pipeline")
                                }
                            }
                        }
                    }

                    // Report Display
                    val activeReport = currentReport ?: allReports.firstOrNull()
                    if (activeReport != null) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            tonalElevation = 2.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = activeReport.weekIdentifier,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        fontFamily = FontFamily.Serif,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    IconButton(
                                        onClick = {
                                            governmentViewModel.openWhatsAppMessage(
                                                context = context,
                                                phoneNumber = officerNumber,
                                                messageText = activeReport.summaryText
                                            )
                                        },
                                        modifier = Modifier.testTag("whatsapp_share_button")
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = "Share via WhatsApp", tint = MaterialTheme.colorScheme.primary)
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = activeReport.summaryText,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }

                                Button(
                                    onClick = {
                                        governmentViewModel.openWhatsAppMessage(
                                            context = context,
                                            phoneNumber = officerNumber,
                                            messageText = activeReport.summaryText
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("whatsapp_dispatch_button"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Send, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Send report via whatsapp to district officers")
                                }
                            }
                        }
                    }
                } else {
                    // Monthly Ratings & Rewards Tab
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = if (isUrdu) "ماہانہ فنکار درجہ بندی اور قومی ایوارڈ لنکس" else "Monthly Artisan Ratings & PTV Award Nomination",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (isUrdu) "شہریوں کو 1 سے 5 اسٹار دیں اور واٹس ایپ پر ایوارڈ میسج بھیجیں۔" else "Assign monthly rating (1-5 stars) and send official prefilled WhatsApp prize certificates.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                            )

                            allCitizens.filter { it.verificationStatus == UserEntity.STATUS_VERIFIED }.forEach { citizen ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(citizen.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                                                Text("${citizen.profession} | ${citizen.xp} XP", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                            }
                                            Row {
                                                (1..5).forEach { star ->
                                                    IconButton(
                                                        onClick = { governmentViewModel.updateRating(citizen.id, star.toFloat()) },
                                                        modifier = Modifier.size(24.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Star,
                                                            contentDescription = null,
                                                            tint = if (star <= citizen.rating) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Button(
                                                onClick = {
                                                    val msg = "Congratulations ${citizen.name}! You have been awarded 'Most Contributions Award' in Union Council 12 with ${citizen.xp} XP. Your profile is nominated for national cultural broadcast on PTV."
                                                    governmentViewModel.openWhatsAppMessage(context, citizen.phone, msg)
                                                },
                                                modifier = Modifier.weight(1f),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = MaterialTheme.colorScheme.primary,
                                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                                ),
                                                shape = RoundedCornerShape(10.dp)
                                            ) {
                                                Text("Award Most Contributions", fontSize = 10.sp)
                                            }

                                            Button(
                                                onClick = {
                                                    val msg = "Official Notice: ${citizen.name}'s story has been selected as 'Best Rated Story' with ${citizen.rating} Star rating. Certificate issued by Union Council 12."
                                                    governmentViewModel.openWhatsAppMessage(context, citizen.phone, msg)
                                                },
                                                modifier = Modifier.weight(1f),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                                ),
                                                shape = RoundedCornerShape(10.dp)
                                            ) {
                                                Text("Award Best Rated", fontSize = 10.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
