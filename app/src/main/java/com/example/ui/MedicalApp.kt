package com.example.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.ui.screens.*

@Composable
fun MedicalApp(
    viewModel: MedicalViewModel,
    startScreen: Screen = Screen.Onboarding
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = startScreen
    ) {
        composable<Screen.Onboarding> {
            OnboardingScreen(
                onFinished = {
                    navController.navigate(Screen.Login) {
                        popUpTo(Screen.Onboarding) { inclusive = true }
                    }
                }
            )
        }

        composable<Screen.Login> {
            LoginScreen(
                viewModel = viewModel,
                onNavigateToRegister = { navController.navigate(Screen.Register) },
                onLoginSuccess = { role ->
                    val dest = if (role == "Admin") Screen.AdminHome else Screen.PatientHome
                    navController.navigate(dest) {
                        popUpTo(Screen.Login) { inclusive = true }
                    }
                }
            )
        }

        composable<Screen.Register> {
            RegisterScreen(
                viewModel = viewModel,
                onNavigateToLogin = { navController.navigate(Screen.Login) },
                onRegisterSuccess = { role ->
                    val dest = if (role == "Admin") Screen.AdminHome else Screen.PatientHome
                    navController.navigate(dest) {
                        popUpTo(Screen.Register) { inclusive = true }
                    }
                }
            )
        }

        composable<Screen.PatientHome> {
            PatientHomeScreen(
                viewModel = viewModel,
                onNavigateToDoctor = { docId -> navController.navigate(Screen.DoctorDetail(docId)) },
                onNavigateToCart = { navController.navigate(Screen.Cart) },
                onNavigateToEHR = { navController.navigate(Screen.EHRRecords) },
                onNavigateToAiChat = { navController.navigate(Screen.AiChat) },
                onNavigateToDocChat = { navController.navigate(Screen.DoctorChat) },
                onNavigateToComplaints = { navController.navigate(Screen.Complaints) },
                onLogout = {
                    viewModel.logout()
                    navController.navigate(Screen.Login) {
                        popUpTo(Screen.PatientHome) { inclusive = true }
                    }
                }
            )
        }

        composable<Screen.DoctorDetail> { backStackEntry ->
            val route: Screen.DoctorDetail = backStackEntry.toRoute()
            DoctorDetailScreen(
                doctorId = route.doctorId,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToCart = { navController.navigate(Screen.Cart) }
            )
        }

        composable<Screen.Cart> {
            CartScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToPayment = { fee -> navController.navigate(Screen.Payment(fee)) }
            )
        }

        composable<Screen.Payment> { backStackEntry ->
            val route: Screen.Payment = backStackEntry.toRoute()
            UnifiedPaymentScreen(
                totalPrice = route.totalFee,
                viewModel = viewModel,
                onNavigateHome = {
                    navController.navigate(Screen.PatientHome) {
                        popUpTo(Screen.PatientHome) { inclusive = true }
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable<Screen.DoctorChat> {
            SecureDoctorChatScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable<Screen.AiChat> {
            AiConsultantChatbotScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable<Screen.EHRRecords> {
            MedicalRecordsEHRScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable<Screen.Complaints> {
            PatientComplaintsScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable<Screen.AdminHome> {
            AdminHomeScreen(
                viewModel = viewModel,
                onLogout = {
                    viewModel.logout()
                    navController.navigate(Screen.Login) {
                        popUpTo(Screen.AdminHome) { inclusive = true }
                    }
                }
            )
        }
    }
}
