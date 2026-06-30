package com.example.presentation.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.navigation.Screen
import com.example.ui.theme.LuxeBackgroundDark
import com.example.ui.theme.LuxeGold
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onNavigateNext: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "")
    
    // Smooth pulse scaling
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = ""
    )
    
    // Text fade-in state
    val alphaAnim = remember { Animatable(0f) }
    
    LaunchedEffect(key1 = true) {
        alphaAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1500, easing = LinearEasing)
        )
        delay(1200) // Beautiful cinematic lingering pause
        onNavigateNext(Screen.Onboarding.route)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LuxeBackgroundDark),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .scale(pulseScale)
                .alpha(alphaAnim.value)
        ) {
            // Elegant brand mark
            Text(
                text = "✨",
                fontSize = 48.sp,
                color = LuxeGold
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "A U R A",
                style = MaterialTheme.typography.displayLarge.copy(
                    color = LuxeGold,
                    fontWeight = FontWeight.ExtraLight,
                    letterSpacing = 12.sp
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "THE APEX OF LUXURY AI",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = LuxeGold.copy(alpha = 0.6f),
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 4.sp
                )
            )
        }
    }
}
