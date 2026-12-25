package com.aihealthy.app

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.metadata
import androidx.navigation3.ui.NavDisplay
import com.aihealthy.app.core.components.AiHealthyBottomBar
import com.aihealthy.app.core.components.ConfirmDialog
import com.aihealthy.app.core.components.FloatingAiCoachButton
import com.aihealthy.app.core.design.colors.AiHealthyColors
import com.aihealthy.app.core.design.motion.AiHealthyMotion
import com.aihealthy.app.core.utils.AppPreferences
import com.aihealthy.app.core.navigation.ActivityRoute
import com.aihealthy.app.core.navigation.AiCoachRoute
import com.aihealthy.app.core.navigation.AuthRoute
import com.aihealthy.app.core.navigation.BottomNavTab
import com.aihealthy.app.core.navigation.FoodConfirmationRoute
import com.aihealthy.app.core.navigation.FoodScannerRoute
import com.aihealthy.app.core.navigation.HealthJournalRoute
import com.aihealthy.app.core.navigation.HomeRoute
import com.aihealthy.app.core.navigation.NutritionRoute
import com.aihealthy.app.core.navigation.OnboardingRoute
import com.aihealthy.app.core.navigation.ProfileRoute
import com.aihealthy.app.core.navigation.ProfileSetupRoute
import com.aihealthy.app.core.navigation.ProgressRoute
import com.aihealthy.app.core.navigation.SettingsRoute
import com.aihealthy.app.core.navigation.TopLevelBackStack
import com.aihealthy.app.core.navigation.WorkoutDetailRoute
import com.aihealthy.app.data.demo.DemoUiDataSource
import com.aihealthy.app.domain.model.AiConversationSummary
import com.aihealthy.app.domain.model.CatalogFoodItem
import com.aihealthy.app.domain.model.ChatMessage
import com.aihealthy.app.domain.model.DetectedFoodDraft
import com.aihealthy.app.domain.model.FoodItem
import com.aihealthy.app.domain.model.JournalEntry
import com.aihealthy.app.domain.model.JournalEntryType
import com.aihealthy.app.domain.model.MacroNutrients
import com.aihealthy.app.domain.model.MealType
import com.aihealthy.app.domain.model.WeightRecord
import com.aihealthy.app.domain.model.WorkoutLog
import com.aihealthy.app.domain.usecase.EnergyCalculations
import com.aihealthy.app.domain.usecase.ValidationRules
import com.aihealthy.app.feature.activity.ActivityScreen
import com.aihealthy.app.feature.activity.ActivityUiState
import com.aihealthy.app.feature.aicoach.AiCoachScreen
import com.aihealthy.app.feature.auth.AuthScreen
import com.aihealthy.app.feature.dashboard.HomeScreen
import com.aihealthy.app.feature.dashboard.HomeUiState
import com.aihealthy.app.feature.foodconfirmation.FoodConfirmationScreen
import com.aihealthy.app.feature.foodconfirmation.FoodDraftEditorSheet
import com.aihealthy.app.feature.foodscanner.FoodScannerPhase
import com.aihealthy.app.feature.foodscanner.FoodScannerScreen
import com.aihealthy.app.feature.journal.HealthJournalScreen
import com.aihealthy.app.feature.nutrition.NutritionScreen
import com.aihealthy.app.feature.nutrition.NutritionUiState
import com.aihealthy.app.feature.onboarding.OnboardingScreen
import com.aihealthy.app.feature.profile.ProfileScreen
import com.aihealthy.app.feature.profile.ProfileSetupScreen
import com.aihealthy.app.feature.progress.ProgressScreen
import com.aihealthy.app.feature.workout.WorkoutDetailScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.roundToInt

/**
 * Interactive UI-first app shell wired to DemoUiDataSource so every screen and user flow
 * can be inspected before connecting /api/v1 repositories and ViewModels.
 */
@Composable
fun AiHealthyApp() {
    val context = LocalContext.current
    val appPrefs = remember(context) { AppPreferences(context) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val startRoute = remember(appPrefs) {
        if (appPrefs.hasCompletedOnboarding) {
            AuthRoute(startInRegister = false, fromSetup = false)
        } else {
            OnboardingRoute
        }
    }
    val backStack = remember { TopLevelBackStack(startRoute) }

    // Isolated UI-preview state
    var profile by remember { mutableStateOf(DemoUiDataSource.sampleProfile) }
    var pendingOnboardingProfile by remember { mutableStateOf<com.aihealthy.app.domain.model.UserProfile?>(null) }
    val meals = remember { mutableStateListOf(*DemoUiDataSource.sampleMeals.toTypedArray()) }
    val workouts = remember { mutableStateListOf(*DemoUiDataSource.sampleWorkouts.toTypedArray()) }
    val weightHistory = remember { mutableStateListOf(*DemoUiDataSource.sampleWeightHistory.toTypedArray()) }
    val foodCatalog = remember { mutableStateListOf(*DemoUiDataSource.sampleFoodCatalog.toTypedArray()) }
    val conversations = remember { mutableStateListOf(*DemoUiDataSource.sampleConversations.toTypedArray()) }
    var activeConversationId by remember { mutableStateOf(DemoUiDataSource.sampleConversations.firstOrNull()?.id.orEmpty()) }
    var dailyInsightText by remember { mutableStateOf<String?>(null) }
    var isGeneratingInsight by remember { mutableStateOf(false) }
    val drafts = remember { mutableStateListOf(*DemoUiDataSource.sampleDetectedDrafts.toTypedArray()) }
    var draftMealType by remember { mutableStateOf(MealType.LUNCH) }
    var pendingPhotoUri by rememberSaveable { mutableStateOf<String?>(null) }
    var showAiConsentDialog by remember { mutableStateOf(false) }
    var editingJournalFood by remember { mutableStateOf<Pair<MealType, FoodItem>?>(null) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var scannerPhase by remember {
        mutableStateOf<FoodScannerPhase>(
            if (hasCameraPermission) FoodScannerPhase.Ready else FoodScannerPhase.PermissionDenied
        )
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        scannerPhase = if (granted) FoodScannerPhase.Ready else FoodScannerPhase.PermissionDenied
    }

    fun cleanupTempPhoto(uriString: String?) {
        if (uriString.isNullOrBlank()) return
        runCatching {
            val uri = Uri.parse(uriString)
            if (uri.scheme == "file") {
                val file = File(uri.path ?: return@runCatching)
                if (file.parentFile == context.cacheDir && file.name.startsWith("food_scan_")) {
                    file.delete()
                }
            }
        }
    }

    fun handleCapturedOrPickedPhoto(uri: Uri) {
        val uriText = uri.toString()
        pendingPhotoUri = uriText
        scannerPhase = FoodScannerPhase.Analyzing(
            progressLabel = "Đang mô phỏng phân tích AI (UI demo)...",
            photoUri = uriText
        )
        scope.launch {
            delay(1000)
            drafts.clear()
            drafts.addAll(DemoUiDataSource.sampleDetectedDrafts)
            scannerPhase = if (hasCameraPermission) FoodScannerPhase.Ready else FoodScannerPhase.PermissionDenied
            backStack.push(FoodConfirmationRoute("demo-scan"))
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            handleCapturedOrPickedPhoto(uri)
        }
    }

    val currentKey = backStack.currentKey
    val showBottomBar = currentKey in BottomNavTab.entries.map { it.route }

    val bmr = EnergyCalculations.calculateBmr(profile.currentWeightKg, profile.heightCm, profile.age, profile.sex)
    val computedBaseTdee = EnergyCalculations.calculateBaseTdee(bmr, profile.activityLevel)
    val totalIntakeKcal = meals.sumOf { it.totalKcal }
    val totalMacros = meals.flatMap { it.items }.fold(MacroNutrients.Zero) { acc, item -> acc + item.macros }
    val totalExerciseBurn = workouts.sumOf { it.estimatedBurnKcal }
    val energySnapshot = DemoUiDataSource.sampleEnergySnapshot.copy(
        baseTdeeKcal = computedBaseTdee,
        intakeKcal = totalIntakeKcal,
        exerciseBurnKcal = totalExerciseBurn,
        eatBackRatio = profile.eatBackRatio,
        floorMode = profile.calorieFloorMode,
        minCalorieFloorKcal = profile.minCalorieFloorKcal,
        goalDeltaKcal = profile.goal.defaultDeltaKcal
    )
    val energySummary = EnergyCalculations.evaluateDailyEnergy(energySnapshot)

    fun openFoodScanner() {
        if (!profile.aiImageConsentGranted) {
            showAiConsentDialog = true
            return
        }
        scannerPhase = if (hasCameraPermission) FoodScannerPhase.Ready else FoodScannerPhase.PermissionDenied
        backStack.push(FoodScannerRoute)
    }

    fun showNotice(message: String) {
        scope.launch { snackbarHostState.showSnackbar(message) }
    }

    /**
     * Logs out cleanly: keeps device-level `hasCompletedOnboarding = true` so users return
     * straight to Login (never repeating the intro carousel), while clearing all transient
     * user-specific drafts/temp photos from memory.
     */
    fun performLogout() {
        appPrefs.hasCompletedOnboarding = true
        cleanupTempPhoto(pendingPhotoUri)
        pendingPhotoUri = null
        pendingOnboardingProfile = null
        drafts.clear()
        backStack.replaceRoot(AuthRoute(startInRegister = false, fromSetup = false))
    }

    fun performDeleteAccount() {
        cleanupTempPhoto(pendingPhotoUri)
        pendingPhotoUri = null
        pendingOnboardingProfile = null
        drafts.clear()
        meals.clear()
        workouts.clear()
        weightHistory.clear()
        conversations.clear()
        activeConversationId = ""
        dailyInsightText = null
        profile = DemoUiDataSource.sampleProfile
        appPrefs.hasCompletedOnboarding = false
        showNotice("Đã mô phỏng xóa tài khoản & dữ liệu (bản UI preview)")
        backStack.replaceRoot(OnboardingRoute)
    }

    fun generateDailyInsight() {
        if (isGeneratingInsight) return
        isGeneratingInsight = true
        scope.launch {
            delay(650)
            val proteinPct = if (DemoUiDataSource.sampleTargetMacros.proteinG > 0.0) {
                (totalMacros.proteinG / DemoUiDataSource.sampleTargetMacros.proteinG * 100).roundToInt()
            } else 0
            dailyInsightText = "Bạn đang ở mức ${totalIntakeKcal}/${energySummary.effectiveCalorieTargetKcal} kcal (ước tính). Đạm đạt khoảng $proteinPct% mục tiêu và đã ghi nhận ${workouts.size} buổi tập (${totalExerciseBurn} kcal Net MET). Đây là tóm tắt tham khảo từ dữ liệu đã lưu."
            isGeneratingInsight = false
            showNotice("Đã tạo nhận xét hằng ngày từ dữ liệu đã ghi")
        }
    }

    fun addCustomFoodToCatalog(item: CatalogFoodItem) {
        foodCatalog.add(0, item)
        showNotice("Đã thêm \"${item.name}\" vào danh mục cá nhân")
    }

    fun deleteCustomFoodFromCatalog(item: CatalogFoodItem) {
        foodCatalog.removeAll { it.id == item.id }
        showNotice("Đã xóa \"${item.name}\" khỏi danh mục cá nhân")
    }

    if (showAiConsentDialog) {
        ConfirmDialog(
            title = "Chưa bật đồng ý xử lý ảnh AI",
            message = "Theo chính sách quyền riêng tư (NFR-018), tính năng Quét ảnh AI cần bạn đồng ý gửi ảnh món ăn tới dịch vụ AI để nhận diện. Ảnh tạm tự xóa sau 24 giờ nếu không xác nhận.",
            confirmLabel = "Đồng ý & Quét ảnh",
            dismissLabel = "Nhập thủ công",
            onConfirm = {
                profile = profile.copy(aiImageConsentGranted = true)
                showAiConsentDialog = false
                scannerPhase = if (hasCameraPermission) FoodScannerPhase.Ready else FoodScannerPhase.PermissionDenied
                backStack.push(FoodScannerRoute)
            },
            onDismiss = {
                showAiConsentDialog = false
                backStack.popToTopLevel(NutritionRoute)
            }
        )
    }

    editingJournalFood?.let { (targetMeal, originalItem) ->
        FoodDraftEditorSheet(
            initialDraft = originalItem.toDraft(foodCatalog),
            onDismiss = { editingJournalFood = null },
            onSave = { updatedDraft ->
                val mealIdx = meals.indexOfFirst { it.type == targetMeal }
                if (mealIdx >= 0) {
                    val updatedItem = FoodItem.fromDraft(
                        draft = updatedDraft,
                        id = originalItem.id,
                        isAiEstimated = !updatedDraft.isManuallyEdited
                    )
                    meals[mealIdx] = meals[mealIdx].copy(
                        items = meals[mealIdx].items.map { if (it.id == originalItem.id) updatedItem else it }
                    )
                    showNotice("Đã cập nhật ${updatedItem.name}")
                }
                editingJournalFood = null
            }
        )
    }

    BackHandler(enabled = backStack.backStack.size > 1) {
        backStack.pop()
    }

    Scaffold(
        containerColor = AiHealthyColors.Background,
        contentWindowInsets = WindowInsets(0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = if (showBottomBar) {
                    Modifier.navigationBarsPadding().padding(bottom = 92.dp)
                } else {
                    Modifier.navigationBarsPadding()
                }
            )
        }
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            NavDisplay(
                backStack = backStack.backStack,
                onBack = { backStack.pop() },
                transitionSpec = {
                    AiHealthyMotion.forwardTransition(
                        initialKey = initialState.entries.lastOrNull()?.contentKey,
                        targetKey = targetState.entries.lastOrNull()?.contentKey
                    )
                },
                popTransitionSpec = {
                    AiHealthyMotion.popBackward()
                },
                predictivePopTransitionSpec = {
                    AiHealthyMotion.popBackward()
                },
                entryProvider = entryProvider {
                    entry<OnboardingRoute> {
                        OnboardingScreen(
                            onGetStarted = {
                                appPrefs.hasCompletedOnboarding = true
                                backStack.push(ProfileSetupRoute(isOnboardingFlow = true))
                            },
                            onSignIn = {
                                appPrefs.hasCompletedOnboarding = true
                                backStack.push(AuthRoute(startInRegister = false, fromSetup = false))
                            },
                            onSkip = {
                                appPrefs.hasCompletedOnboarding = true
                                backStack.replaceRoot(HomeRoute)
                            }
                        )
                    }
                    entry<AuthRoute> { key ->
                        val draft = pendingOnboardingProfile
                        val note = if (key.fromSetup && draft != null) {
                            val draftBmr = EnergyCalculations.calculateBmr(draft.currentWeightKg, draft.heightCm, draft.age, draft.sex)
                            val draftBaseTdee = EnergyCalculations.calculateBaseTdee(draftBmr, draft.activityLevel)
                            val draftTarget = draftBaseTdee + draft.goal.defaultDeltaKcal
                            "Hồ sơ của ${draft.fullName} (~$draftTarget kcal/ngày ước tính) đã sẵn sàng. Đăng ký để lưu và bắt đầu!"
                        } else null
                        AuthScreen(
                            initialRegisterMode = key.startInRegister,
                            prefilledName = if (key.fromSetup) draft?.fullName.orEmpty() else "",
                            setupSummaryNote = note,
                            onSubmitSuccess = { isRegister ->
                                appPrefs.hasCompletedOnboarding = true
                                if (key.fromSetup && draft != null) {
                                    profile = draft
                                    pendingOnboardingProfile = null
                                    showNotice("Chào mừng ${profile.fullName} đến với AI Healthy!")
                                    backStack.replaceRoot(HomeRoute)
                                } else if (isRegister) {
                                    // New user registering directly from Login screen still completes profile setup
                                    backStack.push(ProfileSetupRoute(isOnboardingFlow = false, enterHomeOnComplete = true))
                                } else {
                                    showNotice("Chào mừng ${profile.fullName} quay trở lại!")
                                    backStack.replaceRoot(HomeRoute)
                                }
                            }
                        )
                    }
                    entry<ProfileSetupRoute> { key ->
                        ProfileSetupScreen(
                            isOnboardingFlow = key.isOnboardingFlow,
                            initialProfile = if (key.isOnboardingFlow) (pendingOnboardingProfile ?: profile) else profile,
                            onBack = { backStack.pop() },
                            onCompleted = { updatedProfile ->
                                when {
                                    key.isOnboardingFlow -> {
                                        appPrefs.hasCompletedOnboarding = true
                                        pendingOnboardingProfile = updatedProfile
                                        backStack.push(AuthRoute(startInRegister = true, fromSetup = true))
                                    }
                                    key.enterHomeOnComplete -> {
                                        appPrefs.hasCompletedOnboarding = true
                                        profile = updatedProfile
                                        showNotice("Chào mừng ${profile.fullName} đến với AI Healthy!")
                                        backStack.replaceRoot(HomeRoute)
                                    }
                                    else -> {
                                        profile = updatedProfile
                                        showNotice("Đã cập nhật hồ sơ & tính lại TDEE nền")
                                        backStack.pop()
                                    }
                                }
                            }
                        )
                    }
                    entry<HomeRoute> {
                        HomeScreen(
                            state = HomeUiState(
                                userName = profile.fullName,
                                dateLabel = energySnapshot.dateLabel,
                                energySnapshot = energySnapshot,
                                currentMacros = totalMacros,
                                targetMacros = DemoUiDataSource.sampleTargetMacros,
                                meals = meals,
                                workouts = workouts,
                                dailyInsight = dailyInsightText,
                                isGeneratingInsight = isGeneratingInsight
                            ),
                            onAddMeal = { backStack.addTopLevel(NutritionRoute) },
                            onLogWorkout = {
                                backStack.push(WorkoutDetailRoute())
                            },
                            onAskAi = { backStack.push(AiCoachRoute) },
                            onGenerateInsight = ::generateDailyInsight,
                            onOpenJournal = { backStack.push(HealthJournalRoute) },
                            onOpenProfile = { backStack.push(ProfileRoute) },
                            onOpenNutrition = { backStack.addTopLevel(NutritionRoute) },
                            onOpenActivity = { backStack.addTopLevel(ActivityRoute) },
                            onRetry = {}
                        )
                    }
                    entry<NutritionRoute> {
                        NutritionScreen(
                            state = NutritionUiState(
                                dateLabel = energySnapshot.dateLabel,
                                totalIntakeKcal = totalIntakeKcal,
                                targetKcal = energySummary.effectiveCalorieTargetKcal,
                                currentMacros = totalMacros,
                                targetMacros = DemoUiDataSource.sampleTargetMacros,
                                mealGroups = meals,
                                foodCatalog = foodCatalog
                            ),
                            onPreviousDay = { showNotice("Đang ở bản xem trước UI (chưa nối dữ liệu ngày trước)") },
                            onNextDay = {},
                            onScanFood = ::openFoodScanner,
                            onAddFoodToMeal = { mealType, foodItem ->
                                val idx = meals.indexOfFirst { it.type == mealType }
                                if (idx >= 0) {
                                    meals[idx] = meals[idx].copy(items = meals[idx].items + foodItem)
                                    showNotice("Đã thêm ${foodItem.name} vào ${mealType.label}")
                                }
                            },
                            onUpdateFoodInMeal = { mealType, updatedItem ->
                                val idx = meals.indexOfFirst { it.type == mealType }
                                if (idx >= 0) {
                                    meals[idx] = meals[idx].copy(
                                        items = meals[idx].items.map {
                                            if (it.id == updatedItem.id) updatedItem else it
                                        }
                                    )
                                    showNotice("Đã cập nhật ${updatedItem.name}")
                                }
                            },
                            onCreateCustomFood = ::addCustomFoodToCatalog,
                            onDeleteCustomFood = ::deleteCustomFoodFromCatalog,
                            onConfirmDeleteFood = { mealType, item ->
                                val idx = meals.indexOfFirst { it.type == mealType }
                                if (idx >= 0) {
                                    meals[idx] = meals[idx].copy(items = meals[idx].items.filterNot { it.id == item.id })
                                    showNotice("Đã xóa ${item.name}")
                                }
                            }
                        )
                    }
                    entry<FoodScannerRoute>(
                        metadata = metadata {
                            put(NavDisplay.TransitionKey) { AiHealthyMotion.modalUpEnter() }
                            put(NavDisplay.PopTransitionKey) { AiHealthyMotion.modalDownExit() }
                            put(NavDisplay.PredictivePopTransitionKey) { AiHealthyMotion.modalDownExit() }
                        }
                    ) {
                        FoodScannerScreen(
                            phase = scannerPhase,
                            onClose = { backStack.pop() },
                            onPhotoCaptured = ::handleCapturedOrPickedPhoto,
                            onPickFromGallery = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onRequestPermission = {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            },
                            onOpenManualEntry = {
                                backStack.popToTopLevel(NutritionRoute)
                            },
                            onCameraError = { msg ->
                                scannerPhase = FoodScannerPhase.Error(msg)
                            },
                            onRetry = {
                                scannerPhase = if (hasCameraPermission) FoodScannerPhase.Ready else FoodScannerPhase.PermissionDenied
                            }
                        )
                    }
                    entry<FoodConfirmationRoute> {
                        FoodConfirmationScreen(
                            draftItems = drafts,
                            selectedMealType = draftMealType,
                            isSaving = false,
                            photoUri = pendingPhotoUri,
                            foodCatalog = foodCatalog,
                            onCreateCustomFood = ::addCustomFoodToCatalog,
                            onDeleteCustomFood = ::deleteCustomFoodFromCatalog,
                            onSelectMealType = { draftMealType = it },
                            onAdjustPortion = { id, stepUp ->
                                val idx = drafts.indexOfFirst { it.id == id }
                                if (idx >= 0) {
                                    val item = drafts[idx]
                                    val unit = item.activeUnit
                                    drafts[idx] = if (unit != null) {
                                        val nextQty = (item.selectedUnitQuantity + if (stepUp) 0.5 else -0.5)
                                            .coerceAtLeast(0.5)
                                        item.copy(
                                            selectedUnitQuantity = nextQty,
                                            grams = nextQty * unit.gramsPerUnit
                                        )
                                    } else {
                                        val nextGrams = (item.grams + if (stepUp) 15.0 else -15.0)
                                            .coerceAtLeast(5.0)
                                        item.copy(grams = nextGrams)
                                    }
                                }
                            },
                            onSelectUnit = { id, unitIndex ->
                                val idx = drafts.indexOfFirst { it.id == id }
                                if (idx >= 0) {
                                    val item = drafts[idx]
                                    if (unitIndex == -1) {
                                        drafts[idx] = item.copy(selectedUnitIndex = -1)
                                    } else {
                                        val unit = item.unitOptions.getOrNull(unitIndex) ?: return@FoodConfirmationScreen
                                        drafts[idx] = item.copy(
                                            selectedUnitIndex = unitIndex,
                                            selectedUnitQuantity = 1.0,
                                            grams = unit.gramsPerUnit
                                        )
                                    }
                                }
                            },
                            onUpdateItem = { updated ->
                                val idx = drafts.indexOfFirst { it.id == updated.id }
                                if (idx >= 0) {
                                    drafts[idx] = updated
                                    showNotice("Đã cập nhật ${updated.name}")
                                }
                            },
                            onAddItem = { newDraft ->
                                drafts.add(newDraft)
                                showNotice("Đã thêm ${newDraft.name}")
                            },
                            onRemoveItem = { id -> drafts.removeAll { it.id == id } },
                            onConfirmSave = {
                                val mealIdx = meals.indexOfFirst { it.type == draftMealType }
                                if (mealIdx >= 0) {
                                    val stamp = System.currentTimeMillis()
                                    val newItems = drafts.map { draft ->
                                        FoodItem.fromDraft(
                                            draft = draft,
                                            id = "saved-${draft.id}-$stamp",
                                            isAiEstimated = !draft.isManuallyEdited
                                        )
                                    }
                                    meals[mealIdx] = meals[mealIdx].copy(items = meals[mealIdx].items + newItems)
                                }
                                cleanupTempPhoto(pendingPhotoUri)
                                pendingPhotoUri = null
                                drafts.clear()
                                showNotice("Đã xác nhận và lưu vào ${draftMealType.label}")
                                backStack.popToTopLevel(NutritionRoute)
                            },
                            onDiscard = {
                                cleanupTempPhoto(pendingPhotoUri)
                                pendingPhotoUri = null
                                drafts.clear()
                                backStack.pop()
                            }
                        )
                    }
                    entry<ActivityRoute> {
                        ActivityScreen(
                            state = ActivityUiState(
                                workouts = workouts,
                                catalog = DemoUiDataSource.exerciseCatalog,
                                eatBackRatio = profile.eatBackRatio
                            ),
                            onLogWorkoutClick = { catalogItem ->
                                backStack.push(WorkoutDetailRoute(workoutId = null, exerciseId = catalogItem?.id))
                            },
                            onEditWorkout = { workout ->
                                backStack.push(WorkoutDetailRoute(workoutId = workout.id, exerciseId = null))
                            },
                            onConfirmDeleteWorkout = { workout ->
                                workouts.removeAll { it.id == workout.id }
                                showNotice("Đã xóa ${workout.exerciseName}")
                            }
                        )
                    }
                    entry<WorkoutDetailRoute> { key ->
                        val editingWorkout = key.workoutId?.let { id ->
                            workouts.firstOrNull { it.id == id }
                        }
                        val initialExercise = key.exerciseId?.let { id ->
                            DemoUiDataSource.exerciseCatalog.firstOrNull { it.id == id }
                        }
                        WorkoutDetailScreen(
                            catalog = DemoUiDataSource.exerciseCatalog,
                            initialExercise = initialExercise,
                            editingWorkout = editingWorkout,
                            weightRecords = weightHistory,
                            onBack = { backStack.pop() },
                            onUpdateWeightClick = {
                                backStack.popToTopLevel(ProgressRoute)
                            },
                            onSaveWorkout = { ex, duration, intensity, refWeight, workoutDateIso, time ->
                                val burn = EnergyCalculations.calculateNetMetBurnKcal(ex.grossMet, refWeight, duration)
                                if (editingWorkout != null) {
                                    val idx = workouts.indexOfFirst { it.id == editingWorkout.id }
                                    if (idx >= 0) {
                                        workouts[idx] = editingWorkout.copy(
                                            exerciseName = ex.name,
                                            category = ex.category,
                                            timeLabel = time,
                                            durationMinutes = duration,
                                            intensity = intensity,
                                            grossMet = ex.grossMet,
                                            referenceWeightKg = refWeight,
                                            estimatedBurnKcal = burn,
                                            workoutDateIso = workoutDateIso
                                        )
                                    }
                                    showNotice("Đã cập nhật ${ex.name} ngày ${ValidationRules.formatShortDate(workoutDateIso)} (~$burn kcal)")
                                } else {
                                    workouts.add(
                                        WorkoutLog(
                                            id = "w-${System.currentTimeMillis()}",
                                            exerciseName = ex.name,
                                            category = ex.category,
                                            timeLabel = time,
                                            durationMinutes = duration,
                                            intensity = intensity,
                                            grossMet = ex.grossMet,
                                            referenceWeightKg = refWeight,
                                            estimatedBurnKcal = burn,
                                            workoutDateIso = workoutDateIso
                                        )
                                    )
                                    showNotice("Đã ghi nhận ${ex.name} ngày ${ValidationRules.formatShortDate(workoutDateIso)} (~$burn kcal)")
                                }
                                backStack.pop()
                            }
                        )
                    }
                    entry<HealthJournalRoute> {
                        // Live timeline built from session meals + workouts with signed kcalDelta
                        val liveEntries = remember(meals.toList(), workouts.toList()) {
                            val workoutItems = workouts.map { w ->
                                JournalEntry(
                                    id = "jw-${w.id}",
                                    timeLabel = w.timeLabel,
                                    title = w.exerciseName,
                                    subtitle = "${w.durationMinutes} phút · ${w.intensity.label} · Net MET",
                                    kcalDelta = -w.estimatedBurnKcal,
                                    type = JournalEntryType.ACTIVITY,
                                    isEstimated = true,
                                    sourceId = w.id
                                )
                            }
                            val mealItems = meals.flatMap { group ->
                                val rawSuggested = group.type.suggestedTime.trim()
                                val timeHint = when {
                                    rawSuggested.isBlank() -> "—"
                                    rawSuggested.first().isDigit() -> rawSuggested.substringBefore(" ")
                                    else -> rawSuggested
                                }
                                group.items.map { item ->
                                    JournalEntry(
                                        id = "jf-${group.type.name}-${item.id}",
                                        timeLabel = timeHint,
                                        title = item.name,
                                        subtitle = "${group.type.label} · ${item.portionLabel}",
                                        kcalDelta = +item.kcal,
                                        type = JournalEntryType.FOOD,
                                        isEstimated = item.isAiEstimated,
                                        sourceId = item.id,
                                        mealType = group.type
                                    )
                                }
                            }
                            (workoutItems + mealItems).sortedBy { it.timeLabel }
                        }
                        HealthJournalScreen(
                            dateLabel = energySnapshot.dateLabel,
                            entries = liveEntries,
                            hasMore = false,
                            isLoadingMore = false,
                            onLoadMore = { showNotice("Đang ở bản xem trước UI (chưa nối phân trang API)") },
                            onBack = { backStack.pop() },
                            onPreviousDay = { showNotice("Đang ở bản xem trước UI") },
                            onNextDay = {},
                            onEntryClick = { entry ->
                                when (entry.type) {
                                    JournalEntryType.ACTIVITY -> {
                                        val wid = entry.sourceId
                                        if (wid != null) {
                                            backStack.push(WorkoutDetailRoute(workoutId = wid))
                                        }
                                    }
                                    JournalEntryType.FOOD -> {
                                        val mealType = entry.mealType
                                        val itemId = entry.sourceId
                                        val found = if (mealType != null && itemId != null) {
                                            meals.firstOrNull { it.type == mealType }
                                                ?.items
                                                ?.firstOrNull { it.id == itemId }
                                        } else null
                                        if (mealType != null && found != null) {
                                            editingJournalFood = mealType to found
                                        } else {
                                            showNotice("${entry.title}: ${entry.kcal} kcal")
                                        }
                                    }
                                }
                            },
                            onDeleteEntry = { entry ->
                                when (entry.type) {
                                    JournalEntryType.ACTIVITY -> {
                                        workouts.removeAll { it.id == entry.sourceId }
                                        showNotice("Đã xóa ${entry.title}")
                                    }
                                    JournalEntryType.FOOD -> {
                                        val mealType = entry.mealType
                                        val itemId = entry.sourceId
                                        if (mealType != null && itemId != null) {
                                            val idx = meals.indexOfFirst { it.type == mealType }
                                            if (idx >= 0) {
                                                meals[idx] = meals[idx].copy(
                                                    items = meals[idx].items.filterNot { it.id == itemId }
                                                )
                                                showNotice("Đã xóa ${entry.title}")
                                            }
                                        }
                                    }
                                }
                            }
                        )
                    }
                    entry<ProgressRoute> {
                        val liveWeeklyStats = remember(
                            totalIntakeKcal,
                            totalExerciseBurn,
                            computedBaseTdee,
                            energySummary.effectiveCalorieTargetKcal
                        ) {
                            val base = DemoUiDataSource.sampleWeeklyEnergyStats
                            base.dropLast(1) + base.last().copy(
                                intakeKcal = totalIntakeKcal,
                                exerciseBurnKcal = totalExerciseBurn,
                                baseTdeeKcal = computedBaseTdee,
                                targetKcal = energySummary.effectiveCalorieTargetKcal
                            )
                        }
                        ProgressScreen(
                            goal = profile.goal,
                            targetWeightKg = profile.targetWeightKg,
                            records = weightHistory,
                            weeklyEnergyStats = liveWeeklyStats,
                            monthlyEnergyStats = DemoUiDataSource.sampleMonthlyEnergyStats,
                            onAddWeightRecord = { kg, isoDate, note ->
                                weightHistory.add(
                                    WeightRecord(
                                        id = "wr-${System.currentTimeMillis()}",
                                        dateLabel = ValidationRules.formatShortDate(isoDate),
                                        weightKg = kg,
                                        note = note,
                                        isoDate = isoDate
                                    )
                                )
                                val latest = weightHistory.maxByOrNull { it.isoDate }?.weightKg ?: kg
                                profile = profile.copy(currentWeightKg = latest)
                                showNotice("Đã ghi nhận cân nặng: $kg kg (${ValidationRules.formatShortDate(isoDate)})")
                            },
                            onEditWeightRecord = { id, kg, isoDate, note ->
                                val idx = weightHistory.indexOfFirst { it.id == id }
                                if (idx >= 0) {
                                    weightHistory[idx] = weightHistory[idx].copy(
                                        weightKg = kg,
                                        isoDate = isoDate,
                                        dateLabel = ValidationRules.formatShortDate(isoDate),
                                        note = note
                                    )
                                    weightHistory.maxByOrNull { it.isoDate }?.let {
                                        profile = profile.copy(currentWeightKg = it.weightKg)
                                    }
                                    showNotice("Đã cập nhật bản ghi cân nặng")
                                }
                            },
                            onDeleteWeightRecord = { rec ->
                                weightHistory.removeAll { it.id == rec.id }
                                weightHistory.maxByOrNull { it.isoDate }?.let {
                                    profile = profile.copy(currentWeightKg = it.weightKg)
                                }
                                showNotice("Đã xóa bản ghi ngày ${rec.dateLabel}")
                            }
                        )
                    }
                    entry<AiCoachRoute>(
                        metadata = metadata {
                            put(NavDisplay.TransitionKey) { AiHealthyMotion.coachLiftEnter() }
                            put(NavDisplay.PopTransitionKey) { AiHealthyMotion.coachLiftExit() }
                            put(NavDisplay.PredictivePopTransitionKey) { AiHealthyMotion.coachLiftExit() }
                        }
                    ) {
                        val activeConversation = conversations.firstOrNull { it.id == activeConversationId }
                        AiCoachScreen(
                            messages = activeConversation?.messages.orEmpty(),
                            isTyping = false,
                            conversations = conversations,
                            activeConversationId = activeConversationId,
                            onSelectConversation = { id ->
                                activeConversationId = id
                            },
                            onNewConversation = {
                                val newId = "conv-${System.currentTimeMillis()}"
                                val fresh = AiConversationSummary(
                                    id = newId,
                                    title = "Phiên trò chuyện mới",
                                    updatedLabel = "Vừa xong",
                                    messages = emptyList()
                                )
                                conversations.add(0, fresh)
                                activeConversationId = newId
                                showNotice("Đã tạo phiên hội thoại mới")
                            },
                            onBack = { backStack.pop() },
                            onSendMessage = { text ->
                                val targetId = activeConversationId.ifBlank {
                                    val newId = "conv-${System.currentTimeMillis()}"
                                    conversations.add(
                                        0,
                                        AiConversationSummary(
                                            id = newId,
                                            title = text.take(32),
                                            updatedLabel = "Bây giờ",
                                            messages = emptyList()
                                        )
                                    )
                                    activeConversationId = newId
                                    newId
                                }
                                val idx = conversations.indexOfFirst { it.id == targetId }
                                if (idx >= 0) {
                                    val current = conversations[idx]
                                    val appended = current.messages + listOf(
                                        ChatMessage(
                                            id = "u-${System.currentTimeMillis()}",
                                            isUser = true,
                                            content = text,
                                            timestampLabel = "Bây giờ"
                                        ),
                                        ChatMessage(
                                            id = "a-${System.currentTimeMillis() + 1}",
                                            isUser = false,
                                            content = "Hiện ứng dụng đang ở chế độ xem trước UI (chưa kết nối AI Orchestrator). Khi kết nối backend, câu trả lời sẽ dựa trên dữ liệu tài khoản đã xác thực của bạn.",
                                            timestampLabel = "Bây giờ",
                                            sourceBadge = "Thông báo bản UI"
                                        )
                                    )
                                    val updatedTitle = if (current.messages.isEmpty()) text.take(34) else current.title
                                    conversations[idx] = current.copy(
                                        title = updatedTitle,
                                        updatedLabel = "Bây giờ",
                                        messages = appended
                                    )
                                }
                            },
                            onRetryMessage = { showNotice("Chức năng thử lại sẽ hoạt động khi nối API") }
                        )
                    }
                    entry<ProfileRoute> {
                        ProfileScreen(
                            profile = profile,
                            appVersion = BuildConfig.VERSION_NAME,
                            onEditProfile = { backStack.push(ProfileSetupRoute(isOnboardingFlow = false)) },
                            onOpenAiCoach = { backStack.push(AiCoachRoute) },
                            onEatBackRatioChanged = { profile = profile.copy(eatBackRatio = it) },
                            onCalorieFloorModeChanged = { profile = profile.copy(calorieFloorMode = it) },
                            onAiConsentChanged = { profile = profile.copy(aiImageConsentGranted = it) },
                            onLogout = ::performLogout,
                            onDeleteAccount = ::performDeleteAccount,
                            onBack = { backStack.pop() }
                        )
                    }
                    entry<SettingsRoute> {
                        ProfileScreen(
                            profile = profile,
                            appVersion = BuildConfig.VERSION_NAME,
                            onEditProfile = { backStack.push(ProfileSetupRoute(isOnboardingFlow = false)) },
                            onOpenAiCoach = { backStack.push(AiCoachRoute) },
                            onEatBackRatioChanged = { profile = profile.copy(eatBackRatio = it) },
                            onCalorieFloorModeChanged = { profile = profile.copy(calorieFloorMode = it) },
                            onAiConsentChanged = { profile = profile.copy(aiImageConsentGranted = it) },
                            onLogout = ::performLogout,
                            onDeleteAccount = ::performDeleteAccount,
                            onBack = { backStack.pop() }
                        )
                    }
                }
            )

            // Floating bottom-right Mindi (AI Coach) orb across all 4 main tabs (2B)
            AnimatedVisibility(
                visible = showBottomBar,
                enter = AiHealthyMotion.fabEnter(),
                exit = AiHealthyMotion.fabExit(),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 14.dp, bottom = 94.dp)
            ) {
                FloatingAiCoachButton(
                    onClick = { backStack.push(AiCoachRoute) }
                )
            }

            // Balanced 4-tab bottom bar with raised center "Quét ảnh" button (1A)
            AnimatedVisibility(
                visible = showBottomBar,
                enter = AiHealthyMotion.bottomBarEnter(),
                exit = AiHealthyMotion.bottomBarExit(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                AiHealthyBottomBar(
                    selectedRoute = backStack.topLevelKey,
                    onSelectTab = { tab -> backStack.addTopLevel(tab.route) },
                    onScanClick = ::openFoodScanner
                )
            }
        }
    }
}
