package com.smapp.brinme

import android.content.Context
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import com.smapp.brinme.appinfo.AndroidAppInfoProvider
import com.smapp.brinme.locale.AndroidLanguageProvider
import com.smapp.brinme.locale.AndroidLanguageStorage
import com.smapp.brinme.media.AndroidImageUploader
import com.smapp.brinme.model.AuthModel
import com.smapp.brinme.model.ChatModel
import com.smapp.brinme.model.InviteModel
import com.smapp.brinme.model.RequestModel
import com.smapp.brinme.model.RideModel
import com.smapp.brinme.model.SearchLocationModel
import com.smapp.brinme.model.UserModel
import com.smapp.brinme.storage.AndroidNotificationStorage
import com.smapp.brinme.screens.ChatScreen
import com.smapp.brinme.screens.InviteScreen
import com.smapp.brinme.screens.NotificationsScreen
import com.smapp.brinme.screens.RateScreen
import com.smapp.brinme.screens.RequestsScreen
import com.smapp.brinme.screens.ReviewsScreen
import com.smapp.brinme.screens.RideMapScreen
import com.smapp.brinme.screens.RideRequestsScreen
import com.smapp.brinme.screens.SearchResultsScreen
import com.smapp.brinme.screens.SettingsScreen
import com.smapp.brinme.screens.UpdateProfileScreen
import com.smapp.brinme.screens.VerificationCentreScreen
import com.smapp.brinme.screens.auth.LoginScreen
import com.smapp.brinme.screens.auth.RegisterScreen
import com.smapp.brinme.screens.auth.ResetPasswordScreen
import com.smapp.brinme.screens.main.MainScreen
import com.smapp.brinme.storage.AndroidAppSettingsStorage
import com.smapp.brinme.storage.AndroidUserStorage
import com.smapp.brinme.viewmodel.AuthViewModel
import com.smapp.brinme.viewmodel.ChatViewModel
import com.smapp.brinme.viewmodel.LoadRequestsViewModel
import com.smapp.brinme.viewmodel.LoadRidesViewModel
import com.smapp.brinme.viewmodel.InviteViewModel
import com.smapp.brinme.viewmodel.NotificationViewModel
import com.smapp.brinme.viewmodel.RequestViewModel
import com.smapp.brinme.viewmodel.PostRideViewModel
import com.smapp.brinme.viewmodel.RateViewModel
import com.smapp.brinme.viewmodel.RideViewModel
import com.smapp.brinme.viewmodel.SearchLocationViewModel
import com.smapp.brinme.viewmodel.SettingsViewModel
import com.smapp.brinme.viewmodel.UserViewModel

object Routes {
    const val AUTHENTICATION = "authentication"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val RESET_PASSWORD = "reset_password"
    const val MAIN = "main"
    const val SEARCH_RESULTS = "search_results"
    const val REQUESTS = "requests"
    const val UPDATE_PROFILE = "update_profile"
    const val VERIFY_PROFILE = "verify_profile"
    const val INVITE = "invite"
    const val RIDE_MAP = "ride_map"
    const val RIDE_REQUESTS = "ride_requests/{type}"
    const val SETTINGS = "settings"
    const val NOTIFICATIONS = "notifications"
    const val CHAT = "chat"
    const val RATE = "rate"
    const val REVIEWS = "reviews/{userId}"
}

@Composable
fun NavGraph(navController: NavHostController, context: Context) {
    val authModel = AuthModel()
    val userModel = UserModel(AndroidUserStorage(context), AndroidImageUploader())
    val rideModel = RideModel()
    val requestModel = RequestModel()
    val inviteModel = InviteModel()
    val chatModel = ChatModel()

    val authViewModel = AuthViewModel(authModel, userModel, inviteModel)
    val userViewModel = UserViewModel(userModel)
    val postRideViewModel = PostRideViewModel(rideModel, userModel)
    val loadRidesViewModel = LoadRidesViewModel(rideModel, userModel)
    val rideViewModel = RideViewModel(rideModel, userModel)
    val searchLocationModel = SearchLocationModel(context, BuildConfig.TOMTOM_API_KEY)
    val searchLocationViewModel = SearchLocationViewModel(searchLocationModel)
    val loadRequestsViewModel = LoadRequestsViewModel(requestModel, userModel)
    val inviteViewModel = InviteViewModel(inviteModel)
    val notificationViewModel = NotificationViewModel()
    val requestViewModel = RequestViewModel(requestModel, userModel, rideModel)
    val chatViewModel = ChatViewModel(chatModel, userModel)
    val rateViewModel = RateViewModel(userModel, rideModel, requestModel)

    val appSettingsStorage = AndroidAppSettingsStorage.Factory.getInstance(context)
    val settingsViewModel = SettingsViewModel(
        appSettingsStorage,
        AndroidAppInfoProvider(context),
        AndroidLanguageProvider(),
        AndroidLanguageStorage(LocalActivity.current!!),
        AndroidNotificationStorage(context)
    )

    val isLoggedIn = authViewModel.isLoggedIn()
    val isUserNull = userViewModel.getUser() == null
    val startDestination = if (isLoggedIn && !isUserNull) Routes.MAIN else Routes.AUTHENTICATION

    NavHost(navController = navController, startDestination = startDestination) {
        navigation(
            route = Routes.AUTHENTICATION,
            startDestination = Routes.LOGIN
        ) {
            composable(Routes.LOGIN) { LoginScreen(navController, authViewModel) }
            composable(Routes.REGISTER) { RegisterScreen(navController, authViewModel) }
            composable(Routes.RESET_PASSWORD) { ResetPasswordScreen(navController, authViewModel) }
        }

        composable(Routes.MAIN) {
            MainScreen(
                navController,
                authViewModel,
                userViewModel,
                searchLocationViewModel,
                postRideViewModel,
                loadRidesViewModel,
                rideViewModel,
                requestViewModel
            )
        }

        composable(Routes.REQUESTS) { RequestsScreen(navController, loadRequestsViewModel, requestViewModel, rideViewModel) }
        composable(Routes.SEARCH_RESULTS) { SearchResultsScreen(navController, loadRidesViewModel, rideViewModel) }
        composable(Routes.UPDATE_PROFILE) { UpdateProfileScreen(navController, userViewModel) }
        composable(Routes.INVITE) { InviteScreen(inviteViewModel) }
        composable(Routes.VERIFY_PROFILE) { VerificationCentreScreen(userViewModel) }
        composable(Routes.SETTINGS) { SettingsScreen(settingsViewModel) }
        composable(Routes.NOTIFICATIONS) { NotificationsScreen(notificationViewModel) }
        composable(Routes.RIDE_MAP) { RideMapScreen(navController, rideViewModel, requestViewModel, chatViewModel) }
        composable(Routes.CHAT) { ChatScreen(chatViewModel) }
        composable(Routes.RATE) { RateScreen(navController, rideViewModel, requestViewModel, rateViewModel) }
        composable(Routes.REVIEWS, listOf(navArgument("userId") {
                type = NavType.StringType
                nullable = true
            })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId")
            ReviewsScreen(navController, userViewModel, userId)
        }
        composable(Routes.RIDE_REQUESTS, listOf(navArgument("type") { type = NavType.StringType })) {
            backStackEntry ->
            val dataType = backStackEntry.arguments?.getString("type") ?: "all"
            RideRequestsScreen(navController, loadRequestsViewModel, requestViewModel, rideViewModel, chatViewModel, dataType)
        }
    }
}