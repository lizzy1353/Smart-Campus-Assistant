package com.elizabeth.smartcampusassistant.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.elizabeth.smartcampusassistant.ui.aihelperscreen.AIHelperScreen
import com.elizabeth.smartcampusassistant.ui.authscreens.LoginScreen
import com.elizabeth.smartcampusassistant.ui.authscreens.SignupScreen
import com.elizabeth.smartcampusassistant.ui.chatscreen.StudentChatScreen
import com.elizabeth.smartcampusassistant.ui.homescreen.HomeScreen
import com.elizabeth.smartcampusassistant.ui.profilescreen.ProfileScreen
import com.elizabeth.smartcampusassistant.ui.splashscreen.SplashScreen
import com.elizabeth.smartcampusassistant.ui.timetablescreen.TimetableScreen
import com.elizabeth.smartcampusassistant.ui.assignmentscreen.AssignmentScreen
import com.elizabeth.smartcampusassistant.ui.directoryscreen.UserListScreen
import com.elizabeth.smartcampusassistant.ui.directoryscreen.UserDetailsScreen
import com.elizabeth.smartcampusassistant.ui.notificationscreen.NotificationScreen
import com.elizabeth.smartcampusassistant.ui.studenthubscreen.StudentHubScreen

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController(),
    startDestination: String = Routes.SPLASH
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(navController)
        }
        composable(Routes.LOGIN) {
            LoginScreen(navController)
        }
        composable(Routes.SIGNUP) {
            SignupScreen(navController)
        }
        composable(Routes.HOME) {
            HomeScreen(navController)
        }
        composable(Routes.TIMETABLE) {
            TimetableScreen(navController)
        }
        composable(Routes.ASSIGNMENTS) {
            AssignmentScreen(navController)
        }
        composable(Routes.AI_HELPER) {
            AIHelperScreen(navController)
        }
        composable(Routes.STUDENT_CHAT) { backStackEntry ->
            val receiverId = backStackEntry.arguments?.getString("receiverId") ?: ""
            StudentChatScreen(navController, receiverId)
        }
        composable(Routes.PROFILE) {
            ProfileScreen(navController)
        }
        composable(Routes.VIEW_USERS) {
            UserListScreen(navController)
        }
        composable(Routes.USER_DETAILS) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: ""
            UserDetailsScreen(navController, userId)
        }
        composable(Routes.NOTIFICATIONS) {
            NotificationScreen(navController)
        }
        composable(Routes.STUDENT_HUB) {
            StudentHubScreen(navController)
        }
    }

}

