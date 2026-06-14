package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.MedicalViewModel

@Composable
fun AdminHomeScreen(
    viewModel: MedicalViewModel,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val doctors by viewModel.doctors.collectAsState()
    val allAppointments by viewModel.allAppointments.collectAsState()
    val allComplaints by viewModel.complaints.collectAsState()

    var activeSubTab by remember { mutableStateOf("Doctors") } // "Doctors", "Appointments", "Complaints"

    // Dialog Add Doctor States
    var showAddDialog by remember { mutableStateOf(false) }
    var docName by remember { mutableStateOf("") }
    var docSpecialty by remember { mutableStateOf("Cardiology") }
    var docFee by remember { mutableStateOf("") }
    var docDays by remember { mutableStateOf("Mon, Wed, Fri") }
    var docHours by remember { mutableStateOf("09:00 AM - 02:00 PM") }
    var docDesc by remember { mutableStateOf("") }

    // Dialog Edit Doctor States
    var showEditDialog by remember { mutableStateOf(false) }
    var selectedEditDoc by remember { mutableStateOf<Doctor?>(null) }
    var editName by remember { mutableStateOf("") }
    var editFee by remember { mutableStateOf("") }
    var editHours by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            @OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("MediConsult Admin Panel", color = Color.White, fontWeight = FontWeight.Black) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary),
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.Logout, "Log out admin", tint = Color.White)
                    }
                }
            )
        },
        floatingActionButton = {
            if (activeSubTab == "Doctors") {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.Add, "Add Doctor")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Analytics cards row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Active Doctors", fontSize = 11.sp, color = Color.Gray)
                        Text(doctors.size.toString(), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Appointments", fontSize = 11.sp, color = Color.Gray)
                        Text(allAppointments.size.toString(), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Open Complaints", fontSize = 11.sp, color = Color.Gray)
                        val openCount = allComplaints.count { it.status == "Pending" }
                        Text(openCount.toString(), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD32F2F))
                    }
                }
            }

            // Tab bar "Doctors", "Appointments", "Complaints"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf("Doctors", "Appointments", "Complaints").forEach { name ->
                    val isSel = (activeSubTab == name)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { activeSubTab = name }
                            .padding(vertical = 8.dp)
                    ) {
                        Text(
                            text = name,
                            fontSize = 14.sp,
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSel) MaterialTheme.colorScheme.primary else Color.Gray
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .height(3.dp)
                                .width(60.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(if (isSel) MaterialTheme.colorScheme.primary else Color.Transparent)
                        )
                    }
                }
            }

            // Tabs Content
            when (activeSubTab) {
                "Doctors" -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(14.dp)
                    ) {
                        items(doctors) { doc ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(doc.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text("${doc.specialty} | Fee: $${doc.fee}", fontSize = 12.sp, color = Color(0xFF00796B))
                                        Text("Schedule: ${doc.availabilityDays} (${doc.availabilityHours})", fontSize = 11.sp, color = Color.Gray)
                                    }

                                    IconButton(
                                        onClick = {
                                            selectedEditDoc = doc
                                            editName = doc.name
                                            editFee = doc.fee.toString()
                                            editHours = doc.availabilityHours
                                            showEditDialog = true
                                        }
                                    ) {
                                        Icon(Icons.Default.Edit, "Edit Doctor detail", tint = Color(0xFF00796B))
                                    }

                                    IconButton(onClick = { viewModel.deleteDoctor(doc) }) {
                                        Icon(Icons.Default.Delete, "Delete Doctor profile", tint = Color(0xFFD32F2F))
                                    }
                                }
                            }
                        }
                    }
                }

                "Appointments" -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(14.dp)
                    ) {
                        if (allAppointments.isEmpty()) {
                            item {
                                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                    Text("No medical appointments booked in the system.", color = Color.Gray)
                                }
                            }
                        } else {
                            items(allAppointments) { appt ->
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
                                            Text("Patient: ${appt.patientName}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(Color(0xFFE0F2F1))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(appt.consultingType, color = Color(0xFF004D40), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Doctor: ${appt.doctorName} (${appt.specialty})", fontSize = 12.sp, color = Color(0xFF00796B))
                                        Text("Assigned Slot: ${appt.slotDate} at ${appt.slotTime} | Paid: $${appt.fee}", fontSize = 11.sp, color = Color.Gray)
                                    }
                                }
                            }
                        }
                    }
                }

                "Complaints" -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(14.dp)
                    ) {
                        if (allComplaints.isEmpty()) {
                            item {
                                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                    Text("No patient complaints in logs.", color = Color.Gray)
                                }
                            }
                        } else {
                            items(allComplaints) { comp ->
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
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(comp.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(
                                                        if (comp.status == "Resolved") Color(0xFFE8F5E9) else Color(0xFFFFF3E0)
                                                    )
                                                    .clickable {
                                                        if (comp.status == "Pending") {
                                                            viewModel.resolveComplaint(comp)
                                                            Toast.makeText(context, "Complaint toggled to Resolved!", Toast.LENGTH_SHORT).show()
                                                        }
                                                    }
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = if (comp.status == "Resolved") "Resolved ✓" else "Pending - Click Resolve",
                                                    color = if (comp.status == "Resolved") Color(0xFF2E7D32) else Color(0xFFE65100),
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        Text("Filer: ${comp.userName} (UserID: ${comp.userId})", fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(top = 2.dp))
                                        Text(comp.message, fontSize = 12.sp, color = Color.DarkGray, modifier = Modifier.padding(top = 4.dp))
                                        Text("Filed on: ${comp.date}", fontSize = 9.sp, color = Color.LightGray, modifier = Modifier.padding(top = 6.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Dialog ADD DOCTOR
            if (showAddDialog) {
                AlertDialog(
                    onDismissRequest = { showAddDialog = false },
                    confirmButton = {
                        Button(
                            onClick = {
                                val parsedFee = docFee.toDoubleOrNull() ?: 0.0
                                if (docName.isBlank() || parsedFee <= 0) {
                                    Toast.makeText(context, "Please enter valid doctor name & consult fee.", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                viewModel.addNewDoctor(docName, docSpecialty, parsedFee, docDays, docHours, docDesc)
                                showAddDialog = false
                                docName = ""
                                docFee = ""
                                docDesc = ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00796B))
                        ) {
                            Text("Add Clinician", color = Color.White)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showAddDialog = false }) {
                            Text("Cancel", color = Color.Gray)
                        }
                    },
                    title = { Text("Add Brand New Doctor Specialty", fontWeight = FontWeight.Black) },
                    text = {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                        ) {
                            OutlinedTextField(
                                value = docName,
                                onValueChange = { docName = it },
                                label = { Text("Doctor Name") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Specialty dropdown-simulation (Simple selectable Row)
                            Text("Specialty Category", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                            val specialties = listOf("Cardiology", "Neurology", "Orthopedics", "Pediatrics", "Dermatology")
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                LazyColumn(modifier = Modifier.height(100.dp).fillMaxWidth()) {
                                    items(specialties) { spec ->
                                        val isSelected = (spec == docSpecialty)
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(if (isSelected) Color(0xFFE0F2F1) else Color.Transparent)
                                                .clickable { docSpecialty = spec }
                                                .padding(8.dp)
                                        ) {
                                            Text(spec, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal, color = Color(0xFF004D40))
                                        }
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = docFee,
                                onValueChange = { docFee = it },
                                label = { Text("Consulting Fee ($)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = docDays,
                                onValueChange = { docDays = it },
                                label = { Text("Days Scheduled") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = docHours,
                                onValueChange = { docHours = it },
                                label = { Text("Hours Scheduled") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = docDesc,
                                onValueChange = { docDesc = it },
                                label = { Text("Short bio / descriptions...") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                )
            }

            // Dialog EDIT / REPLACE DOCTOR
            if (showEditDialog && selectedEditDoc != null) {
                AlertDialog(
                    onDismissRequest = { showEditDialog = false },
                    confirmButton = {
                        Button(
                            onClick = {
                                val parsedFee = editFee.toDoubleOrNull() ?: 0.0
                                if (editName.isBlank() || parsedFee <= 0) {
                                    return@Button
                                }
                                viewModel.replaceDoctor(selectedEditDoc!!, editName, parsedFee, editHours)
                                showEditDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00796B))
                        ) {
                            Text("Save Configurations", color = Color.White)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showEditDialog = false }) {
                            Text("Cancel", color = Color.Gray)
                        }
                    },
                    title = { Text("Edit / Replace Clinician Attributes", fontWeight = FontWeight.Bold) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = editName,
                                onValueChange = { editName = it },
                                label = { Text("Doctor Name") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = editFee,
                                onValueChange = { editFee = it },
                                label = { Text("Consulting Fee ($)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = editHours,
                                onValueChange = { editHours = it },
                                label = { Text("Scheduled Hours") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                )
            }
        }
    }
}
