package com.aihealthy.app.feature.progress

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aihealthy.app.core.components.AiHealthyBackground
import com.aihealthy.app.core.components.AppTextField
import com.aihealthy.app.core.components.ConfirmDialog
import com.aihealthy.app.core.components.EnergyStatsBarChart
import com.aihealthy.app.core.components.EstimatedBadge
import com.aihealthy.app.core.components.InfoCard
import com.aihealthy.app.core.components.PastOrTodayDatePickerDialog
import com.aihealthy.app.core.components.PrimaryButton
import com.aihealthy.app.core.components.ScreenWorld
import com.aihealthy.app.core.components.SectionHeader
import com.aihealthy.app.core.components.WeightTrendChart
import com.aihealthy.app.core.design.colors.AiHealthyColors
import com.aihealthy.app.core.design.dimensions.AiHealthySpacing
import com.aihealthy.app.core.design.motion.AiHealthyMotion
import com.aihealthy.app.core.design.motion.pressScale
import com.aihealthy.app.core.design.motion.staggeredEntrance
import com.aihealthy.app.core.design.theme.AiHealthyTheme
import com.aihealthy.app.core.design.typography.tabular
import com.aihealthy.app.data.demo.DemoUiDataSource
import com.aihealthy.app.domain.model.EnergyStatEntry
import com.aihealthy.app.domain.model.FitnessGoal
import com.aihealthy.app.domain.model.WeightRecord
import com.aihealthy.app.domain.usecase.EnergyCalculations
import com.aihealthy.app.domain.usecase.ValidationRules
import java.util.Locale
import kotlinx.coroutines.launch
import kotlin.math.abs

private enum class ProgressTab(val label: String) {
    WEIGHT("Cân nặng"),
    ENERGY("Năng lượng")
}

private enum class ProgressRange(val label: String) {
    ONE_WEEK("1W"),
    ONE_MONTH("1M"),
    THREE_MONTHS("3M")
}

private enum class EnergyStatsRange(val label: String) {
    WEEK("Tuần"),
    MONTH("Tháng")
}

private data class PendingDeltaConfirmation(
    val editingId: String?,
    val weightKg: Double,
    val isoDate: String,
    val note: String?,
    val adjacentKg: Double
)

@Composable
fun ProgressScreen(
    goal: FitnessGoal,
    targetWeightKg: Double,
    records: List<WeightRecord>,
    weeklyEnergyStats: List<EnergyStatEntry> = emptyList(),
    monthlyEnergyStats: List<EnergyStatEntry> = emptyList(),
    onAddWeightRecord: (weightKg: Double, isoDate: String, note: String?) -> Unit,
    onEditWeightRecord: (id: String, weightKg: Double, isoDate: String, note: String?) -> Unit = { _, _, _, _ -> },
    onDeleteWeightRecord: (WeightRecord) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(ProgressTab.WEIGHT) }
    var selectedRange by remember { mutableStateOf(ProgressRange.THREE_MONTHS) }
    var selectedEnergyRange by remember { mutableStateOf(EnergyStatsRange.WEEK) }
    var selectedBarIndex by remember { mutableIntStateOf(6) }

    var showWeightDialog by remember { mutableStateOf(false) }
    var editingRecord by remember { mutableStateOf<WeightRecord?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var selectedIsoDate by remember { mutableStateOf(ValidationRules.todayIso()) }
    var weightInput by remember { mutableStateOf("") }
    var noteInput by remember { mutableStateOf("") }
    var inputError by remember { mutableStateOf<String?>(null) }
    var pendingDelete by remember { mutableStateOf<WeightRecord?>(null) }
    var pendingDeltaConfirm by remember { mutableStateOf<PendingDeltaConfirmation?>(null) }

    val sortedRecords = remember(records) { records.sortedBy { it.isoDate } }
    val latestWeight = sortedRecords.lastOrNull()?.weightKg
    val diffToTarget = latestWeight?.let { it - targetWeightKg }
    val chartRecords = remember(selectedRange, sortedRecords) {
        when (selectedRange) {
            ProgressRange.ONE_WEEK -> sortedRecords.takeLast(2)
            ProgressRange.ONE_MONTH -> sortedRecords.takeLast(4)
            ProgressRange.THREE_MONTHS -> sortedRecords
        }
    }

    val activeEnergyEntries = remember(selectedEnergyRange, weeklyEnergyStats, monthlyEnergyStats) {
        when (selectedEnergyRange) {
            EnergyStatsRange.WEEK -> weeklyEnergyStats
            EnergyStatsRange.MONTH -> monthlyEnergyStats
        }
    }
    val energySummary = remember(activeEnergyEntries) {
        EnergyCalculations.summarizeEnergyStats(activeEnergyEntries)
    }

    fun openAddDialog() {
        editingRecord = null
        weightInput = latestWeight?.let { String.format(Locale.US, "%.1f", it) }.orEmpty()
        selectedIsoDate = ValidationRules.todayIso()
        noteInput = ""
        inputError = null
        showWeightDialog = true
    }

    fun openEditDialog(record: WeightRecord) {
        editingRecord = record
        weightInput = String.format(Locale.US, "%.1f", record.weightKg)
        selectedIsoDate = record.isoDate
        noteInput = record.note.orEmpty()
        inputError = null
        showWeightDialog = true
    }

    fun commitWeight(editingId: String?, kg: Double, isoDate: String, note: String?) {
        if (editingId == null) {
            onAddWeightRecord(kg, isoDate, note)
        } else {
            onEditWeightRecord(editingId, kg, isoDate, note)
        }
        weightInput = ""
        noteInput = ""
        editingRecord = null
        inputError = null
        showWeightDialog = false
    }

    if (showDatePicker) {
        PastOrTodayDatePickerDialog(
            initialIsoDate = selectedIsoDate,
            onDateSelected = { picked -> selectedIsoDate = picked },
            onDismiss = { showDatePicker = false }
        )
    }

    pendingDelete?.let { rec ->
        ConfirmDialog(
            title = "Xóa bản ghi cân nặng?",
            message = "Xóa bản ghi ${String.format(Locale.US, "%.1f", rec.weightKg)} kg ngày ${rec.dateLabel}. Các buổi tập tham chiếu ngày này có thể cần kiểm tra lại.",
            confirmLabel = "Xóa bản ghi",
            isDestructive = true,
            onConfirm = {
                onDeleteWeightRecord(rec)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }

    pendingDeltaConfirm?.let { pending ->
        val delta = abs(pending.weightKg - pending.adjacentKg)
        ConfirmDialog(
            title = "Cân nặng thay đổi đột ngột",
            message = "Giá trị mới (${String.format(Locale.US, "%.1f", pending.weightKg)} kg) chênh lệch ${String.format(Locale.US, "%.1f", delta)} kg so với bản ghi liền kề (${String.format(Locale.US, "%.1f", pending.adjacentKg)} kg). Bạn có chắc muốn lưu không?",
            confirmLabel = "Vẫn lưu",
            isDestructive = false,
            onConfirm = {
                commitWeight(pending.editingId, pending.weightKg, pending.isoDate, pending.note)
                pendingDeltaConfirm = null
            },
            onDismiss = { pendingDeltaConfirm = null }
        )
    }

    if (showWeightDialog) {
        val isEditing = editingRecord != null
        AlertDialog(
            onDismissRequest = { showWeightDialog = false },
            containerColor = AiHealthyColors.Surface,
            title = {
                Text(
                    text = if (isEditing) "Chỉnh sửa cân nặng" else "Cập nhật cân nặng",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { showDatePicker = true },
                        shape = RoundedCornerShape(14.dp),
                        color = AiHealthyColors.SurfaceLow,
                        border = BorderStroke(1.dp, AiHealthyColors.Border)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarToday,
                                    contentDescription = null,
                                    tint = AiHealthyColors.PrimaryDark,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = ValidationRules.formatFullDate(selectedIsoDate),
                                    style = MaterialTheme.typography.bodyMedium.tabular(),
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
                    AppTextField(
                        value = weightInput,
                        onValueChange = {
                            weightInput = it
                            inputError = null
                        },
                        label = "Cân nặng (kg)",
                        placeholder = "Ví dụ: 57.2",
                        supportingText = "Giới hạn hợp lệ: ${ValidationRules.WEIGHT_KG_MIN.toInt()} – ${ValidationRules.WEIGHT_KG_MAX.toInt()} kg",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        errorMessage = inputError
                    )
                    AppTextField(
                        value = noteInput,
                        onValueChange = { noteInput = it },
                        label = "Ghi chú (không bắt buộc)",
                        placeholder = "Ví dụ: Cân buổi sáng"
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = weightInput.replace(",", ".").toDoubleOrNull()
                        val error = ValidationRules.validateWeightKg(parsed)
                        if (error != null || parsed == null) {
                            inputError = error
                            return@Button
                        }
                        val note = noteInput.trim().ifBlank { null }
                        val editingId = editingRecord?.id
                        val adjacent = ValidationRules.findAdjacentWeightKg(
                            records = sortedRecords,
                            targetDateIso = selectedIsoDate,
                            excludeRecordId = editingId
                        )
                        if (ValidationRules.exceedsWeightDeltaWarning(parsed, adjacent) && adjacent != null) {
                            pendingDeltaConfirm = PendingDeltaConfirmation(
                                editingId = editingId,
                                weightKg = parsed,
                                isoDate = selectedIsoDate,
                                note = note,
                                adjacentKg = adjacent
                            )
                        } else {
                            commitWeight(editingId, parsed, selectedIsoDate, note)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AiHealthyColors.Primary,
                        contentColor = AiHealthyColors.OnPrimary
                    )
                ) {
                    Text(if (isEditing) "Lưu thay đổi" else "Lưu bản ghi")
                }
            },
            dismissButton = {
                TextButton(onClick = { showWeightDialog = false }) {
                    Text("Hủy", color = AiHealthyColors.TextSecondary)
                }
            }
        )
    }

    val entranceClock = remember { Animatable(0f) }
    val counterMount = remember { Animatable(0f) }
    val liftPx = with(LocalDensity.current) { 14.dp.toPx() }
    LaunchedEffect(Unit) {
        launch {
            entranceClock.snapTo(0f)
            entranceClock.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 660, easing = LinearEasing)
            )
        }
        launch {
            counterMount.snapTo(0f)
            counterMount.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 600, easing = AiHealthyMotion.EmphasizedEasing)
            )
        }
    }

    AiHealthyBackground(world = ScreenWorld.PROGRESS, modifier = modifier) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = AiHealthySpacing.ScreenHorizontal,
                end = AiHealthySpacing.ScreenHorizontal,
                top = 16.dp,
                bottom = 148.dp
            ),
            verticalArrangement = Arrangement.spacedBy(AiHealthySpacing.Lg)
        ) {
            item {
                Column(
                    modifier = Modifier.staggeredEntrance(
                        clockProvider = { entranceClock.value },
                        index = 0,
                        liftPx = liftPx
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column {
                        Text(
                            text = "Tiến trình",
                            style = MaterialTheme.typography.headlineMedium,
                            color = AiHealthyColors.TextPrimary
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (activeTab == ProgressTab.WEIGHT) {
                                "Theo dõi xu hướng cân nặng theo nhịp độ bền vững"
                            } else {
                                "Thống kê năng lượng nạp & tiêu hao (ước tính)"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = AiHealthyColors.TextSecondary
                        )
                    }

                    // Clean Segmented Toggle: Cân nặng | Năng lượng (FR-027 / UC-06)
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = AiHealthyColors.Surface.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, AiHealthyColors.Border)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ProgressTab.entries.forEach { tab ->
                                val selected = activeTab == tab
                                val interaction = remember { MutableInteractionSource() }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .pressScale(interaction, pressedScale = 0.96f)
                                        .clip(RoundedCornerShape(100.dp))
                                        .background(
                                            if (selected) AiHealthyColors.PrimaryContainer else Color.Transparent
                                        )
                                        .clickable(
                                            interactionSource = interaction,
                                            indication = ripple(),
                                            onClick = { activeTab = tab }
                                        )
                                        .padding(vertical = 9.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) AiHealthyColors.PrimaryDark else AiHealthyColors.TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                AnimatedContent(
                    targetState = activeTab,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                    label = "progressTabContent"
                ) { tab ->
                    Column(verticalArrangement = Arrangement.spacedBy(AiHealthySpacing.Lg)) {
                        if (tab == ProgressTab.WEIGHT) {
                            val cardShape = RoundedCornerShape(AiHealthySpacing.CardRadius)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(cardShape)
                                        .background(
                                            brush = Brush.verticalGradient(
                                                colors = listOf(
                                                    Color.White.copy(alpha = 0.96f),
                                                    AiHealthyColors.PrimaryContainer.copy(alpha = 0.72f)
                                                )
                                            )
                                        )
                                        .border(1.dp, AiHealthyColors.Primary.copy(alpha = 0.25f), cardShape)
                                        .padding(AiHealthySpacing.CardPadding)
                                ) {
                                    Text(
                                        "Mới nhất",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AiHealthyColors.OnPrimaryContainer.copy(alpha = 0.85f)
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = latestWeight?.let {
                                            "${String.format(Locale.US, "%.1f", it * counterMount.value)} kg"
                                        } ?: "—",
                                        style = MaterialTheme.typography.headlineSmall.tabular(),
                                        color = AiHealthyColors.TextPrimary
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        goal.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = AiHealthyColors.PrimaryDark
                                    )
                                }
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(cardShape)
                                        .background(
                                            brush = Brush.verticalGradient(
                                                colors = listOf(
                                                    Color.White.copy(alpha = 0.96f),
                                                    AiHealthyColors.ProgressSunGlow.copy(alpha = 0.95f)
                                                )
                                            )
                                        )
                                        .border(1.dp, AiHealthyColors.AccentYellow.copy(alpha = 0.45f), cardShape)
                                        .padding(AiHealthySpacing.CardPadding)
                                ) {
                                    Text(
                                        "Mục tiêu",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AiHealthyColors.OnAccentYellowContainer.copy(alpha = 0.85f)
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "${String.format(Locale.US, "%.1f", targetWeightKg * counterMount.value)} kg",
                                        style = MaterialTheme.typography.headlineSmall.tabular(),
                                        color = AiHealthyColors.TextPrimary
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = diffToTarget?.let {
                                            if (abs(it) < 0.05) "Đang ở mức mục tiêu"
                                            else "Cách ${String.format(Locale.US, "%.1f", abs(it))} kg"
                                        } ?: "Chưa có dữ liệu",
                                        style = MaterialTheme.typography.labelSmall.tabular(),
                                        fontWeight = FontWeight.SemiBold,
                                        color = AiHealthyColors.OnAccentYellowContainer
                                    )
                                }
                            }

                            InfoCard(
                                modifier = Modifier.animateContentSize(animationSpec = AiHealthyMotion.progressSpring())
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Biểu đồ cân nặng",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = AiHealthyColors.TextPrimary
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        ProgressRange.entries.forEach { range ->
                                            FilterChip(
                                                selected = selectedRange == range,
                                                onClick = { selectedRange = range },
                                                label = { Text(range.label) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = AiHealthyColors.PrimaryContainer,
                                                    selectedLabelColor = AiHealthyColors.OnPrimaryContainer
                                                )
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                                WeightTrendChart(
                                    records = chartRecords,
                                    targetWeightKg = targetWeightKg
                                )
                            }

                            PrimaryButton(
                                text = "Cập nhật cân nặng",
                                leadingIcon = Icons.Rounded.Add,
                                onClick = ::openAddDialog
                            )

                            SectionHeader(title = "Lịch sử cân nặng (${sortedRecords.size})")

                            InfoCard(
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                modifier = Modifier.animateContentSize(animationSpec = AiHealthyMotion.progressSpring())
                            ) {
                                val reversed = sortedRecords.reversed()
                                if (reversed.isEmpty()) {
                                    Text(
                                        text = "Chưa có bản ghi cân nặng nào. Chạm \"Cập nhật cân nặng\" để bắt đầu theo dõi.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = AiHealthyColors.TextSecondary,
                                        modifier = Modifier.padding(vertical = 10.dp)
                                    )
                                } else {
                                    reversed.forEachIndexed { idx, record ->
                                        val rowInteraction = remember { MutableInteractionSource() }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .pressScale(rowInteraction, pressedScale = 0.98f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable(
                                                    interactionSource = rowInteraction,
                                                    indication = ripple(),
                                                    onClick = { openEditDialog(record) }
                                                )
                                                .padding(vertical = 8.dp, horizontal = 2.dp),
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
                                                        .size(8.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (idx == 0) AiHealthyColors.Primary else AiHealthyColors.Border
                                                        )
                                                )
                                                Column {
                                                    Text(
                                                        text = record.dateLabel,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = AiHealthyColors.TextPrimary
                                                    )
                                                    if (!record.note.isNullOrBlank()) {
                                                        Text(
                                                            text = record.note,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = AiHealthyColors.TextSecondary
                                                        )
                                                    }
                                                }
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = "${String.format(Locale.US, "%.1f", record.weightKg)} kg",
                                                    style = MaterialTheme.typography.titleMedium.tabular(),
                                                    color = if (idx == 0) AiHealthyColors.PrimaryDark else AiHealthyColors.TextPrimary
                                                )
                                                IconButton(
                                                    onClick = { openEditDialog(record) },
                                                    modifier = Modifier.size(34.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Edit,
                                                        contentDescription = "Sửa bản ghi ${record.dateLabel}",
                                                        tint = AiHealthyColors.TextMuted,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                                IconButton(
                                                    onClick = { pendingDelete = record },
                                                    modifier = Modifier.size(34.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.DeleteOutline,
                                                        contentDescription = "Xóa bản ghi ${record.dateLabel}",
                                                        tint = AiHealthyColors.Error.copy(alpha = 0.78f),
                                                        modifier = Modifier.size(17.dp)
                                                    )
                                                }
                                            }
                                        }
                                        if (idx < reversed.lastIndex) {
                                            HorizontalDivider(color = AiHealthyColors.Border)
                                        }
                                    }
                                }
                            }
                        } else {
                            // ENERGY STATS TAB (FR-027 / UC-06: GET /dashboard/stats?range=week|month)
                            val cardShape = RoundedCornerShape(AiHealthySpacing.CardRadius)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(cardShape)
                                        .background(
                                            brush = Brush.verticalGradient(
                                                colors = listOf(
                                                    Color.White.copy(alpha = 0.96f),
                                                    AiHealthyColors.PrimaryContainer.copy(alpha = 0.74f)
                                                )
                                            )
                                        )
                                        .border(1.dp, AiHealthyColors.Primary.copy(alpha = 0.25f), cardShape)
                                        .padding(AiHealthySpacing.CardPadding)
                                ) {
                                    Text(
                                        text = "TB đã nạp",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AiHealthyColors.OnPrimaryContainer.copy(alpha = 0.85f)
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "${energySummary.avgIntakeKcal} kcal",
                                        style = MaterialTheme.typography.headlineSmall.tabular(),
                                        color = AiHealthyColors.TextPrimary
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "Mục tiêu ~${energySummary.avgTargetKcal}",
                                        style = MaterialTheme.typography.labelSmall.tabular(),
                                        fontWeight = FontWeight.SemiBold,
                                        color = AiHealthyColors.PrimaryDark
                                    )
                                }
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(cardShape)
                                        .background(
                                            brush = Brush.linearGradient(
                                                colors = listOf(
                                                    AiHealthyColors.AccentBlueContainer,
                                                    Color.White.copy(alpha = 0.95f),
                                                    AiHealthyColors.ActivityLavenderGlow.copy(alpha = 0.88f)
                                                )
                                            )
                                        )
                                        .border(1.dp, AiHealthyColors.AccentBlue.copy(alpha = 0.34f), cardShape)
                                        .padding(AiHealthySpacing.CardPadding)
                                ) {
                                    Text(
                                        text = "TB tiêu hao",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AiHealthyColors.OnAccentBlueContainer.copy(alpha = 0.85f)
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "${energySummary.avgDynamicTdeeKcal} kcal",
                                        style = MaterialTheme.typography.headlineSmall.tabular(),
                                        color = AiHealthyColors.TextPrimary
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "Tập ~${energySummary.avgExerciseBurnKcal} / ngày",
                                        style = MaterialTheme.typography.labelSmall.tabular(),
                                        fontWeight = FontWeight.SemiBold,
                                        color = AiHealthyColors.AccentBlueDark
                                    )
                                }
                            }

                            InfoCard(
                                modifier = Modifier.animateContentSize(animationSpec = AiHealthyMotion.progressSpring())
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Biểu đồ năng lượng",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = AiHealthyColors.TextPrimary
                                        )
                                        Text(
                                            text = "Chênh lệch TB: ${if (energySummary.avgNetBalanceKcal > 0) "+" else ""}${energySummary.avgNetBalanceKcal} kcal/ngày",
                                            style = MaterialTheme.typography.bodySmall.tabular(),
                                            color = AiHealthyColors.TextSecondary
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        EnergyStatsRange.entries.forEach { range ->
                                            FilterChip(
                                                selected = selectedEnergyRange == range,
                                                onClick = {
                                                    selectedEnergyRange = range
                                                    selectedBarIndex = when (range) {
                                                        EnergyStatsRange.WEEK -> (weeklyEnergyStats.lastIndex).coerceAtLeast(0)
                                                        EnergyStatsRange.MONTH -> (monthlyEnergyStats.lastIndex).coerceAtLeast(0)
                                                    }
                                                },
                                                label = { Text(range.label) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = AiHealthyColors.AccentBlueContainer,
                                                    selectedLabelColor = AiHealthyColors.OnAccentBlueContainer
                                                )
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                                EnergyStatsBarChart(
                                    entries = activeEnergyEntries,
                                    selectedIndex = selectedBarIndex,
                                    onSelectIndex = { selectedBarIndex = it }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (selectedEnergyRange == EnergyStatsRange.WEEK) {
                                        "Chi tiết 7 ngày gần nhất"
                                    } else {
                                        "Chi tiết 4 tuần gần nhất"
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = AiHealthyColors.TextPrimary
                                )
                                EstimatedBadge(label = "Ước tính")
                            }

                            InfoCard(
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                modifier = Modifier.animateContentSize(animationSpec = AiHealthyMotion.progressSpring())
                            ) {
                                val reversed = activeEnergyEntries.reversed()
                                reversed.forEachIndexed { idx, entry ->
                                    val net = entry.netBalanceKcal
                                    val statusColor = if (net <= 0) AiHealthyColors.PrimaryDark else AiHealthyColors.OnAccentCoralContainer
                                    val statusBg = if (net <= 0) AiHealthyColors.PrimaryContainer else AiHealthyColors.AccentCoralContainer
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = entry.label,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = AiHealthyColors.TextPrimary
                                            )
                                            Text(
                                                text = "Nạp ${entry.intakeKcal} · Tiêu ${entry.dynamicTdeeKcal} kcal",
                                                style = MaterialTheme.typography.bodySmall.tabular(),
                                                color = AiHealthyColors.TextSecondary
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(100.dp))
                                                .background(statusBg)
                                                .padding(horizontal = 9.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "${if (net > 0) "+" else ""}$net kcal",
                                                style = MaterialTheme.typography.labelSmall.tabular(),
                                                fontWeight = FontWeight.SemiBold,
                                                color = statusColor
                                            )
                                        }
                                    }
                                    if (idx < reversed.lastIndex) {
                                        HorizontalDivider(color = AiHealthyColors.Border)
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

@Preview(showBackground = true)
@Composable
private fun ProgressScreenPreview() {
    AiHealthyTheme {
        ProgressScreen(
            goal = FitnessGoal.LOSE_WEIGHT,
            targetWeightKg = 54.0,
            records = DemoUiDataSource.sampleWeightHistory,
            weeklyEnergyStats = DemoUiDataSource.sampleWeeklyEnergyStats,
            monthlyEnergyStats = DemoUiDataSource.sampleMonthlyEnergyStats,
            onAddWeightRecord = { _, _, _ -> }
        )
    }
}
