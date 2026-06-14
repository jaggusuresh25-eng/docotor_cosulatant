package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.MedicalViewModel

@Composable
fun PatientHomeScreen(
    viewModel: MedicalViewModel,
    onNavigateToDoctor: (Int) -> Unit,
    onNavigateToCart: () -> Unit,
    onNavigateToEHR: () -> Unit,
    onNavigateToAiChat: () -> Unit,
    onNavigateToDocChat: () -> Unit,
    onNavigateToComplaints: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val user by viewModel.currentUser.collectAsState()
    val doctorList by viewModel.doctors.collectAsState()
    val cart by viewModel.cartItems.collectAsState()

    var activeSpecialtyFilter by remember { mutableStateOf("All") }
    var searchKeyword by remember { mutableStateOf("") }

    val filteredDoctors = doctorList.filter {
        (activeSpecialtyFilter == "All" || it.specialty == activeSpecialtyFilter) &&
        (searchKeyword.isBlank() || it.name.contains(searchKeyword, ignoreCase = true) || it.specialty.contains(searchKeyword, ignoreCase = true))
    }

    Scaffold(
        topBar = {
            @OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MedicalServices, "Brand Logo", tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("MediConsult Portal", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToCart) {
                        BadgedBox(badge = {
                            if (cart.isNotEmpty()) {
                                Badge(containerColor = Color(0xFFE57373)) {
                                    Text(cart.size.toString(), color = Color.White)
                                }
                            }
                        }) {
                            Icon(Icons.Default.ShoppingCart, "Shopping Cart", tint = Color.White)
                        }
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.Logout, "Logout", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                NavigationBarItem(
                    selected = true,
                    onClick = { /* Already Home */ },
                    icon = { Icon(Icons.Default.Home, "Home", tint = MaterialTheme.colorScheme.primary) },
                    label = { Text("Home", color = MaterialTheme.colorScheme.onPrimaryContainer) }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToEHR,
                    icon = { Icon(Icons.Default.Healing, "Health Records") },
                    label = { Text("EHR Records") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToAiChat,
                    icon = { Icon(Icons.Default.SmartToy, "AI Consult") },
                    label = { Text("AI Consult") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToDocChat,
                    icon = { Icon(Icons.Default.Chat, "Clinician Chat") },
                    label = { Text("Secure Chat") }
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 16.dp)
        ) {
            // WELCOME HEADER BANNER
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF004D40)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Hello, ${user?.username ?: "Patient"}! 👋",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Age: ${user?.age ?: "N/A"} | Blood Type: ${user?.bloodGroup ?: "N/A"}",
                            fontSize = 13.sp,
                            color = Color(0xFFB2DFDB),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Book instantaneous clinical appointments, buy essential tablets, and review diagnostics history 24/7.",
                            fontSize = 13.sp,
                            color = Color.White,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            // EMERGENCY 1-CLICK CALL DISPATCH SECTION
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFFFB4AB), RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFDAD6))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.HealthAndSafety,
                                    contentDescription = "Emergency Assistance Icon",
                                    tint = Color(0xFF410002),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Emergency Assistance",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF410002)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF410002))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "DISPATCH LIVE",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }

                        Text(
                            text = "Need immediate rescue or ambulance help? Tap below for direct support dispatch lines.",
                            fontSize = 11.sp,
                            color = Color(0xFF410002).copy(alpha = 0.8f)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Ambulance Number 108
                            Button(
                                onClick = {
                                    val callIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:108"))
                                    context.startActivity(callIntent)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBA1A1A)),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.LocalHospital, "Ambulance", tint = Color.White, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Call 108", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                                }
                            }

                            // Unified Help Number 112
                            Button(
                                onClick = {
                                    val callIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:112"))
                                    context.startActivity(callIntent)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBA1A1A)),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Phone, "SOS", tint = Color.White, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Call 112", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }

            // NAVIGATION BUTTONS GRID (Complaints, Store, Lab tests, records)
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateToComplaints() },
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Feedback, "ComplaintBox", tint = Color(0xFF00796B))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Lodge Complaint", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateToEHR() },
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.HealthAndSafety, "Records", tint = Color(0xFF00796B))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("History EHR", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // FILTER MEDICINES / LAB TESTS SECTION
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "🏪 E-PHARMACY & LABS SECTION",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF212121),
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                // Medicines Catalog Carousel
                Text("Vitamins / Tablets / Syrups", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color.Gray)
                LazyRow(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(viewModel.medicineCatalog) { med ->
                        Card(
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            modifier = Modifier
                                .width(200.dp)
                                .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(8.dp))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(med.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(med.category, fontSize = 10.sp, color = Color(0xFF00796B), fontWeight = FontWeight.Bold)
                                Text(med.description, fontSize = 10.sp, color = Color.Gray, minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(vertical = 4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("$${med.price}", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = Color(0xFF2E7D32))
                                    IconButton(
                                        onClick = {
                                            viewModel.addMedicineToCart(med)
                                            Toast.makeText(context, "${med.name} added to cart!", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.size(28.dp).background(Color(0xFFE0F2F1), CircleShape)
                                    ) {
                                        Icon(Icons.Default.Add, "Add medicine", tint = Color(0xFF00796B), modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // Lab Test Custom Bookings
                Text("Laboratory Diagnostics & Health Assessment Tests", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color.Gray, modifier = Modifier.padding(top = 8.dp))
                LazyRow(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(viewModel.labTestCatalog) { test ->
                        Card(
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            modifier = Modifier
                                .width(200.dp)
                                .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(8.dp))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(test.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("Lab Test Diagnostic", fontSize = 10.sp, color = Color(0xFFD32F2F), fontWeight = FontWeight.Bold)
                                Text(test.description, fontSize = 10.sp, color = Color.Gray, minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(vertical = 4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("$${test.price}", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = Color(0xFF2E7D32))
                                    IconButton(
                                        onClick = {
                                            viewModel.addLabTestToCart(test)
                                            Toast.makeText(context, "${test.name} scheduling added to cart!", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.size(28.dp).background(Color(0xFFFFEBEE), CircleShape)
                                    ) {
                                        Icon(Icons.Default.Add, "Add lab test", tint = Color(0xFFD32F2F), modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // CLINICAL CLINIC DISPATCH & DOCTORS LIST
            item {
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "🧑‍⚕️ REGISTERED CLINICAL SPECIALISTS",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF212121),
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // Search Box
                OutlinedTextField(
                    value = searchKeyword,
                    onValueChange = { searchKeyword = it },
                    label = { Text("Search by doctor name or specialized skill...") },
                    leadingIcon = { Icon(Icons.Default.Search, "Search Icon", tint = Color.Gray) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF00796B), focusedLabelColor = Color(0xFF00796B)),
                    singleLine = true
                )

                // SPECIALTY CHIPS SELECTOR BAR
                val specialtiesList = listOf("All", "Cardiology", "Neurology", "Orthopedics", "Pediatrics", "Dermatology")
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(specialtiesList) { spec ->
                        val isSel = (spec == activeSpecialtyFilter)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isSel) Color(0xFF00796B) else Color(0xFFE0F2F1))
                                .clickable { activeSpecialtyFilter = spec }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = spec,
                                color = if (isSel) Color.White else Color(0xFF004D40),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // If empty
            if (filteredDoctors.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Inbox, "No results", tint = Color.LightGray, modifier = Modifier.size(48.dp))
                        Text("No doctors match this filter in the area.", color = Color.Gray, fontSize = 13.sp, textAlign = TextAlign.Center)
                    }
                }
            }

            items(filteredDoctors) { doc ->
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clickable { onNavigateToDoctor(doc.id) },
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Avatar
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF00796B).copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, "Doctor photo", tint = Color(0xFF00796B), modifier = Modifier.size(32.dp))
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(doc.name, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Color(0xFF212121))
                            Text(doc.specialty, color = Color(0xFF00796B), fontSize = 12.sp, fontWeight = FontWeight.Bold)

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Icon(Icons.Default.Star, "Rating", tint = Color(0xFFFFB300), modifier = Modifier.size(16.dp))
                                Text(
                                    text = " ${doc.rating}  | Ratio: ${doc.experience}",
                                    fontSize = 11.sp,
                                    color = Color.DarkGray
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text("$${doc.fee}", fontWeight = FontWeight.Black, fontSize = 16.sp, color = Color(0xFF2E7D32))
                            Text("Consult Fee", fontSize = 10.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFFE0F2F1))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("Select Slots", color = Color(0xFF004D40), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun DoctorDetailScreen(
    doctorId: Int,
    viewModel: MedicalViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToCart: () -> Unit
) {
    val context = LocalContext.current
    var doctor by remember { mutableStateOf<Doctor?>(null) }

    LaunchedEffect(doctorId) {
        // Query doctor from database safely on launch
        viewModel.doctors.value.find { it.id == doctorId }?.let {
            doctor = it
        }
    }

    Scaffold(
        topBar = {
            @OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text(doctor?.name ?: "Doctor Profile", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Go Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary)
            )
        }
    ) { innerPadding ->
        if (doctor == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            val doc = doctor!!
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            ) {
                // Header Bio Panel Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(84.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF00796B).copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, "Avatar large", tint = Color(0xFF00796B), modifier = Modifier.size(56.dp))
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(doc.name, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF212121))
                        Text(doc.specialty, fontSize = 14.sp, color = Color(0xFF00796B), fontWeight = FontWeight.Bold)

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Star, "rating star", tint = Color(0xFFFFC107), modifier = Modifier.size(18.dp))
                            Text(" ${doc.rating} Excellent Ratings", fontSize = 13.sp, color = Color.DarkGray)
                            Spacer(modifier = Modifier.width(16.dp))
                            Icon(Icons.Default.Verified, "Verified expert", tint = Color(0xFF2E7D32), modifier = Modifier.size(18.dp))
                            Text(" ${doc.experience} Practice", fontSize = 13.sp, color = Color.DarkGray)
                        }

                        Divider(color = Color(0xFFE0E0E0), modifier = Modifier.padding(vertical = 16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Fee Amount", fontSize = 11.sp, color = Color.Gray)
                                Text("$${doc.fee}", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color(0xFF2E7D32))
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Active Schedule", fontSize = 11.sp, color = Color.Gray)
                                Text(doc.availabilityDays, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF212121))
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Daily Hours", fontSize = 11.sp, color = Color.Gray)
                                Text(doc.availabilityHours, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF212121))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Detail Description Bio
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("About Specialist", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF004D40))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = doc.description.ifBlank { "Formal specialty practitioner registered under MediConsult. Provides diagnosis checkups, patient tracking, emergency medication and direct support advice." },
                            fontSize = 13.sp,
                            color = Color(0xFF616161),
                            lineHeight = 20.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Default Clinic Venue:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF004D40))
                        Text(doc.clinicAddress, fontSize = 12.sp, color = Color.Gray)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Cart Booking controls
                Text("Select Consulting Format to Book", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray, modifier = Modifier.padding(bottom = 8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Online Video consultation
                    Button(
                        onClick = {
                            viewModel.addDoctorToCart(doc, "Online Consultation")
                            Toast.makeText(context, "Added Online video consultation with ${doc.name} to cart!", Toast.LENGTH_SHORT).show()
                            onNavigateToCart()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00796B)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Online Consult", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text("Video call", fontSize = 9.sp, color = Color(0xFFB2DFDB))
                        }
                    }

                    // Offline Clinic visit
                    Button(
                        onClick = {
                            viewModel.addDoctorToCart(doc, "Clinic Visit")
                            Toast.makeText(context, "Added physical Clinic Visit to ${doc.name} to cart!", Toast.LENGTH_SHORT).show()
                            onNavigateToCart()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE57373)), // Accent coral
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Offline Visit", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text("Clinic physical", fontSize = 9.sp, color = Color(0xFFFFEBEE))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CartScreen(
    viewModel: MedicalViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToPayment: (Double) -> Unit
) {
    val cartItems by viewModel.cartItems.collectAsState()
    val totalFee = cartItems.sumOf { it.price * it.quantity }

    Scaffold(
        topBar = {
            @OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("Shopping Cart System", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary),
                actions = {
                    if (cartItems.isNotEmpty()) {
                        TextButton(onClick = { viewModel.clearCart() }) {
                            Text("Clear", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (cartItems.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.ShoppingCart, "Empty shopping cart", tint = Color.LightGray, modifier = Modifier.size(80.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Your Cart is empty.", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                    Text("Please select clinical specialists, tablets or lab tests.", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp))
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    items(cartItems) { item ->
                        val itemColor = when (item.itemType) {
                            "DoctorFee" -> Color(0xFFE0F2F1) // Teal theme
                            "LabTest" -> Color(0xFFFFEBEE) // Red/pink theme
                            else -> Color(0xFFFFF3E0) // Orange/Pharmacy theme
                        }
                        val itemTypeLabel = when (item.itemType) {
                            "DoctorFee" -> "Clinical Doctor Booking"
                            "LabTest" -> "Home Lab Diagnostic Test"
                            else -> "E-Pharmacy Item"
                        }

                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(itemColor)
                                )
                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(itemTypeLabel, fontSize = 10.sp, color = Color.Gray)
                                    Text(item.description, fontSize = 10.sp, color = Color.Gray)
                                }

                                Text(
                                    text = "$${String.format("%.2f", item.price)}",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    color = Color(0xFF2E7D32)
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                IconButton(onClick = { viewModel.removeCartItem(item) }) {
                                    Icon(Icons.Default.Delete, "Remove Item From Cart", tint = Color(0xFFD32F2F))
                                }
                            }
                        }
                    }
                }

                // Billing info panel
                Card(
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Unified Total Amount:", fontSize = 15.sp, fontWeight = FontWeight.Medium, color = Color.Gray)
                            Text("$${String.format("%.2f", totalFee)}", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color(0xFF2E7D32))
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { onNavigateToPayment(totalFee) },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Text("Proceed to Digital Settlement & Checkout", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MedicalRecordsEHRScreen(
    viewModel: MedicalViewModel,
    onNavigateBack: () -> Unit
) {
    val records by viewModel.medicalRecords.collectAsState()
    var openAddSheet by remember { mutableStateOf(false) }

    // Input States
    var dName by remember { mutableStateOf("") }
    var diagnosisInput by remember { mutableStateOf("") }
    var symptomsInput by remember { mutableStateOf("") }
    var presInput by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            @OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("Health Records Matrix EHR", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { openAddSheet = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, "add health records icon")
                Spacer(modifier = Modifier.width(6.dp))
                Text("Insert EHR Record")
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (records.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.HealthAndSafety, "No Diagnostics History", tint = Color.LightGray, modifier = Modifier.size(72.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No local diagnostics records found.", fontWeight = FontWeight.Bold, color = Color.Black)
                    Text("Book consultation or click standard EHR button at bottom right to add.", fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp))
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp)
                ) {
                    items(records) { rec ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Logged Clinician: ${rec.doctorName}", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                                    Text(rec.recordDate, fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(modifier = Modifier.padding(vertical = 2.dp)) {
                                    Text("EHR Clinical Diagnosis: ", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.DarkGray)
                                    Text(rec.diagnosis, fontSize = 11.sp)
                                }
                                Row(modifier = Modifier.padding(vertical = 2.dp)) {
                                    Text("Symptoms Narrated: ", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.DarkGray)
                                    Text(rec.symptoms, fontSize = 11.sp)
                                }
                                Row(modifier = Modifier.padding(vertical = 2.dp)) {
                                    Text("Syllabi Pharmaceutics: ", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.DarkGray)
                                    Text(rec.prescription, fontSize = 11.sp, color = Color(0xFFD32F2F), fontWeight = FontWeight.Medium)
                                }

                                if (rec.labResultNotes.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(0xFFFFF3E0))
                                            .padding(6.dp)
                                    ) {
                                        Text("Diagnostic lab logs: ${rec.labResultNotes}", fontSize = 10.sp, color = Color(0xFFE65100))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Record insertion dialog
            if (openAddSheet) {
                AlertDialog(
                    onDismissRequest = { openAddSheet = false },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (dName.isBlank() || diagnosisInput.isBlank()) {
                                    return@Button
                                }
                                viewModel.addCustomMedicalRecord(dName, diagnosisInput, symptomsInput, presInput)
                                openAddSheet = false
                                dName = ""
                                diagnosisInput = ""
                                symptomsInput = ""
                                presInput = ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00796B))
                        ) {
                            Text("Insert to Offline EHR", color = Color.White)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { openAddSheet = false }) {
                            Text("Dismiss", color = Color.Gray)
                        }
                    },
                    title = { Text("Insert Health Timeline Log", fontWeight = FontWeight.Bold) },
                    text = {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = dName,
                                onValueChange = { dName = it },
                                label = { Text("Consultant Practitioner / Clinic") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = symptomsInput,
                                onValueChange = { symptomsInput = it },
                                label = { Text("Narrated Pain Symptoms") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = diagnosisInput,
                                onValueChange = { diagnosisInput = it },
                                label = { Text("Primary EHR Clinic Diagnosing") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = presInput,
                                onValueChange = { presInput = it },
                                label = { Text("Prescribed Tablets / Syrups list") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun PatientComplaintsScreen(
    viewModel: MedicalViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val complaints by viewModel.userComplaints.collectAsState()

    var title by remember { mutableStateOf("") }
    var bodyMsg by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            @OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("Clinic Feedback & Complaints", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(18.dp)
        ) {
            Text(
                "Feedback / Clinic Complaint Form",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Text(
                "Lodge concerns directly regarding doctor attendance constraints, billing delays, or software issues.",
                fontSize = 11.sp,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Concern Subject (e.g. Doctor Late, Tech Lag)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = bodyMsg,
                        onValueChange = { bodyMsg = it },
                        label = { Text("Explain feedback context in depth...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            viewModel.submitComplaint(title, bodyMsg) { ok ->
                                if (ok) {
                                    Toast.makeText(context, "Complaint filed successfully. Admin is alerted.", Toast.LENGTH_SHORT).show()
                                    title = ""
                                    bodyMsg = ""
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)), // Red alarm
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Lodge Formal Complaint", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Historical Feedback Timelines", fontSize = 14.sp, fontWeight = FontWeight.Bold)

            if (complaints.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp), contentAlignment = Alignment.Center
                ) {
                    Text("No complaints received prior.", color = Color.Gray, fontSize = 12.sp)
                }
            } else {
                complaints.forEach { c ->
                    val statusColor = if (c.status == "Resolved") Color(0xFF2E7D32) else Color(0xFFE65100)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(c.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(statusColor.copy(alpha = 0.15f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(c.status, color = statusColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Text(c.message, fontSize = 11.sp, color = Color.DarkGray, modifier = Modifier.padding(top = 4.dp))
                            Text("Lodged Date: ${c.date}", fontSize = 9.sp, color = Color.Gray, modifier = Modifier.padding(top = 6.dp))
                        }
                    }
                }
            }
        }
    }
}
