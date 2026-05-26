package com.cdsar.alarmclock.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.cdsar.alarmclock.OnboardingStore
import com.cdsar.alarmclock.ui.creategroup.CreateGroupScreen
import com.cdsar.alarmclock.ui.creategroup.CreateSingleAlarmScreen
import com.cdsar.alarmclock.ui.editgroup.EditGroupScreen
import com.cdsar.alarmclock.ui.groupdetail.GroupDetailScreen
import com.cdsar.alarmclock.ui.grouplist.GroupListScreen
import com.cdsar.alarmclock.ui.onboarding.OnboardingScreen
import com.cdsar.alarmclock.ui.settings.SettingsScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class AppViewModel @Inject constructor(
    onboardingStore: OnboardingStore,
) : ViewModel() {
    val onboardingComplete: StateFlow<Boolean?> = onboardingStore.isOnboardingComplete
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initialValue = null)
}

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    appViewModel: AppViewModel = hiltViewModel(),
) {
    val onboardingComplete by appViewModel.onboardingComplete.collectAsStateWithLifecycle()

    val complete = onboardingComplete ?: return

    NavHost(
        navController    = navController,
        startDestination = if (complete) Screen.GroupList.route else Screen.Onboarding.route,
        modifier         = modifier,
    ) {
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onComplete = {
                    navController.navigate(Screen.GroupList.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                },
            )
        }
        composable(Screen.GroupList.route) {
            GroupListScreen(
                onCreateGroup        = { navController.navigate(Screen.CreateGroup.route) },
                onCreateSingleAlarm  = { navController.navigate(Screen.CreateSingleAlarm.route) },
                onGroupClick         = { groupId -> navController.navigate(Screen.GroupDetail.withId(groupId)) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
            )
        }
        composable(Screen.CreateSingleAlarm.route) {
            CreateSingleAlarmScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable(Screen.CreateGroup.route) {
            CreateGroupScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable(
            route     = Screen.GroupDetail.route,
            arguments = listOf(navArgument(ARG_GROUP_ID) { type = NavType.LongType }),
        ) {
            GroupDetailScreen(
                onNavigateBack = { navController.popBackStack() },
                onEditGroup    = { groupId -> navController.navigate(Screen.EditGroup.withId(groupId)) },
            )
        }
        composable(
            route     = Screen.EditGroup.route,
            arguments = listOf(navArgument(ARG_GROUP_ID) { type = NavType.LongType }),
        ) {
            EditGroupScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable(Screen.Settings.route) {
            SettingsScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}
