package com.example.ui.screens

import com.example.ui.theme.*
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.tween
import androidx.compose.animation.with
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.LocalActivity
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class IntroSlide(
    val title: String,
    val text: String,
    val icon: ImageVector,
    val colorAccent: Color
)

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun OnboardingScreen(
    onFinished: () -> Unit
) {
    val slides = listOf(
        IntroSlide(
            title = "Real-Time Medical Consultations",
            text = "Seamlessly book online video consultations or offline clinic physical visits with double-board general practitioners and specialists.",
            icon = Icons.Default.MedicalServices,
            colorAccent = NaturalPrimary // Deep Teal
        ),
        IntroSlide(
            title = "E-Pharmacy & Home Lab Panels",
            text = "Add tablets, health syrups, vitamins, or diagnostic lab tests to your secure cart with integrated offline cash or digital checkout processing.",
            icon = Icons.Default.Healing,
            colorAccent = Color(0xFF004D40) // Slate Forest Green
        ),
        IntroSlide(
            title = "AI Triage & Emergency Calls",
            text = "Ask health query follow-ups directly to our state-of-the-art Gemini AI wellness bot, and unlock immediate 1-click rescue calling (108 / 112).",
            icon = Icons.Default.LocalHospital,
            colorAccent = NaturalError // Natural Tones Error/Emergency Red
        )
    )

    var currentSlideIndex by remember { mutableStateOf(0) }
    val slide = slides[currentSlideIndex]

    Scaffold { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            NaturalBackground, // Gentle Natural minty background base
                            Color.White
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header brand label
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MedicalServices,
                        contentDescription = "MediConsult Icon",
                        tint = NaturalPrimary,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "MediConsult",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = NaturalOnBackground
                    )
                }

                // Core slide slideshow animated widget
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        modifier = Modifier
                            .size(140.dp)
                            .clip(CircleShape)
                            .background(slide.colorAccent.copy(alpha = 0.15f)),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = slide.icon,
                            contentDescription = "Slide Icon",
                            tint = slide.colorAccent,
                            modifier = Modifier.size(64.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Text(
                        text = slide.title,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF212121),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = slide.text,
                        fontSize = 15.sp,
                        color = Color(0xFF616161),
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }

                // Bottom Pagination dots and control row
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                ) {
                    // Slide Indicators
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 24.dp)
                    ) {
                        slides.forEachIndexed { idx, _ ->
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .size(width = if (idx == currentSlideIndex) 24.dp else 8.dp, height = 8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (idx == currentSlideIndex) slide.colorAccent else Color.LightGray
                                    )
                            )
                        }
                    }

                    // Navigation buttons
                    Button(
                        onClick = {
                            if (currentSlideIndex < slides.size - 1) {
                                currentSlideIndex++
                            } else {
                                onFinished()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = slide.colorAccent),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("onboarding_next_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (currentSlideIndex == slides.size - 1) "Get Started" else "Next Step",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Next Icon",
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
