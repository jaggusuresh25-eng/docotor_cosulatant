package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.network.askGemini
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AvailableMedicine(
    val id: Int,
    val name: String,
    val category: String, // "Tablet", "Syrup", "Supply", "Injection"
    val price: Double,
    val description: String
)

data class AvailableLabTest(
    val id: Int,
    val name: String,
    val price: Double,
    val description: String
)

class MedicalViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val dao = database.dao()
    val sessionManager = SessionManager(application)

    // Current State
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    val doctors: StateFlow<List<Doctor>> = dao.getAllDoctors()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartItems: StateFlow<List<CartItem>> = dao.getCartItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAppointments: StateFlow<List<Appointment>> = dao.getAllAppointments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatMessages: StateFlow<List<ChatMessage>> = dao.getChatMessages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val complaints: StateFlow<List<Complaint>> = dao.getAllComplaints()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _medicalRecords = MutableStateFlow<List<MedicalRecord>>(emptyList())
    val medicalRecords: StateFlow<List<MedicalRecord>> = _medicalRecords.asStateFlow()

    private val _userComplaints = MutableStateFlow<List<Complaint>>(emptyList())
    val userComplaints: StateFlow<List<Complaint>> = _userComplaints.asStateFlow()

    // Interactive States
    private val _aiMessages = MutableStateFlow<List<Pair<String, String>>>(
        listOf("model" to "Greetings! I am your MediConsult AI triage bot. Ask me anything about cardiology, brain cells, orthopedics, body wellness, lab panels, or medicines! Disclaimer: Always book formal specialist consultations for precise diagnoses.")
    )
    val aiMessages: StateFlow<List<Pair<String, String>>> = _aiMessages.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    // Store Listings (Mock Catalog for Real Store Feature)
    val medicineCatalog = listOf(
        AvailableMedicine(1, "Paracetamol 500mg", "Tablet", 4.99, "Essential relief for fever, headache, and minor body pains."),
        AvailableMedicine(2, "Amoxicillin 250mg", "Tablet", 15.50, "Broad-spectrum prescription antibiotic for bacterial throat & chest infections."),
        AvailableMedicine(3, "Benadryl Dry Cough Syrup", "Syrup", 8.25, "Soothes severe throat tickling, cough irritation, and allergies."),
        AvailableMedicine(4, "Aspirin 75mg Low-Dose", "Tablet", 3.50, "Daily blood-thinning cardio maintenance pill to prevent clots."),
        AvailableMedicine(5, "Comprehensive Medical First-Aid Kit", "Supply", 24.99, "Equipped with bandages, sterilizers, gauze, scissors, and antiseptics."),
        AvailableMedicine(6, "Insulin Glargine Disposable Pen", "Injection", 45.00, "Refillable subcutaneous insulin pen for type-2 diabetes maintenance."),
        AvailableMedicine(7, "Multivitamin Active Co-factors", "Tablet", 12.99, "Daily immune booster with zinc, vitamins C, D3, and minerals.")
    )

    val labTestCatalog = listOf(
        AvailableLabTest(101, "Complete Blood Count (CBC)", 29.99, "Detailed examination of white blood cells, red blood cells, and platelets."),
        AvailableLabTest(102, "Lipid Health panel (Cholesterol)", 39.99, "Measures LDL, HDL, total blood cholesterol, and cardiovascular fat risks."),
        AvailableLabTest(103, "Fasting Blood Glucose (HbA1c)", 19.99, "Checks average blood-sugar levels across the preceding 90 days."),
        AvailableLabTest(104, "Comprehensive Liver Function (LFT)", 49.00, "Assesses liver health, screening for jaundice, liver toxicity, and enzymes."),
        AvailableLabTest(105, "Contrast Brain MRI Scan", 350.00, "High-resolution resonance diagnostic imaging for nerves, brain tissue, and spines."),
        AvailableLabTest(106, "Standard Electrocardiography (ECG)", 45.00, "Measures electrical nerve pathways in the heart to detect arrhythmias.")
    )

    init {
        // Pre-fill specialist doctors, reset logged in if corrupted
        viewModelScope.launch {
            dao.getAllDoctors().first().let { currentList ->
                if (currentList.isEmpty()) {
                    val initialDoctors = listOf(
                        Doctor(name = "Dr. Robert Carter", specialty = "Cardiology", rating = 4.9f, experience = "15 years", fee = 150.00, availabilityDays = "Mon, Wed, Fri", availabilityHours = "09:00 AM - 01:00 PM", description = "Chief of Cardiothoracic Operations. Dr. Carter is an expert in heart valves, blood vessel flow, arterial plaque, and custom cardiovascular health tracking.", acceptsOnline = true),
                        Doctor(name = "Dr. Sarah Jenkins", specialty = "Neurology", rating = 4.8f, experience = "12 years", fee = 180.00, availabilityDays = "Tue, Thu", availabilityHours = "10:00 AM - 04:00 PM", description = "Certified double-board neurologist specializing in cerebral wellness, spinal column pathways, nerve coordination, and chronic migraine therapies.", acceptsOnline = true),
                        Doctor(name = "Dr. Amit Verma", specialty = "Orthopedics", rating = 4.7f, experience = "10 years", fee = 120.00, availabilityDays = "Mon, Tue, Thu", availabilityHours = "11:00 AM - 05:00 PM", description = "Orthopedics specialist focused on bone replacements, sports tissue restoration, joint arthritis, and spinal column realignment therapies.", acceptsOnline = false),
                        Doctor(name = "Dr. Emily Watson", specialty = "Pediatrics", rating = 4.9f, experience = "8 years", fee = 100.00, availabilityDays = "Wed, Fri", availabilityHours = "08:00 AM - 12:00 PM", description = "Compassionate child pediatrician guiding parents through infantile immunizations, cold recovery, pediatric development, and daily nutrition.", acceptsOnline = true),
                        Doctor(name = "Dr. David Miller", specialty = "Dermatology", rating = 4.6f, experience = "9 years", fee = 110.00, availabilityDays = "Tue, Wed, Sat", availabilityHours = "02:00 PM - 06:00 PM", description = "Clinical dermatologist focused on acne extraction, eczema healing, severe psoriasis treatment, skin cancer screening, and pigment repair.", acceptsOnline = true)
                    )
                    initialDoctors.forEach { dao.insertDoctor(it) }
                }
            }

            // Restore login user if exists
            val savedUserId = sessionManager.userId
            if (sessionManager.isLoggedIn && savedUserId != -1) {
                val dbUser = dao.getUserById(savedUserId)
                if (dbUser != null) {
                    _currentUser.value = dbUser
                    loadUserHistory(dbUser.id)
                } else {
                    sessionManager.logoutUser()
                }
            }
        }
    }

    private fun loadUserHistory(userId: Int) {
        viewModelScope.launch {
            dao.getMedicalRecords(userId).collect {
                _medicalRecords.value = it
            }
        }
        viewModelScope.launch {
            dao.getComplaintsForUser(userId).collect {
                _userComplaints.value = it
            }
        }
    }

    // AUTH ACTIONS
    fun login(emailInput: String, passwordInput: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val user = dao.getUserByEmail(emailInput.trim())
            if (user == null) {
                onResult(false, "No registered account found with this email.")
            } else if (user.password != passwordInput) {
                onResult(false, "Incorrect credentials. Please verify your password.")
            } else {
                _currentUser.value = user
                sessionManager.loginUser(user.id, user.username, user.email, user.role)
                loadUserHistory(user.id)
                onResult(true, "Successfully logged in as ${user.role}!")
            }
        }
    }

    fun signup(
        usernameInput: String,
        emailInput: String,
        passwordInput: String,
        roleSelection: String,
        adminKeyInput: String,
        phoneInput: String,
        ageInput: String,
        bloodInput: String,
        onResult: (Boolean, String) -> Unit
    ) {
        if (usernameInput.isBlank() || emailInput.isBlank() || passwordInput.isBlank()) {
            onResult(false, "All fields are mandatory.")
            return
        }

        viewModelScope.launch {
            val existing = dao.getUserByEmail(emailInput.trim())
            if (existing != null) {
                onResult(false, "An account with this email is already registered.")
                return@launch
            }

            val finalRole = if (roleSelection == "Admin") {
                if (adminKeyInput.trim() != "admin123") {
                    onResult(false, "Invalid Administrator Authorization Key.")
                    return@launch
                }
                "Admin"
            } else {
                "Patient"
            }

            val newUser = User(
                username = usernameInput.trim(),
                email = emailInput.trim(),
                password = passwordInput,
                role = finalRole,
                phoneNumber = phoneInput.trim(),
                age = ageInput.trim(),
                bloodGroup = bloodInput.trim()
            )

            val newId = dao.insertUser(newUser)
            val createdUser = newUser.copy(id = newId.toInt())
            _currentUser.value = createdUser
            sessionManager.loginUser(createdUser.id, createdUser.username, createdUser.email, createdUser.role)
            loadUserHistory(createdUser.id)
            onResult(true, "Account created successfully!")
        }
    }

    fun logout() {
        sessionManager.logoutUser()
        _currentUser.value = null
        _medicalRecords.value = emptyList()
        _userComplaints.value = emptyList()
        viewModelScope.launch {
            dao.clearCart()
        }
    }

    // CART OPERATIONS
    fun addDoctorToCart(doctor: Doctor, consultationType: String) {
        viewModelScope.launch {
            val nameLabel = "Consultation: ${doctor.name} (${doctor.specialty}) [$consultationType]"
            val cartItem = CartItem(
                name = nameLabel,
                itemType = "DoctorFee",
                price = doctor.fee,
                quantity = 1,
                doctorId = doctor.id,
                description = "Offline Clinic Visit or Online Video session."
            )
            dao.insertCartItem(cartItem)
        }
    }

    fun addMedicineToCart(medicine: AvailableMedicine) {
        viewModelScope.launch {
            val cartItem = CartItem(
                name = medicine.name,
                itemType = "Medicine",
                price = medicine.price,
                quantity = 1,
                description = "Category: ${medicine.category}"
            )
            dao.insertCartItem(cartItem)
        }
    }

    fun addLabTestToCart(test: AvailableLabTest) {
        viewModelScope.launch {
            val cartItem = CartItem(
                name = test.name,
                itemType = "LabTest",
                price = test.price,
                quantity = 1,
                description = test.description
            )
            dao.insertCartItem(cartItem)
        }
    }

    fun removeCartItem(item: CartItem) {
        viewModelScope.launch {
            dao.removeCartItem(item)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            dao.clearCart()
        }
    }

    // PAYMENTS AND BOOKING PROCESSING
    fun processCheckout(paymentMethod: String, onFinished: () -> Unit) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val currentCart = cartItems.value
            val appointmentsToInsert = mutableListOf<Appointment>()
            val medicinesBought = mutableListOf<String>()
            val testsBought = mutableListOf<String>()

            for (item in currentCart) {
                if (item.itemType == "DoctorFee" && item.doctorId != null) {
                    val doctor = dao.getDoctorById(item.doctorId)
                    if (doctor != null) {
                        val consultingType = if (item.name.contains("Online")) "Online Consultation" else "Clinic Visit"
                        appointmentsToInsert.add(
                            Appointment(
                                userId = user.id,
                                doctorId = doctor.id,
                                doctorName = doctor.name,
                                specialty = doctor.specialty,
                                patientName = user.username,
                                slotDate = "2026-06-15", // Simulating subsequent Monday
                                slotTime = "10:30 AM",
                                consultingType = consultingType,
                                fee = doctor.fee,
                                symptomDescription = "Routine physical checks and record tracking.",
                                status = "Confirmed"
                            )
                        )
                    }
                } else if (item.itemType == "Medicine") {
                    medicinesBought.add(item.name)
                } else if (item.itemType == "LabTest") {
                    testsBought.add(item.name)
                }
            }

            // Save booked appointments in DB
            appointmentsToInsert.forEach {
                dao.insertAppointment(it)
                // Automatically generate a medical prescription record history!
                dao.insertMedicalRecord(
                    MedicalRecord(
                        userId = user.id,
                        doctorName = it.doctorName,
                        diagnosis = "Consultation recorded",
                        symptoms = "EHR setup",
                        prescription = "None prescribed yet. Telehealth follow-up consult open.",
                        recordDate = "2026-06-13"
                    )
                )
            }

            // Create record for lab tests and pharmacy purchases
            if (medicinesBought.isNotEmpty() || testsBought.isNotEmpty()) {
                val diagText = if (testsBought.isNotEmpty()) "Booked Lab Tests: ${testsBought.joinToString()}" else "E-Pharmacy Order"
                val presText = if (medicinesBought.isNotEmpty()) "Medicines Ordered: ${medicinesBought.joinToString()}" else "Diagnostics Scheduled"
                dao.insertMedicalRecord(
                    MedicalRecord(
                        userId = user.id,
                        doctorName = "MediConsult Dispatcher",
                        diagnosis = diagText,
                        symptoms = "Self-care purchase via cart",
                        prescription = presText,
                        recordDate = "2026-06-13",
                        labResultNotes = if (testsBought.isNotEmpty()) "Samples will be collected physically. Standard turnaround is 24 hours." else ""
                    )
                )
            }

            // Reset cart
            dao.clearCart()
            onFinished()
        }
    }

    // CHAT SUPPORT LOGS FOR RECOVERY
    fun sendSupportChatMessage(txt: String) {
        val user = _currentUser.value ?: return
        if (txt.isBlank()) return
        viewModelScope.launch {
            val msg = ChatMessage(
                senderName = user.username,
                messageText = txt,
                timestamp = System.currentTimeMillis()
            )
            dao.insertChatMessage(msg)

            // Simulate immediate Doctor/Admin answering for realistic interactive secure chat!
            kotlinx.coroutines.delay(1000)
            val reply = ChatMessage(
                senderName = "MediConsult Specialist Support",
                messageText = "Hello! Thanks for your follow-up message. We have securely received your query. A clinician specialized in health diagnostics holds an active slot and will respond directly. EHR sync has preserved this record.",
                timestamp = System.currentTimeMillis()
            )
            dao.insertChatMessage(reply)
        }
    }

    // SUBMIT COMPLAINT
    fun submitComplaint(titleInput: String, bodyInput: String, onResult: (Boolean) -> Unit) {
        val user = _currentUser.value ?: return
        if (titleInput.isBlank() || bodyInput.isBlank()) {
            onResult(false)
            return
        }
        viewModelScope.launch {
            val complaint = Complaint(
                userId = user.id,
                userName = user.username,
                title = titleInput.trim(),
                message = bodyInput.trim(),
                date = "2026-06-13",
                status = "Pending"
            )
            dao.insertComplaint(complaint)
            loadUserHistory(user.id)
            onResult(true)
        }
    }

    // ADMIN PRIVILEGIED STUFF
    fun addNewDoctor(name: String, specialty: String, fee: Double, days: String, hours: String, desc: String) {
        viewModelScope.launch {
            val d = Doctor(
                name = name,
                specialty = specialty,
                rating = 4.5f,
                experience = "5 years",
                fee = fee,
                availabilityDays = days,
                availabilityHours = hours,
                description = desc,
                acceptsOnline = true
            )
            dao.insertDoctor(d)
        }
    }

    fun replaceDoctor(oldDoctor: Doctor, newName: String, newFee: Double, newHours: String) {
        viewModelScope.launch {
            val updated = oldDoctor.copy(
                name = newName,
                fee = newFee,
                availabilityHours = newHours
            )
            dao.updateDoctor(updated)
        }
    }

    fun deleteDoctor(doctor: Doctor) {
        viewModelScope.launch {
            dao.deleteDoctor(doctor)
        }
    }

    fun resolveComplaint(complaint: Complaint) {
        viewModelScope.launch {
            val updated = complaint.copy(status = "Resolved")
            dao.insertComplaint(updated)
        }
    }

    // CUSTOM MEDICAL EHR ADDITION
    fun addCustomMedicalRecord(doctorName: String, diagnosis: String, symptoms: String, prescription: String) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val r = MedicalRecord(
                userId = user.id,
                doctorName = doctorName.trim(),
                diagnosis = diagnosis.trim(),
                symptoms = symptoms.trim(),
                prescription = prescription.trim(),
                recordDate = "2026-06-13"
            )
            dao.insertMedicalRecord(r)
            loadUserHistory(user.id) // Reload states
        }
    }

    // GEMINI BOT ENGINE CORES
    fun sendAiChatQuery(prompt: String) {
        if (prompt.isBlank()) return
        val currentHistory = _aiMessages.value
        _aiMessages.value = currentHistory + ("user" to prompt)
        _isAiLoading.value = true

        viewModelScope.launch {
            val updatedChatList = _aiMessages.value
            val response = askGemini(prompt, updatedChatList)
            _aiMessages.value = _aiMessages.value + ("model" to response)
            _isAiLoading.value = false
        }
    }

    fun clearAiChatSession() {
        _aiMessages.value = listOf(
            "model" to "Greetings! I am your MediConsult AI triage bot. Ask me anything about cardiology, brain cells, orthopedics, body wellness, lab panels, or medicines! Disclaimer: Always book formal specialist consultations for precise diagnoses."
        )
    }
}
