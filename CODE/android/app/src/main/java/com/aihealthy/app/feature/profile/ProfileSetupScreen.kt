package com.aihealthy.app.feature.profile

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aihealthy.app.core.components.AiHealthyBackground
import com.aihealthy.app.core.components.AnimatedOdometerNumber
import com.aihealthy.app.core.components.AppTextField
import com.aihealthy.app.core.components.AppTopBar
import com.aihealthy.app.core.components.BannerTone
import com.aihealthy.app.core.components.EstimatedBadge
import com.aihealthy.app.core.components.InfoCard
import com.aihealthy.app.core.components.InlineBanner
import com.aihealthy.app.core.components.MascotIllustration
import com.aihealthy.app.core.components.MascotType
import com.aihealthy.app.core.components.PastOrTodayDatePickerDialog
import com.aihealthy.app.core.components.PrimaryButton
import com.aihealthy.app.core.components.ScreenWorld
import com.aihealthy.app.core.components.SecondaryButton
import com.aihealthy.app.core.components.TicketSummaryCard
import com.aihealthy.app.core.design.colors.AiHealthyColors
import com.aihealthy.app.core.design.dimensions.AiHealthySpacing
import com.aihealthy.app.core.design.motion.AiHealthyMotion
import com.aihealthy.app.core.design.motion.pressScale
import com.aihealthy.app.core.design.theme.AiHealthyTheme
import com.aihealthy.app.core.design.typography.tabular
import com.aihealthy.app.domain.model.ActivityLevel
import com.aihealthy.app.domain.model.BiologicalSex
import com.aihealthy.app.domain.model.CalorieFloorMode
import com.aihealthy.app.domain.model.FitnessGoal
import com.aihealthy.app.domain.model.UserProfile
import com.aihealthy.app.domain.usecase.EnergyCalculations
import com.aihealthy.app.domain.usecase.ValidationRules
import java.time.LocalDate
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private const val TOTAL_STEPS = 4

/**
 * 4-step Profile Setup & Goals flow (Value-first Onboarding Cách B or Edit Profile).
 * Collects ONLY fields required by SRS FR-003..005 (Mifflin-St Jeor, Base TDEE, Goal).
 * Does NOT collect sensitive medical diagnoses or prescriptions.
 */
@Composable
fun ProfileSetupScreen(
    isOnboardingFlow: Boolean,
    initialProfile: UserProfile,
    onBack: () -> Unit,
    onCompleted: (UserProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    var step by remember { mutableIntStateOf(1) }
    var fullName by remember { mutableStateOf(if (isOnboardingFlow) "" else initialProfile.fullName) }
    var birthDate by remember { mutableStateOf(initialProfile.birthDate) }
    var showBirthDatePicker by remember { mutableStateOf(false) }
    var sex by remember { mutableStateOf(initialProfile.sex) }
    var heightText by remember { mutableStateOf(initialProfile.heightCm.toString()) }
    var weightText by remember { mutableStateOf(String.format(Locale.US, "%.1f", initialProfile.currentWeightKg)) }
    var targetWeightText by remember { mutableStateOf(String.format(Locale.US, "%.1f", initialProfile.targetWeightKg)) }
    var activityLevel by remember { mutableStateOf(initialProfile.activityLevel) }
    var goal by remember { mutableStateOf(initialProfile.goal) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var birthDateError by remember { mutableStateOf<String?>(null) }
    var heightError by remember { mutableStateOf<String?>(null) }
    var weightError by remember { mutableStateOf<String?>(null) }
    var targetWeightError by remember { mutableStateOf<String?>(null) }

    val parsedAge = ValidationRules.calculateAge(birthDate)
    val parsedHeight = heightText.toIntOrNull()
    val parsedWeight = weightText.replace(",", ".").toDoubleOrNull()
    val parsedTargetWeight = targetWeightText.replace(",", ".").toDoubleOrNull()

    val safeAge = parsedAge ?: initialProfile.age
    val safeHeight = parsedHeight ?: initialProfile.heightCm
    val safeWeight = parsedWeight ?: initialProfile.currentWeightKg
    val safeTargetWeight = parsedTargetWeight ?: safeWeight

    val bmr = EnergyCalculations.calculateBmr(safeWeight, safeHeight, safeAge, sex)
    val baseTdee = EnergyCalculations.calculateBaseTdee(bmr, activityLevel)
    val estimatedDailyTarget = baseTdee + goal.defaultDeltaKcal
    val effectiveMinFloorKcal = if (isOnboardingFlow) {
        ValidationRules.defaultMinCalorieFloorKcal(sex)
    } else {
        initialProfile.minCalorieFloorKcal
    }
    val isBelowFloor = estimatedDailyTarget < effectiveMinFloorKcal
    val haptics = LocalHapticFeedback.current

    fun validateCurrentStep(): Boolean {
        return when (step) {
            1 -> {
                nameError = if (fullName.trim().length < 2) "Vui lòng nhập tên (tối thiểu 2 ký tự)" else null
                birthDateError = ValidationRules.validateBirthDate(birthDate)
                nameError == null && birthDateError == null
            }
            2 -> {
                heightError = if (parsedHeight == null || parsedHeight !in ValidationRules.HEIGHT_CM_MIN..ValidationRules.HEIGHT_CM_MAX) {
                    "Chiều cao từ ${ValidationRules.HEIGHT_CM_MIN} – ${ValidationRules.HEIGHT_CM_MAX} cm"
                } else null
                weightError = ValidationRules.validateWeightKg(parsedWeight)
                targetWeightError = ValidationRules.validateWeightKg(parsedTargetWeight)?.let {
                    it.replace("Cân nặng", "Cân nặng mục tiêu")
                }
                heightError == null && weightError == null && targetWeightError == null
            }
            else -> true
        }
    }

    fun buildResultProfile(): UserProfile = initialProfile.copy(
        fullName = fullName.trim().ifBlank { initialProfile.fullName },
        birthDate = birthDate,
        sex = sex,
        heightCm = safeHeight,
        currentWeightKg = safeWeight,
        targetWeightKg = safeTargetWeight,
        activityLevel = activityLevel,
        goal = goal,
        minCalorieFloorKcal = effectiveMinFloorKcal
    )

    val stepMascot = when (step) {
        1, 2 -> MascotType.NOURI
        3 -> MascotType.MOVI
        else -> MascotType.MINDI
    }

    val world = when (step) {
        3 -> ScreenWorld.ACTIVITY
        4 -> ScreenWorld.PROFILE
        else -> ScreenWorld.AUTH
    }

    if (showBirthDatePicker) {
        val today = remember { LocalDate.now() }
        PastOrTodayDatePickerDialog(
            initialIsoDate = birthDate,
            minIsoDate = remember(today) { today.minusYears(ValidationRules.AGE_MAX.toLong()).toString() },
            maxIsoDate = remember(today) { today.minusYears(ValidationRules.AGE_MIN.toLong()).toString() },
            onDateSelected = { selectedIso ->
                birthDate = selectedIso
                birthDateError = ValidationRules.validateBirthDate(selectedIso)
            },
            onDismiss = { showBirthDatePicker = false }
        )
    }

    AiHealthyBackground(world = world, modifier = modifier) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            topBar = {
                AppTopBar(
                    title = if (isOnboardingFlow) "Hồ sơ của bạn" else "Cập nhật hồ sơ",
                    subtitle = "Bước $step / $TOTAL_STEPS",
                    onBackClick = {
                        if (step > 1) step-- else onBack()
                    },
                    containerColor = Color.Transparent
                )
            },
            bottomBar = {
                Surface(
                    color = AiHealthyColors.Surface.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, AiHealthyColors.Border)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .imePadding()
                            .padding(horizontal = AiHealthySpacing.ScreenHorizontal, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (step > 1) {
                            SecondaryButton(
                                text = "Quay lại",
                                onClick = { step-- },
                                modifier = Modifier.weight(0.36f)
                            )
                        }
                        PrimaryButton(
                            text = when {
                                step < TOTAL_STEPS -> "Tiếp tục"
                                isOnboardingFlow -> "Đăng ký để lưu"
                                else -> "Lưu thay đổi"
                            },
                            onClick = {
                                if (validateCurrentStep()) {
                                    if (step < TOTAL_STEPS) step++
                                    else onCompleted(buildResultProfile())
                                }
                            },
                            modifier = Modifier.weight(if (step > 1) 0.64f else 1f)
                        )
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                LinearProgressIndicator(
                    progress = { step / TOTAL_STEPS.toFloat() },
                    gapSize = 0.dp,
                    drawStopIndicator = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = AiHealthySpacing.ScreenHorizontal, vertical = 4.dp)
                        .height(8.dp)
                        .clip(RoundedCornerShape(100.dp)),
                    color = AiHealthyColors.Primary,
                    trackColor = AiHealthyColors.PrimaryContainer
                )

                AnimatedContent(
                    targetState = step,
                    transitionSpec = {
                        val dir = if (targetState > initialState) 1 else -1
                        (slideInHorizontally(
                            animationSpec = tween(AiHealthyMotion.PushDurationMs, easing = AiHealthyMotion.EmphasizedEasing),
                            initialOffsetX = { (it * 0.22f * dir).toInt() }
                        ) + fadeIn(tween(200))) togetherWith (slideOutHorizontally(
                            animationSpec = tween(AiHealthyMotion.TabDurationMs, easing = AiHealthyMotion.EmphasizedEasing),
                            targetOffsetX = { (-it * 0.16f * dir).toInt() }
                        ) + fadeOut(tween(140)))
                    },
                    label = "profileSetupStepTransition",
                    modifier = Modifier.weight(1f)
                ) { currentStep ->
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = AiHealthySpacing.ScreenHorizontal, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AnimatedContent(
                                    targetState = stepMascot,
                                    transitionSpec = {
                                        (scaleIn(
                                            initialScale = 0.82f,
                                            animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f)
                                        ) + fadeIn(tween(180))) togetherWith fadeOut(tween(120))
                                    },
                                    label = "stepMascotPop"
                                ) { targetMascot ->
                                    MascotIllustration(
                                        mascot = targetMascot,
                                        size = 54.dp,
                                        contentDescription = null
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = when (currentStep) {
                                            1 -> "Giới thiệu về bạn"
                                            2 -> "Chỉ số cơ thể hiện tại"
                                            3 -> "Mức độ sinh hoạt nền"
                                            else -> "Mục tiêu & kế hoạch ước tính"
                                        },
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = AiHealthyColors.TextPrimary
                                    )
                                    Text(
                                        text = when (currentStep) {
                                            1 -> "Dùng để cá nhân hóa xưng hô và tính BMR cơ bản."
                                            2 -> "Giúp ước tính TDEE nền và cân nặng tham chiếu cho Net MET."
                                            3 -> "Không tính các buổi tập riêng (sẽ ghi nhận ở mục Vận động)."
                                            else -> "Xem nhanh năng lượng ước tính trước khi lưu tài khoản."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AiHealthyColors.TextSecondary
                                    )
                                }
                            }
                        }

                        when (currentStep) {
                            1 -> {
                                item {
                                    AppTextField(
                                        value = fullName,
                                        onValueChange = {
                                            fullName = it
                                            nameError = null
                                        },
                                        label = "Bạn muốn được gọi là gì?",
                                        placeholder = "Ví dụ: Minh Anh",
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                        errorMessage = nameError
                                    )
                                }
                                item {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = "Giới tính sinh học (dùng cho công thức Mifflin-St Jeor)",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = AiHealthyColors.TextPrimary
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            BiologicalSex.entries.forEach { option ->
                                                val selected = sex == option
                                                FilterChip(
                                                    selected = selected,
                                                    onClick = { sex = option },
                                                    leadingIcon = if (selected) {
                                                        { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                                    } else null,
                                                    label = { Text(option.label) },
                                                    colors = FilterChipDefaults.filterChipColors(
                                                        selectedContainerColor = AiHealthyColors.PrimaryContainer,
                                                        selectedLabelColor = AiHealthyColors.OnPrimaryContainer,
                                                        selectedLeadingIconColor = AiHealthyColors.OnPrimaryContainer
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                                item {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = "Ngày sinh",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = AiHealthyColors.TextPrimary
                                        )
                                        val birthDateInteraction = remember { MutableInteractionSource() }
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .pressScale(birthDateInteraction, pressedScale = 0.98f)
                                                .clip(RoundedCornerShape(16.dp))
                                                .clickable(
                                                    interactionSource = birthDateInteraction,
                                                    indication = androidx.compose.material3.ripple(),
                                                    onClick = { showBirthDatePicker = true }
                                                ),
                                            shape = RoundedCornerShape(16.dp),
                                            color = AiHealthyColors.Surface,
                                            border = BorderStroke(
                                                width = 1.dp,
                                                color = if (birthDateError != null) AiHealthyColors.Error else AiHealthyColors.Border
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.CalendarMonth,
                                                        contentDescription = null,
                                                        tint = AiHealthyColors.PrimaryDark
                                                    )
                                                    Column {
                                                        Text(
                                                            text = ValidationRules.formatFullDate(birthDate),
                                                            style = MaterialTheme.typography.titleMedium.tabular(),
                                                            color = AiHealthyColors.TextPrimary
                                                        )
                                                        if (parsedAge != null) {
                                                            Text(
                                                                text = "$parsedAge tuổi (tự động tính)",
                                                                style = MaterialTheme.typography.bodySmall.tabular(),
                                                                color = AiHealthyColors.TextSecondary
                                                            )
                                                        }
                                                    }
                                                }
                                                Text(
                                                    text = "Đổi ngày",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = AiHealthyColors.PrimaryDark
                                                )
                                            }
                                        }
                                        Text(
                                            text = birthDateError
                                                ?: "Độ tuổi hợp lệ từ ${ValidationRules.AGE_MIN} đến ${ValidationRules.AGE_MAX} tuổi. Bấm biểu tượng bút chì trong lịch nếu muốn nhập năm nhanh.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (birthDateError != null) AiHealthyColors.Error else AiHealthyColors.TextMuted,
                                            modifier = Modifier.padding(horizontal = 4.dp)
                                        )
                                    }
                                }
                                item {
                                    InlineBanner(
                                        message = "AI Healthy không thu thập bệnh lý nền hay hồ sơ y tế nhạy cảm trong phiên bản MVP.",
                                        tone = BannerTone.INFO
                                    )
                                }
                            }

                            2 -> {
                                item {
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        AppTextField(
                                            value = heightText,
                                            onValueChange = {
                                                if (it.length <= 3 && it.all(Char::isDigit)) {
                                                    heightText = it
                                                    heightError = null
                                                }
                                            },
                                            label = "Chiều cao (cm)",
                                            placeholder = "162",
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                                            errorMessage = heightError,
                                            modifier = Modifier.weight(1f)
                                        )
                                        AppTextField(
                                            value = weightText,
                                            onValueChange = {
                                                weightText = it
                                                weightError = null
                                            },
                                            label = "Hiện tại (kg)",
                                            placeholder = "57.6",
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                                            errorMessage = weightError,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                item {
                                    AppTextField(
                                        value = targetWeightText,
                                        onValueChange = {
                                            targetWeightText = it
                                            targetWeightError = null
                                        },
                                        label = "Cân nặng mục tiêu (kg)",
                                        placeholder = "54.0",
                                        supportingText = "Bạn có thể điều chỉnh lại bất kỳ lúc nào ở mục Tiến trình.",
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                                        errorMessage = targetWeightError
                                    )
                                }
                                if (parsedWeight != null && parsedTargetWeight != null) {
                                    val delta = parsedTargetWeight - parsedWeight
                                    item {
                                        InfoCard(
                                            containerColor = AiHealthyColors.PrimaryContainer,
                                            borderColor = null
                                        ) {
                                            Text(
                                                text = when {
                                                    abs(delta) < 0.1 -> "Bạn đang ở ngay quanh mức cân nặng mục tiêu."
                                                    delta < 0 -> "Chênh lệch so với mục tiêu: ${String.format(Locale.US, "%.1f", abs(delta))} kg (xu hướng giảm)."
                                                    else -> "Chênh lệch so với mục tiêu: +${String.format(Locale.US, "%.1f", abs(delta))} kg (xu hướng tăng)."
                                                },
                                                style = MaterialTheme.typography.bodyMedium.tabular(),
                                                color = AiHealthyColors.OnPrimaryContainer
                                            )
                                        }
                                    }
                                }
                            }

                            3 -> {
                                ActivityLevel.entries.forEach { level ->
                                    item {
                                        SelectionOptionCard(
                                            title = "${level.label} (×${level.factor})",
                                            description = level.description,
                                            selected = activityLevel == level,
                                            onClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                activityLevel = level
                                            }
                                        )
                                    }
                                }
                                item {
                                    InlineBanner(
                                        message = "Chỉ chọn mức sinh hoạt thường ngày. Mỗi buổi tập chạy bộ, gym hay yoga sẽ được cộng riêng bằng công thức Net MET để tránh tính trùng calo.",
                                        tone = BannerTone.INFO
                                    )
                                }
                            }

                            else -> {
                                FitnessGoal.entries.forEach { option ->
                                    item {
                                        SelectionOptionCard(
                                            title = option.label,
                                            description = option.summary,
                                            selected = goal == option,
                                            onClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                goal = option
                                            }
                                        )
                                    }
                                }
                                item {
                                    TicketSummaryCard(
                                        notchYFraction = 0.50f,
                                        topContent = {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Kế hoạch năng lượng ban đầu",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = Color.White
                                                )
                                                EstimatedBadge(label = "Ước tính")
                                            }
                                            Spacer(Modifier.height(10.dp))
                                            Text(
                                                text = "BMR ${bmr.roundToInt()} kcal  ·  TDEE nền $baseTdee kcal",
                                                style = MaterialTheme.typography.bodySmall.tabular(),
                                                color = Color.White.copy(alpha = 0.85f)
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = "Điều chỉnh mục tiêu (${goal.label}): ${if (goal.defaultDeltaKcal >= 0) "+${goal.defaultDeltaKcal}" else "${goal.defaultDeltaKcal}"} kcal / ngày",
                                                style = MaterialTheme.typography.bodySmall.tabular(),
                                                color = AiHealthyColors.PrimarySoft
                                            )
                                        },
                                        bottomContent = {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.Bottom
                                            ) {
                                                Column {
                                                    Text(
                                                        text = "Mục tiêu ngày nghỉ",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color.White.copy(alpha = 0.78f)
                                                    )
                                                    AnimatedOdometerNumber(
                                                        value = estimatedDailyTarget,
                                                        suffix = " kcal",
                                                        style = MaterialTheme.typography.headlineLarge,
                                                        color = AiHealthyColors.PrimarySoft
                                                    )
                                                }
                                                Text(
                                                    text = "Tham khảo\nkhông thay y khoa",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White.copy(alpha = 0.65f),
                                                    textAlign = androidx.compose.ui.text.style.TextAlign.End
                                                )
                                            }
                                        }
                                    )
                                }
                                if (isBelowFloor) {
                                    item {
                                        InlineBanner(
                                            message = "Mục tiêu đang thấp hơn ngưỡng sàn $effectiveMinFloorKcal kcal (chế độ ${if (initialProfile.calorieFloorMode == CalorieFloorMode.CLAMP) "CLAMP" else "WARN"}). Bạn có thể điều chỉnh sau trong Hồ sơ.",
                                            tone = BannerTone.WARNING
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

@Composable
private fun SelectionOptionCard(
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(interactionSource, pressedScale = 0.975f)
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            ),
        shape = RoundedCornerShape(18.dp),
        color = if (selected) AiHealthyColors.PrimaryContainer else AiHealthyColors.Surface.copy(alpha = 0.90f),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) AiHealthyColors.PrimaryDark else AiHealthyColors.Border
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (selected) AiHealthyColors.OnPrimaryContainer else AiHealthyColors.TextPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selected) AiHealthyColors.OnPrimaryContainer else AiHealthyColors.TextSecondary
                )
            }
            Icon(
                imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (selected) AiHealthyColors.PrimaryDark else AiHealthyColors.TextMuted
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileSetupPreview() {
    AiHealthyTheme {
        ProfileSetupScreen(
            isOnboardingFlow = true,
            initialProfile = com.aihealthy.app.data.demo.DemoUiDataSource.sampleProfile,
            onBack = {},
            onCompleted = {}
        )
    }
}
