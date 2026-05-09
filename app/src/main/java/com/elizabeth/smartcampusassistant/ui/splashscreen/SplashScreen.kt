package com.elizabeth.smartcampusassistant.ui.splashscreen

import android.media.RingtoneManager
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.elizabeth.smartcampusassistant.navigation.Routes
import com.elizabeth.smartcampusassistant.R
import com.elizabeth.smartcampusassistant.ui.theme.SmartCampusAssistantTheme
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavHostController) {
    // Detect if we are in "Preview" mode
    val isPreview = LocalInspectionMode.current
    
    // If in preview, start with animation = true so content is visible immediately
    var startAnimation by remember { mutableStateOf(isPreview) }
    val context = LocalContext.current
    
    LaunchedEffect(Unit) {
        // Don't run navigation or sound logic in the preview
        if (isPreview) return@LaunchedEffect

        try {
            val notification = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val r = RingtoneManager.getRingtone(context, notification)
            r.play()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        startAnimation = true
        delay(3000)
        
        // Check if user is logged in
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser != null) {
            navController.navigate(Routes.HOME) {
                popUpTo(Routes.SPLASH) { inclusive = true }
            }
        } else {
            navController.navigate(Routes.LOGIN) {
                popUpTo(Routes.SPLASH) { inclusive = true }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = startAnimation,
            enter = fadeIn(animationSpec = tween(1500)) + scaleIn(initialScale = 0.8f, animationSpec = tween(1500))
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(24.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .size(180.dp)
                        .shadow(24.dp, CircleShape),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(4.dp, Color.White.copy(alpha = 0.5f))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.campus),
                        contentDescription = "Campus Image",
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = "Smart Campus",
                    color = Color.White,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-1).sp,
                    fontFamily = FontFamily.SansSerif
                )
                
                Text(
                    text = "Your Intelligent Academic Partner",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    letterSpacing = 1.sp
                )
                
                Spacer(modifier = Modifier.height(64.dp))
                
                // Animated Mission Statements
                val missionStatements = listOf(
                    "Connecting Students & Staff",
                    "Real-time Campus Updates",
                    "Seamless Academic Support",
                    "Your Virtual Campus Hub"
                )
                var currentStatementIndex by remember { mutableStateOf(0) }

                LaunchedEffect(Unit) {
                    while (true) {
                        delay(1500)
                        currentStatementIndex = (currentStatementIndex + 1) % missionStatements.size
                    }
                }

                AnimatedContent(
                    targetState = missionStatements[currentStatementIndex],
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(500)) + slideInVertically { it / 2 })
                            .togetherWith(fadeOut(animationSpec = tween(500)) + slideOutVertically { -it / 2 })
                    },
                    label = "MissionAnimation"
                ) { text ->
                    Text(
                        text = text,
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .background(
                                color = Color.White.copy(alpha = 0.1f),
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                CircularProgressIndicator(
                    color = Color.White.copy(alpha = 0.5f),
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    SmartCampusAssistantTheme {
        SplashScreen(rememberNavController())
    }
}
