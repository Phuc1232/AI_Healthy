package com.aihealthy.app.feature.workout

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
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
import com.aihealthy.app.core.components.MorphingConfirmButton
import com.aihealthy.app.core.components.PastOrTodayDatePickerDialog
import com.aihealthy.app.core.components.PrimaryButton
import com.aihealthy.app.core.components.ScreenWorld
import com.aihealthy.app.core.components.SecondaryButton
import com.aihealthy.app.core.design.colors.AiHealthyColors
import com.aihealthy.app.core.design.dimensions.AiHealthySpacing
import com.aihealthy.app.core.design.motion.AiHealthyMotion
import com.aihealthy.app.core.design.motion.pressScale
import com.aihealthy.app.core.design.motion.staggeredEntrance
import com.aihealthy.app.core.design.theme.AiHealthyTheme
import com.aihealthy.app.core.design.typography.tabular
import com.aihealthy.app.data.demo.DemoUiDataSource
import com.aihealthy.app.domain.model.ExerciseCatalogItem
import com.aihealthy.app.domain.model.WeightRecord
import com.aihealthy.app.domain.model.WorkoutIntensity
import com.aihealthy.app.domain.model.WorkoutLog
import com.aihealthy.app.domain.usecase.EnergyCalculations
import com.aihealthy.app.domain.usecase.ValidationRules
import java.util.Locale
import kotlinx.coroutines.delay

/**
 * Logs or updates a workout session using Net MET formula (BR-004, BR-005, BR-007, FR-019).
 * Reference weight is strictly read-only and auto-resolved from [weightRecords] by [workoutDateIso].
 */
@Composable
fun WorkoutDetailScreen(
    catalog: List<ExerciseCatalogItem>,
    initialExercise: ExerciseCatalogItem?,
    weightRecords: List<WeightRecord>,
    editingWorkout: WorkoutLog? = null,
    onBack: () -> Unit,
    onUpdateWeightClick: () -> Unit = {},
    onSaveWorkout: (
        exercise: ExerciseCatalogItem,
        durationMin: Int,
        intensity: WorkoutIntensity,
        refWeightKg: Double,
        workoutDateIso: String,
        timeLabel: String
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val isEditing = editingWorkout != null
    val defaultExercise = remember(editingWorkout, initialExercise, catalog) {
        editingWorkout?.let { w -> catalog.firstOrNull { it.name == w.exerciseName } }
            ?: initialExercise
            ?: catalog.firstOrNull()
    }
    var selectedExercise by remember(editingWorkout?.id, initialExercise?.id) {
        mutableStateOf(defaultExercise)
    }
    var durationText by remember(editingWorkout?.id) {
        mutableStateOf(editingWorkout?.durationMinutes?.toString() ?: "30")
    }
    var workoutDateIso by remember(editingWorkout?.id) {
        mutableStateOf(editingWorkout?.workoutDateIso ?: ValidationRules.todayIso())
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var timeLabel by remember(editingWorkout?.id) {
        mutableStateOf(editingWorkout?.timeLabel ?: "18:00")
    }
    var intensity by remember(editingWorkout?.id, initialExercise?.id) {
        mutableStateOf(editingWorkout?.intensity ?: defaultExercise?.defaultIntensity ?: WorkoutIntensity.MODERATE)
    }
    var durationError by remember { mutableStateOf<String?>(null) }
    var isSaveMorphed by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current

    val durationMinutes = durationText.toIntOrNull() ?: 0
    val resolvedWeightKg = remember(weightRecords, workoutDateIso) {
        ValidationRules.lookupReferenceWeightKg(weightRecords, workoutDateIso)
    }
    val estimatedBurn = selectedExercise?.let { ex ->
        resolvedWeightKg?.let { kg ->
            EnergyCalculations.calculateNetMetBurnKcal(ex.grossMet, kg, durationMinutes)
        } ?: 0
    } ?: 0
    val animatedBurn by animateIntAsState(
        targetValue = estimatedBurn,
        animationSpec = tween(durationMillis = 320, easing = AiHealthyMotion.EmphasizedEasing),
        label = "workoutDetailBurn"
    )
    val isDurationValid = ValidationRules.validateWorkoutDurationMinutes(durationMinutes) == null
    val canSave = selectedExercise != null && isDurationValid && resolvedWeightKg != null

    LaunchedEffect(isSaveMorphed) {
        if (isSaveMorphed) {
            delay(520)
            val ex = selectedExercise ?: return@LaunchedEffect
            val kg = resolvedWeightKg ?: return@LaunchedEffect
            onSaveWorkout(
                ex,
                durationMinutes,
                intensity,
                kg,
                workoutDateIso,
                timeLabel.ifBlank { "18:00" }
            )
        }
    }

    val entranceClock = remember { Animatable(0f) }
    val liftPx = with(LocalDensity.current) { 14.dp.toPx() }
    LaunchedEffect(Unit) {
        entranceClock.snapTo(0f)
        entranceClock.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 600, easing = LinearEasing)
        )
    }

    if (showDatePicker) {
        PastOrTodayDatePickerDialog(
            initialIsoDate = workoutDateIso,
            onDateSelected = { pickedIso -> workoutDateIso = pickedIso },
            onDismiss = { showDatePicker = false }
        )
    }

    AiHealthyBackground(world = ScreenWorld.ACTIVITY, modifier = modifier) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            topBar = {
                AppTopBar(
                    title = if (isEditing) "Cập nhật buổi tập" else "Ghi nhận buổi tập",
                    subtitle = "Net MET = (MET − 1) × kg × giờ",
                    onBackClick = onBack,
                    containerColor = Color.Transparent
                )
            },
            bottomBar = {
                Surface(
                    color = AiHealthyColors.Surface.copy(alpha = 0.96f),
                    border = BorderStroke(1.dp, AiHealthyColors.Border)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .imePadding()
                            .padding(horizontal = AiHealthySpacing.ScreenHorizontal, vertical = 14.dp)
                    ) {
                        MorphingConfirmButton(
                            text = when {
                                resolvedWeightKg == null -> "Cần cập nhật cân nặng trước"
                                isEditing -> "Cập nhật buổi tập (~$animatedBurn kcal)"
                                else -> "Lưu buổi tập (~$animatedBurn kcal)"
                            },
                            isConfirmed = isSaveMorphed,
                            leadingIcon = Icons.Rounded.Check,
                            enabled = canSave,
                            onClick = {
                                val err = ValidationRules.validateWorkoutDurationMinutes(durationMinutes)
                                durationError = err
                                if (err == null && selectedExercise != null && resolvedWeightKg != null) {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    isSaveMorphed = true
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(
                    horizontal = AiHealthySpacing.ScreenHorizontal,
                    vertical = 12.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    val cardShape = RoundedCornerShape(AiHealthySpacing.CardRadius)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .staggeredEntrance(clockProvider = { entranceClock.value }, index = 0, liftPx = liftPx)
                            .clip(cardShape)
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        AiHealthyColors.AccentBlueContainer,
                                        Color.White.copy(alpha = 0.94f),
                                        AiHealthyColors.ActivityLavenderGlow.copy(alpha = 0.92f)
                                    )
                                )
                            )
                            .border(1.dp, AiHealthyColors.AccentBlue.copy(alpha = 0.34f), cardShape)
                            .padding(AiHealthySpacing.CardPadding)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Calo tiêu hao ước tính",
                                style = MaterialTheme.typography.titleSmall,
                                color = AiHealthyColors.OnAccentBlueContainer
                            )
                            EstimatedBadge(label = "Net MET")
                        }
                        Spacer(Modifier.height(8.dp))
                        if (resolvedWeightKg != null) {
                            AnimatedOdometerNumber(
                                value = estimatedBurn,
                                suffix = " kcal",
                                style = MaterialTheme.typography.displaySmall,
                                color = AiHealthyColors.OnAccentBlueContainer
                            )
                        } else {
                            Text(
                                text = "— kcal",
                                style = MaterialTheme.typography.displaySmall.tabular(),
                                color = AiHealthyColors.OnAccentBlueContainer
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (selectedExercise != null && resolvedWeightKg != null) {
                                "(${selectedExercise!!.grossMet} − 1) × ${String.format(Locale.US, "%.1f", resolvedWeightKg)} kg × ${String.format(Locale.US, "%.2f", durationMinutes / 60.0)} giờ"
                            } else {
                                "Chọn bài tập và ngày có cân nặng tham chiếu để tính."
                            },
                            style = MaterialTheme.typography.bodySmall.tabular(),
                            color = AiHealthyColors.OnAccentBlueContainer.copy(alpha = 0.85f)
                        )
                    }
                }

                if (resolvedWeightKg == null) {
                    item {
                        Column(
                            modifier = Modifier
                                .animateContentSize(animationSpec = AiHealthyMotion.progressSpring()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            InlineBanner(
                                message = ValidationRules.REFERENCE_WEIGHT_MISSING_MESSAGE,
                                tone = BannerTone.WARNING
                            )
                            SecondaryButton(
                                text = "Cập nhật cân nặng ở Tiến trình",
                                leadingIcon = Icons.Rounded.MonitorWeight,
                                onClick = onUpdateWeightClick
                            )
                        }
                    }
                }

                item {
                    Column(
                        modifier = Modifier.staggeredEntrance(clockProvider = { entranceClock.value }, index = 1, liftPx = liftPx),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Loại hoạt động",
                            style = MaterialTheme.typography.titleSmall,
                            color = AiHealthyColors.TextPrimary
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            catalog.forEach { ex ->
                                FilterChip(
                                    selected = selectedExercise?.id == ex.id,
                                    onClick = {
                                        selectedExercise = ex
                                        intensity = ex.defaultIntensity
                                    },
                                    label = { Text(ex.name) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AiHealthyColors.PrimaryContainer,
                                        selectedLabelColor = AiHealthyColors.OnPrimaryContainer
                                    )
                                )
                            }
                        }
                    }
                }

                item {
                    Column(
                        modifier = Modifier.staggeredEntrance(clockProvider = { entranceClock.value }, index = 2, liftPx = liftPx)
                    ) {
                        AppTextField(
                            value = durationText,
                            onValueChange = {
                                if (it.all(Char::isDigit) && it.length <= 4) {
                                    durationText = it
                                    val parsed = it.toIntOrNull() ?: 0
                                    durationError = if (it.isEmpty()) null else ValidationRules.validateWorkoutDurationMinutes(parsed)
                                }
                            },
                            label = "Thời lượng (phút)",
                            placeholder = "Từ 1 – 960 phút",
                            supportingText = "Giới hạn hợp lệ: ${ValidationRules.WORKOUT_DURATION_MIN} – ${ValidationRules.WORKOUT_DURATION_MAX} phút (tối đa 16 giờ)",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            errorMessage = durationError
                        )
                    }
                }

                item {
                    Column(
                        modifier = Modifier.staggeredEntrance(clockProvider = { entranceClock.value }, index = 3, liftPx = liftPx),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Cường độ",
                            style = MaterialTheme.typography.titleSmall,
                            color = AiHealthyColors.TextPrimary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            WorkoutIntensity.entries.forEach { level ->
                                FilterChip(
                                    selected = intensity == level,
                                    onClick = { intensity = level },
                                    label = { Text(level.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AiHealthyColors.AccentBlueContainer,
                                        selectedLabelColor = AiHealthyColors.OnAccentBlueContainer
                                    )
                                )
                            }
                        }
                    }
                }

                item {
                    Column(
                        modifier = Modifier.staggeredEntrance(clockProvider = { entranceClock.value }, index = 4, liftPx = liftPx),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Ngày tập (chặn ngày tương lai)",
                            style = MaterialTheme.typography.titleSmall,
                            color = AiHealthyColors.TextPrimary
                        )
                        val dateInteraction = remember { MutableInteractionSource() }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .pressScale(dateInteraction, pressedScale = 0.98f)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(
                                    interactionSource = dateInteraction,
                                    indication = ripple(),
                                    onClick = { showDatePicker = true }
                                ),
                            shape = RoundedCornerShape(16.dp),
                            color = AiHealthyColors.Surface,
                            border = BorderStroke(1.dp, AiHealthyColors.Border)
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
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CalendarToday,
                                        contentDescription = null,
                                        tint = AiHealthyColors.AccentBlueDark,
                                        modifier = Modifier.size(19.dp)
                                    )
                                    Text(
                                        text = ValidationRules.formatFullDate(workoutDateIso),
                                        style = MaterialTheme.typography.bodyLarge.tabular(),
                                        color = AiHealthyColors.TextPrimary
                                    )
                                }
                                Text(
                                    text = "Đổi ngày",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AiHealthyColors.PrimaryDark
                                )
                            }
                        }
                    }
                }

                item {
                    InfoCard(
                        modifier = Modifier.staggeredEntrance(clockProvider = { entranceClock.value }, index = 5, liftPx = liftPx),
                        containerColor = AiHealthyColors.SurfaceLow,
                        borderColor = AiHealthyColors.Border
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(AiHealthyColors.AccentBlueContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MonitorWeight,
                                        contentDescription = null,
                                        tint = AiHealthyColors.AccentBlueDark,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Cân nặng tham chiếu (tự động)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = AiHealthyColors.TextSecondary
                                    )
                                    Text(
                                        text = resolvedWeightKg?.let {
                                            "${String.format(Locale.US, "%.1f", it)} kg"
                                        } ?: "Chưa có dữ liệu",
                                        style = MaterialTheme.typography.titleMedium.tabular(),
                                        color = if (resolvedWeightKg != null) AiHealthyColors.TextPrimary else AiHealthyColors.Warning
                                    )
                                }
                            }
                            Text(
                                text = "BR-005",
                                style = MaterialTheme.typography.labelSmall,
                                color = AiHealthyColors.TextMuted
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Hệ thống tự tra cứu bản ghi cân nặng gần nhất tính đến ngày tập để đảm bảo lịch sử không bị sai lệch hồi tố.",
                            style = MaterialTheme.typography.bodySmall,
                            color = AiHealthyColors.TextSecondary
                        )
                    }
                }

                item {
                    Column(
                        modifier = Modifier.staggeredEntrance(clockProvider = { entranceClock.value }, index = 6, liftPx = liftPx)
                    ) {
                        AppTextField(
                            value = timeLabel,
                            onValueChange = { timeLabel = it },
                            label = "Giờ thực hiện",
                            placeholder = "Ví dụ: 18:00"
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun WorkoutDetailPreview() {
    AiHealthyTheme {
        WorkoutDetailScreen(
            catalog = DemoUiDataSource.exerciseCatalog,
            initialExercise = DemoUiDataSource.exerciseCatalog.first(),
            weightRecords = DemoUiDataSource.sampleWeightHistory,
            onBack = {},
            onSaveWorkout = { _, _, _, _, _, _ -> }
        )
    }
}
