package com.example.ui

import kotlinx.serialization.Serializable

@Serializable
sealed interface Screen {
    @Serializable object Onboarding : Screen
    @Serializable object Login : Screen
    @Serializable object Register : Screen
    @Serializable object PatientHome : Screen
    @Serializable data class DoctorDetail(val doctorId: Int) : Screen
    @Serializable object Cart : Screen
    @Serializable data class Payment(val totalFee: Double) : Screen
    @Serializable object DoctorChat : Screen
    @Serializable object AiChat : Screen
    @Serializable object EHRRecords : Screen
    @Serializable object Complaints : Screen
    @Serializable object AdminHome : Screen
}
