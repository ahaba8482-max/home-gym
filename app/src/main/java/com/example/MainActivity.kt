package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.ui.Alignment
import androidx.compose.ui.tooling.preview.Preview
import com.example.domain.model.UserProfile
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.notification.ReminderScheduler
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.screens.WorkoutScreen
import com.example.ui.theme.HomeGymTheme
import com.example.ui.viewmodel.HomeGymViewModel

const val ROUTE_HOME = "home"
const val ROUTE_SCHEDULE = "schedule"
const val ROUTE_WORKOUT = "workout"
const val ROUTE_PROGRESS = "progress"
const val ROUTE_PROFILE = "profile"

private data class NavDestinationItem(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
)

private val navItems =
  listOf(
    NavDestinationItem(
      route = ROUTE_HOME,
      label = "Beranda",
      selectedIcon = Icons.Rounded.Home,
      unselectedIcon = Icons.Outlined.Home,
    ),
    NavDestinationItem(
      route = ROUTE_SCHEDULE,
      label = "Jadwal",
      selectedIcon = Icons.Rounded.CalendarMonth,
      unselectedIcon = Icons.Outlined.CalendarMonth,
    ),
    NavDestinationItem(
      route = ROUTE_WORKOUT,
      label = "Latihan",
      selectedIcon = Icons.Rounded.FitnessCenter,
      unselectedIcon = Icons.Outlined.FitnessCenter,
    ),
    NavDestinationItem(
      route = ROUTE_PROGRESS,
      label = "Progres",
      selectedIcon = Icons.Rounded.BarChart,
      unselectedIcon = Icons.Outlined.BarChart,
    ),
    NavDestinationItem(
      route = ROUTE_PROFILE,
      label = "Profil",
      selectedIcon = Icons.Rounded.Person,
      unselectedIcon = Icons.Outlined.Person,
    ),
  )

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    ReminderScheduler.createNotificationChannel(this)
    enableEdgeToEdge()
    setContent {
      HomeGymTheme {
        HomeGymRoot()
      }
    }
  }
}

@Composable
fun HomeGymRoot(viewModel: HomeGymViewModel = viewModel()) {
  val profileState by viewModel.userProfile.collectAsStateWithLifecycle()
  val reminderSettings by viewModel.reminderSettings.collectAsStateWithLifecycle()
  val exercises by viewModel.recommendedExercises.collectAsStateWithLifecycle()
  val activeWorkoutExercises by viewModel.activeWorkoutExercises.collectAsStateWithLifecycle()
  val bodyAnalysis by viewModel.bodyAnalysis.collectAsStateWithLifecycle()
  val weeklySchedule by viewModel.weeklySchedule.collectAsStateWithLifecycle()
  val workoutState by viewModel.workoutState.collectAsStateWithLifecycle()
  val workoutLogs by viewModel.workoutLogs.collectAsStateWithLifecycle()
  val weeklyProgress by viewModel.weeklyProgress.collectAsStateWithLifecycle()

  val profile = profileState
  if (profile == null) {
    Surface(modifier = Modifier.fillMaxSize()) {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
      }
    }
    return
  }

  if (!profile.isOnboarded) {
    OnboardingScreen(
      initialProfile = profile,
      onComplete = { updated -> viewModel.saveUserProfile(updated) },
    )
    return
  }

  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_HOME

  val navigateToTab: (String) -> Unit = { route ->
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavigationRail = maxWidth >= 600.dp

    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      bottomBar = {
        if (!useNavigationRail) {
          NavigationBar {
            navItems.forEach { item ->
              val selected = currentRoute == item.route
              NavigationBarItem(
                selected = selected,
                onClick = { navigateToTab(item.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = item.label,
                  )
                },
                label = { Text(item.label) },
                modifier = Modifier.testTag("nav_${item.route}"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useNavigationRail) {
          NavigationRail {
            navItems.forEach { item ->
              val selected = currentRoute == item.route
              NavigationRailItem(
                selected = selected,
                onClick = { navigateToTab(item.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = item.label,
                  )
                },
                label = { Text(item.label) },
                modifier = Modifier.testTag("rail_${item.route}"),
              )
            }
          }
        }

        NavHost(
          navController = navController,
          startDestination = ROUTE_HOME,
          modifier = Modifier.weight(1f).fillMaxSize(),
        ) {
          composable(ROUTE_HOME) {
            HomeScreen(
              profile = profile,
              bodyAnalysis = bodyAnalysis,
              exercises = exercises,
              weeklyProgress = weeklyProgress,
              onSelectLocation = viewModel::updateLocation,
              onSelectMuscle = viewModel::updateTargetMuscle,
              onSelectLevel = viewModel::updateLevel,
              onOpenSchedule = { navigateToTab(ROUTE_SCHEDULE) },
              onStartWorkout = {
                viewModel.startWorkoutSession()
                navigateToTab(ROUTE_WORKOUT)
              },
            )
          }

          composable(ROUTE_SCHEDULE) {
            ScheduleScreen(
              profile = profile,
              schedule = weeklySchedule,
              onSelectDaysPerWeek = viewModel::updateWeeklyTargetDays,
              onSelectLocation = viewModel::updateLocation,
              onSelectLevel = viewModel::updateLevel,
              onSelectRestSeconds = viewModel::updateRestTimerSeconds,
              onStartDayWorkout = { dayPlan ->
                viewModel.startScheduledDayWorkout(dayPlan)
                navigateToTab(ROUTE_WORKOUT)
              },
            )
          }

          composable(ROUTE_WORKOUT) {
            WorkoutScreen(
              profile = profile,
              exercises = activeWorkoutExercises,
              state = workoutState,
              onStartWorkout = viewModel::startWorkoutSession,
              onTogglePhaseTimer = viewModel::togglePhaseTimer,
              onSkipWarmup = viewModel::skipWarmupToExercises,
              onCompleteWarmup = viewModel::completeWarmupToExercises,
              onCompleteOneSet = viewModel::completeOneSet,
              onDecrementSet = viewModel::decrementSet,
              onStartRestTimer = viewModel::startRestTimer,
              onAdjustRestTimer = viewModel::adjustRestTimer,
              onSkipRestTimer = viewModel::skipRestTimer,
              onSelectRestDuration = viewModel::updateRestTimerSeconds,
              onProceedToCooldown = viewModel::proceedToCooldown,
              onFinishWorkout = viewModel::finishWorkoutAfterCooldown,
              onStopDueToPain = viewModel::stopWorkoutDueToPain,
              onResetToIdle = viewModel::resetWorkoutToIdle,
              onSaveManualLog = viewModel::saveManualWorkoutLog,
            )
          }

          composable(ROUTE_PROGRESS) {
            ProgressScreen(
              weeklyProgress = weeklyProgress,
              logs = workoutLogs,
              onDeleteLog = viewModel::deleteWorkoutLog,
            )
          }

          composable(ROUTE_PROFILE) {
            ProfileSettingsScreen(
              profile = profile,
              reminderSettings = reminderSettings,
              onSaveProfile = viewModel::saveUserProfile,
              onUpdateReminder = viewModel::updateReminder,
              onSendTestNotification = viewModel::sendTestNotification,
            )
          }
        }
      }
    }
  }
}

@Preview(showBackground = true)
@Composable
fun HomeGymOnboardingPreview() {
  HomeGymTheme {
    OnboardingScreen(initialProfile = UserProfile(), onComplete = {})
  }
}
