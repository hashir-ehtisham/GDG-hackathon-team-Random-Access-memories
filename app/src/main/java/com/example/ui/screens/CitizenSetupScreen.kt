package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AreaEntity
import com.example.ui.viewmodel.CitizenViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CitizenSetupScreen(
    citizenViewModel: CitizenViewModel,
    onRegistrationSuccess: () -> Unit,
    onBack: () -> Unit = {},
    isUrdu: Boolean
) {
    val allAreas by citizenViewModel.allAreas.collectAsState()
    val boundaryMismatchNotice by citizenViewModel.boundaryMismatchNotice.collectAsState()

    var name by remember { mutableStateOf("") }
    var cnic by remember { mutableStateOf("") }
    var cnicPhotoUri by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var phoneError by remember { mutableStateOf<String?>(null) }

    var latText by remember { mutableStateOf("31.4822") } // Default Lahori GPS coordinate
    var lngText by remember { mutableStateOf("74.3210") }

    var selectedArea by remember { mutableStateOf<AreaEntity?>(null) }
    var areaExpanded by remember { mutableStateOf(false) }

    var profession by remember { mutableStateOf("Truck Art Master") }
    var professionExpanded by remember { mutableStateOf(false) }

    var yearsExpText by remember { mutableStateOf("5") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { cnicPhotoUri = it.toString() }
    }

    val professionOptions = listOf(
        "Truck Art Master",
        "Mughal Miniature Painter",
        "Chinioti Wood Carver",
        "Phulkari Embroidery Artisan",
        "Kashikari Blue Potter",
        "Traditional Calligrapher",
        "Handloom Weaver",
        "Copper & Brass Smith"
    )

    LaunchedEffect(allAreas) {
        if (selectedArea == null && allAreas.isNotEmpty()) {
            selectedArea = allAreas.first()
        }
    }

    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isUrdu) "شہری رجسٹریشن کا فارم" else "Citizen Profile Setup",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("citizen_setup_back_button")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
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
            // Header Info
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (isUrdu) "تمام معلومات تصدیق کے لیے یونین کونسل کو بھیجی جائیں گی۔" else "One-time registration. Profiles undergo Union Council CNIC review before active daily tasks.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            // 1. Full Name
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(if (isUrdu) "پورا نام" else "1. Full Name") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("name_input"),
                singleLine = true
            )

            // 2. CNIC + Photo Upload
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = cnic,
                        onValueChange = { input ->
                            // Format cnic xxxxx-xxxxxxx-x
                            val digits = input.filter { it.isDigit() }
                            if (digits.length <= 13) {
                                val formatted = StringBuilder()
                                for (i in digits.indices) {
                                    if (i == 5 || i == 12) formatted.append("-")
                                    formatted.append(digits[i])
                                }
                                cnic = formatted.toString()
                            }
                        },
                        label = { Text(if (isUrdu) "شناختی کارڈ نمبر (CNIC)" else "2. CNIC Number (xxxxx-xxxxxxx-x)") },
                        leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cnic_input"),
                        singleLine = true
                    )

                    // PII Storage Comment Notice
                    Text(
                        text = "🔒 Sensitive PII Notice: CNIC data and photo are stored in restricted, access-controlled storage and never exposed in public buckets.",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )

                    Button(
                        onClick = { photoPickerLauncher.launch("image/*") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cnic_photo_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (cnicPhotoUri.isBlank()) {
                                if (isUrdu) "شناختی کارڈ کی تصویر اپلوڈ کریں" else "Upload CNIC Photo (Camera/Gallery)"
                            } else {
                                if (isUrdu) "تصویر منتخب ہو گئی ✓" else "CNIC Photo Attached ✓"
                            }
                        )
                    }
                }
            }

            // 3. Phone Number
            OutlinedTextField(
                value = phone,
                onValueChange = { input ->
                    val digits = input.filter { it.isDigit() }
                    if (digits.length <= 11) {
                        phone = digits
                        if (phoneError != null) phoneError = null
                    }
                },
                label = { Text(if (isUrdu) "فون نمبر" else "3. Phone Number (03XXXXXXXXX)") },
                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = phoneError != null,
                supportingText = {
                    if (phoneError != null) {
                        Text(phoneError!!, color = MaterialTheme.colorScheme.error)
                    } else {
                        Text(if (isUrdu) "11 ہندسوں کا فون نمبر درج کریں" else "Exactly 11 digits required (e.g. 03355316899)")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("phone_input"),
                singleLine = true
            )

            // 4. GPS & Location Area Selector
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isUrdu) "4. لوکیشن اور یونین کونسل کا رقبہ" else "4. Location & Union Council Area",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = latText,
                            onValueChange = {
                                latText = it
                                selectedArea?.let { a ->
                                    citizenViewModel.checkLocationBoundary(
                                        it.toDoubleOrNull(),
                                        lngText.toDoubleOrNull(),
                                        a
                                    )
                                }
                            },
                            label = { Text("GPS Lat") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = lngText,
                            onValueChange = {
                                lngText = it
                                selectedArea?.let { a ->
                                    citizenViewModel.checkLocationBoundary(
                                        latText.toDoubleOrNull(),
                                        it.toDoubleOrNull(),
                                        a
                                    )
                                }
                            },
                            label = { Text("GPS Lng") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    // Dropdown for Union Council
                    ExposedDropdownMenuBox(
                        expanded = areaExpanded,
                        onExpandedChange = { areaExpanded = !areaExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedArea?.name ?: "Select Union Council",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Union Council Area") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = areaExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = areaExpanded,
                            onDismissRequest = { areaExpanded = false }
                        ) {
                            allAreas.forEach { area ->
                                DropdownMenuItem(
                                    text = { Text(area.name) },
                                    onClick = {
                                        selectedArea = area
                                        areaExpanded = false
                                        citizenViewModel.checkLocationBoundary(
                                            latText.toDoubleOrNull(),
                                            lngText.toDoubleOrNull(),
                                            area
                                        )
                                    }
                                )
                            }
                        }
                    }

                    // Boundary mismatch notice
                    boundaryMismatchNotice?.let { notice ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = notice,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                }
            }

            // 5. Profession Picker
            ExposedDropdownMenuBox(
                expanded = professionExpanded,
                onExpandedChange = { professionExpanded = !professionExpanded }
            ) {
                OutlinedTextField(
                    value = profession,
                    onValueChange = { profession = it },
                    label = { Text(if (isUrdu) "پیشہ / فن" else "5. Profession / Craft Skill") },
                    leadingIcon = { Icon(Icons.Default.Work, contentDescription = null) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = professionExpanded) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                        .testTag("profession_input")
                )
                ExposedDropdownMenu(
                    expanded = professionExpanded,
                    onDismissRequest = { professionExpanded = false }
                ) {
                    professionOptions.forEach { opt ->
                        DropdownMenuItem(
                            text = { Text(opt) },
                            onClick = {
                                profession = opt
                                professionExpanded = false
                            }
                        )
                    }
                }
            }

            // 6. Years of Experience
            OutlinedTextField(
                value = yearsExpText,
                onValueChange = { yearsExpText = it.filter { c -> c.isDigit() } },
                label = { Text(if (isUrdu) "تجربے کے سال" else "6. Years of Experience") },
                leadingIcon = { Icon(Icons.Default.Timeline, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("years_exp_input"),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Submit Registration
            Button(
                onClick = {
                    val isPhoneValid = phone.length == 11 && phone.startsWith("03") && phone.all { it.isDigit() }
                    if (!isPhoneValid) {
                        phoneError = "Phone number must be exactly 11 digits"
                        return@Button
                    }
                    val sArea = selectedArea ?: return@Button
                    citizenViewModel.registerCitizenProfile(
                        name = name.ifBlank { "Citizen Contributor" },
                        cnic = cnic.ifBlank { "35201-1234567-1" },
                        cnicPhotoUri = cnicPhotoUri.ifBlank { "attached_cnic_photo.png" },
                        phone = phone,
                        lat = latText.toDoubleOrNull(),
                        lng = lngText.toDoubleOrNull(),
                        selectedArea = sArea,
                        profession = profession,
                        yearsExp = yearsExpText.toIntOrNull() ?: 5,
                        onComplete = onRegistrationSuccess
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("submit_registration_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = if (isUrdu) "رجسٹریشن جمع کرائیں (منظوری کی منتظر)" else "Submit Profile for UC Verification",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
