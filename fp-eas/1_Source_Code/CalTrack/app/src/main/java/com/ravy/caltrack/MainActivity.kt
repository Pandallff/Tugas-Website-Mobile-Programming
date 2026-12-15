
package com.ravy.caltrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel

import com.ravy.caltrack.core.AppContainer
import com.ravy.caltrack.ui.theme.CalTrackTheme

import com.ravy.caltrack.presentation.dashboard.DashboardScreen
import com.ravy.caltrack.presentation.dashboard.DashboardViewModel
import com.ravy.caltrack.presentation.dashboard.DashboardViewModelFactory

import com.ravy.caltrack.presentation.diary.FoodDiaryScreen
import com.ravy.caltrack.presentation.diary.FoodDiaryViewModel
import com.ravy.caltrack.presentation.diary.FoodDiaryViewModelFactory

import com.ravy.caltrack.presentation.food.AddFoodScreen
import com.ravy.caltrack.presentation.food.FoodViewModel
import com.ravy.caltrack.presentation.food.FoodViewModelFactory

import com.ravy.caltrack.presentation.onboarding.OnboardingScreen
import com.ravy.caltrack.presentation.onboarding.OnboardingViewModel
import com.ravy.caltrack.presentation.onboarding.OnboardingViewModelFactory

import com.ravy.caltrack.presentation.statistics.StatisticsScreen
import com.ravy.caltrack.presentation.statistics.StatisticsViewModel
import com.ravy.caltrack.presentation.statistics.StatisticsViewModelFactory

import com.ravy.caltrack.presentation.profile.ProfileScreen
import com.ravy.caltrack.presentation.profile.ProfileViewModel
import com.ravy.caltrack.presentation.profile.ProfileViewModelFactory

import kotlinx.coroutines.launch

private enum class AppScreen {
    DASHBOARD,
    FOOD_DIARY,
    ADD_FOOD,
    STATISTICS,
    PROFILE
}

class MainActivity : ComponentActivity() {

    private val appContainer by lazy {
        AppContainer(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            CalTrackTheme {

                var profile by remember {
                    mutableStateOf<com.ravy.caltrack.data.local.entity.UserProfileEntity?>(null)
                }

                var isCheckingProfile by remember {
                    mutableStateOf(true)
                }

                var currentScreen by remember {
                    mutableStateOf(AppScreen.DASHBOARD)
                }

                val scope = rememberCoroutineScope()

                LaunchedEffect(Unit) {
                    profile = appContainer.userProfileRepository.getProfileOnce()
                    isCheckingProfile = false
                }

                BackHandler(
                    enabled = !isCheckingProfile &&
                            profile != null &&
                            currentScreen != AppScreen.DASHBOARD
                ) {
                    currentScreen = AppScreen.DASHBOARD
                }

                when {
                    isCheckingProfile -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    profile == null -> {
                        val onboardingViewModel: OnboardingViewModel = viewModel(
                            factory = OnboardingViewModelFactory(appContainer)
                        )

                        OnboardingScreen(
                            viewModel = onboardingViewModel,
                            onCompleted = {
                                scope.launch {
                                    profile = appContainer.userProfileRepository.getProfileOnce()
                                    currentScreen = AppScreen.DASHBOARD
                                }
                            }
                        )
                    }

                    else -> {
                        val profileId = profile!!.id

                        Scaffold(
                            bottomBar = {
                                if (
                                    currentScreen == AppScreen.DASHBOARD ||
                                    currentScreen == AppScreen.FOOD_DIARY ||
                                    currentScreen == AppScreen.STATISTICS ||
                                    currentScreen == AppScreen.PROFILE
                                ) {
                                    NavigationBar {

                                        NavigationBarItem(
                                            selected = currentScreen == AppScreen.DASHBOARD,
                                            onClick = {
                                                currentScreen = AppScreen.DASHBOARD
                                            },
                                            icon = {
                                                Text("🏠")
                                            },
                                            label = {
                                                Text("Home")
                                            }
                                        )

                                        NavigationBarItem(
                                            selected = currentScreen == AppScreen.FOOD_DIARY,
                                            onClick = {
                                                currentScreen = AppScreen.FOOD_DIARY
                                            },
                                            icon = {
                                                Text("📖")
                                            },
                                            label = {
                                                Text("Diary")
                                            }
                                        )

                                        NavigationBarItem(
                                            selected = currentScreen == AppScreen.STATISTICS,
                                            onClick = {
                                                currentScreen = AppScreen.STATISTICS
                                            },
                                            icon = {
                                                Text("📊")
                                            },
                                            label = {
                                                Text("Statistik")
                                            }
                                        )

                                        NavigationBarItem(
                                            selected = currentScreen == AppScreen.PROFILE,
                                            onClick = {
                                                currentScreen = AppScreen.PROFILE
                                            },
                                            icon = {
                                                Text("👤")
                                            },
                                            label = {
                                                Text("Profil")
                                            }
                                        )
                                    }
                                }
                            }
                        ) { innerPadding ->

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                when (currentScreen) {

                                    AppScreen.DASHBOARD -> {
                                        val dashboardViewModel: DashboardViewModel =
                                            viewModel(
                                                factory = DashboardViewModelFactory(
                                                    appContainer
                                                )
                                            )

                                        DashboardScreen(
                                            viewModel = dashboardViewModel,
                                            onAddFood = {
                                                currentScreen = AppScreen.ADD_FOOD
                                            },
                                            onOpenDiary = {
                                                currentScreen = AppScreen.FOOD_DIARY
                                            },
                                            onOpenStatistics = {
                                                currentScreen = AppScreen.STATISTICS
                                            },
                                            onOpenProfile = {
                                                currentScreen = AppScreen.PROFILE
                                            }
                                        )
                                    }

                                    AppScreen.FOOD_DIARY -> {
                                        val diaryViewModel: FoodDiaryViewModel =
                                            viewModel(
                                                key = "food_diary_$profileId",
                                                factory = FoodDiaryViewModelFactory(
                                                    appContainer,
                                                    profileId
                                                )
                                            )

                                        FoodDiaryScreen(
                                            viewModel = diaryViewModel,
                                            onBack = {
                                                currentScreen = AppScreen.DASHBOARD
                                            }
                                        )
                                    }

                                    AppScreen.ADD_FOOD -> {
                                        val foodViewModel: FoodViewModel =
                                            viewModel(
                                                key = "food_view_model",
                                                factory = FoodViewModelFactory(
                                                    appContainer
                                                )
                                            )

                                        AddFoodScreen(
                                            viewModel = foodViewModel,
                                            profileId = profileId,
                                            onBack = {
                                                currentScreen = AppScreen.DASHBOARD
                                            }
                                        )
                                    }

                                    AppScreen.STATISTICS -> {
                                        val statisticsViewModel: StatisticsViewModel =
                                            viewModel(
                                                key = "statistics_$profileId",
                                                factory = StatisticsViewModelFactory(
                                                    appContainer,
                                                    profileId
                                                )
                                            )

                                        StatisticsScreen(
                                            viewModel = statisticsViewModel,
                                            onBack = {
                                                currentScreen = AppScreen.DASHBOARD
                                            }
                                        )
                                    }

                                    AppScreen.PROFILE -> {
                                        val profileViewModel: ProfileViewModel =
                                            viewModel(
                                                key = "profile_$profileId",
                                                factory = ProfileViewModelFactory(
                                                    appContainer
                                                )
                                            )

                                        ProfileScreen(
                                            viewModel = profileViewModel,
                                            onBack = {
                                                currentScreen = AppScreen.DASHBOARD
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
