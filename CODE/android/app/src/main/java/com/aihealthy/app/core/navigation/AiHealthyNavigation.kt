package com.aihealthy.app.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsRun
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * Type-safe Navigation 3 keys covering all 13 AI Healthy screens.
 * No bitmaps or large domain objects are passed via navigation routes.
 */
@Serializable sealed interface AiHealthyRoute : NavKey

@Serializable data object OnboardingRoute : AiHealthyRoute
@Serializable data class AuthRoute(val startInRegister: Boolean = false, val fromSetup: Boolean = false) : AiHealthyRoute
@Serializable data class ProfileSetupRoute(
    val isOnboardingFlow: Boolean = false,
    val enterHomeOnComplete: Boolean = false
) : AiHealthyRoute

// Top-level 4-tab destinations (Profile opens from Home header; Food Scanner is center bottom action)
@Serializable data object HomeRoute : AiHealthyRoute
@Serializable data object NutritionRoute : AiHealthyRoute
@Serializable data object ActivityRoute : AiHealthyRoute
@Serializable data object ProgressRoute : AiHealthyRoute
@Serializable data object ProfileRoute : AiHealthyRoute

// Secondary screens
@Serializable data object FoodScannerRoute : AiHealthyRoute
@Serializable data class FoodConfirmationRoute(val analysisId: String) : AiHealthyRoute
@Serializable data class WorkoutDetailRoute(
    val workoutId: String? = null,
    val exerciseId: String? = null
) : AiHealthyRoute
@Serializable data object HealthJournalRoute : AiHealthyRoute
@Serializable data object AiCoachRoute : AiHealthyRoute
@Serializable data object SettingsRoute : AiHealthyRoute

enum class BottomNavTab(
    val route: AiHealthyRoute,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val slotIndex: Int // 0, 1, [center scan = 2], 3, 4
) {
    HOME(HomeRoute, "Trang chủ", Icons.Rounded.Home, Icons.Outlined.Home, 0),
    NUTRITION(NutritionRoute, "Dinh dưỡng", Icons.Rounded.Restaurant, Icons.Outlined.Restaurant, 1),
    ACTIVITY(ActivityRoute, "Vận động", Icons.AutoMirrored.Rounded.DirectionsRun, Icons.AutoMirrored.Outlined.DirectionsRun, 3),
    PROGRESS(ProgressRoute, "Tiến trình", Icons.AutoMirrored.Rounded.ShowChart, Icons.AutoMirrored.Outlined.ShowChart, 4)
}

/**
 * Multi-back-stack state holder following the Navigation 3 common-ui recipe.
 * Each top-level tab preserves its own navigation history.
 */
class TopLevelBackStack(startKey: AiHealthyRoute) {
    private val topLevelStacks: LinkedHashMap<AiHealthyRoute, SnapshotStateList<AiHealthyRoute>> =
        linkedMapOf(startKey to mutableStateListOf(startKey))

    var topLevelKey by mutableStateOf(startKey)
        private set

    val backStack: SnapshotStateList<AiHealthyRoute> = mutableStateListOf(startKey)

    val currentKey: AiHealthyRoute?
        get() = backStack.lastOrNull()

    fun addTopLevel(key: AiHealthyRoute) {
        if (topLevelStacks[key] == null) {
            topLevelStacks[key] = mutableStateListOf(key)
        } else {
            val existing = topLevelStacks.remove(key) ?: return
            topLevelStacks[key] = existing
        }
        topLevelKey = key
        syncFlattenedStack()
    }

    fun push(key: AiHealthyRoute) {
        topLevelStacks[topLevelKey]?.add(key)
        syncFlattenedStack()
    }

    /**
     * Clears any transient child screens (e.g., FoodScanner / FoodConfirmation) from the
     * current tab stack AND the target tab stack, then navigates cleanly to [key].
     */
    fun popToTopLevel(key: AiHealthyRoute) {
        val currentRoot = topLevelKey
        topLevelStacks[currentRoot]?.let { stack ->
            if (stack.size > 1) {
                val rootOnly = stack.first()
                stack.clear()
                stack.add(rootOnly)
            }
        }
        val existingTarget = topLevelStacks.remove(key)
        if (existingTarget == null) {
            topLevelStacks[key] = mutableStateListOf(key)
        } else {
            val targetRoot = existingTarget.firstOrNull() ?: key
            existingTarget.clear()
            existingTarget.add(targetRoot)
            topLevelStacks[key] = existingTarget
        }
        topLevelKey = key
        syncFlattenedStack()
    }

    fun replaceRoot(key: AiHealthyRoute) {
        topLevelStacks.clear()
        topLevelStacks[key] = mutableStateListOf(key)
        topLevelKey = key
        syncFlattenedStack()
    }

    fun pop(): Boolean {
        val currentStack = topLevelStacks[topLevelKey] ?: return false
        if (currentStack.size > 1) {
            currentStack.removeAt(currentStack.lastIndex)
            syncFlattenedStack()
            return true
        }
        if (topLevelStacks.size > 1) {
            topLevelStacks.remove(topLevelKey)
            topLevelKey = topLevelStacks.keys.last()
            syncFlattenedStack()
            return true
        }
        return false
    }

    private fun syncFlattenedStack() {
        backStack.clear()
        topLevelStacks.values.forEach { stack ->
            backStack.addAll(stack)
        }
    }
}
