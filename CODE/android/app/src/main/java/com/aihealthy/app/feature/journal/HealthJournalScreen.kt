package com.aihealthy.app.feature.journal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aihealthy.app.core.components.AiHealthyBackground
import com.aihealthy.app.core.components.AppTopBar
import com.aihealthy.app.core.components.BannerTone
import com.aihealthy.app.core.components.ConfirmDialog
import com.aihealthy.app.core.components.DateSelector
import com.aihealthy.app.core.components.EmptyState
import com.aihealthy.app.core.components.InfoCard
import com.aihealthy.app.core.components.InlineBanner
import com.aihealthy.app.core.components.ScreenWorld
import com.aihealthy.app.core.components.SecondaryButton
import com.aihealthy.app.core.design.colors.AiHealthyColors
import com.aihealthy.app.core.design.dimensions.AiHealthySpacing
import com.aihealthy.app.core.design.theme.AiHealthyTheme
import com.aihealthy.app.core.design.typography.tabular
import com.aihealthy.app.data.demo.DemoUiDataSource
import com.aihealthy.app.domain.model.JournalEntry
import com.aihealthy.app.domain.model.JournalEntryType

private enum class JournalFilter(val label: String) {
    ALL("Tất cả"),
    FOOD("Ăn uống"),
    ACTIVITY("Vận động")
}

/**
 * Health Journal timeline screen (SRS UC-07: GET /journal?page=0&size=20).
 * Supports signed energy delta display (`kcalDelta`), inline edit/delete with confirmation,
 * and pagination controls (`hasMore`, `isLoadingMore`, `onLoadMore`).
 */
@Composable
fun HealthJournalScreen(
    dateLabel: String,
    entries: List<JournalEntry>,
    hasMore: Boolean = false,
    isLoadingMore: Boolean = false,
    onLoadMore: () -> Unit = {},
    onBack: () -> Unit,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onEntryClick: (JournalEntry) -> Unit,
    onDeleteEntry: ((JournalEntry) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var filter by remember { mutableStateOf(JournalFilter.ALL) }
    var pendingDelete by remember { mutableStateOf<JournalEntry?>(null) }

    val filteredEntries = remember(filter, entries) {
        when (filter) {
            JournalFilter.ALL -> entries
            JournalFilter.FOOD -> entries.filter { it.type == JournalEntryType.FOOD }
            JournalFilter.ACTIVITY -> entries.filter { it.type == JournalEntryType.ACTIVITY }
        }
    }

    pendingDelete?.let { entry ->
        ConfirmDialog(
            title = "Xóa mục nhật ký?",
            message = "Xóa \"${entry.title}\" khỏi nhật ký ngày $dateLabel. Tổng năng lượng ngày sẽ được cập nhật lại.",
            confirmLabel = "Xóa mục",
            isDestructive = true,
            onConfirm = {
                onDeleteEntry?.invoke(entry)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }

    AiHealthyBackground(world = ScreenWorld.JOURNAL, modifier = modifier) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            topBar = {
                AppTopBar(
                    title = "Nhật ký sức khỏe",
                    subtitle = "Dòng thời gian ăn uống và vận động",
                    onBackClick = onBack,
                    containerColor = Color.Transparent
                )
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(horizontal = AiHealthySpacing.ScreenHorizontal, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "date_selector", contentType = "date_selector") {
                    DateSelector(
                        dateLabel = dateLabel,
                        onPreviousDay = onPreviousDay,
                        onNextDay = onNextDay
                    )
                }

                item(key = "snapshot_banner", contentType = "banner") {
                    InlineBanner(
                        message = "Lịch sử giữ nguyên snapshot ngày (Base TDEE, cân nặng tham chiếu, eat-back ratio tại thời điểm ghi nhận).",
                        tone = BannerTone.INFO
                    )
                }

                item(key = "filters", contentType = "filters") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        JournalFilter.entries.forEach { option ->
                            FilterChip(
                                selected = filter == option,
                                onClick = { filter = option },
                                label = { Text(option.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AiHealthyColors.PrimaryContainer,
                                    selectedLabelColor = AiHealthyColors.OnPrimaryContainer
                                )
                            )
                        }
                    }
                }

                if (filteredEntries.isEmpty()) {
                    item(key = "empty", contentType = "empty") {
                        EmptyState(
                            icon = Icons.Rounded.History,
                            title = "Chưa có hoạt động trong ngày",
                            description = "Các bữa ăn đã xác nhận và buổi tập bạn ghi nhận sẽ xuất hiện tại đây."
                        )
                    }
                } else {
                    items(
                        items = filteredEntries,
                        key = { it.id },
                        contentType = { "journal_entry" }
                    ) { entry ->
                        val isPositive = entry.kcalDelta >= 0
                        val isFood = entry.type == JournalEntryType.FOOD
                        val deltaText = if (entry.kcalDelta > 0) "+${entry.kcalDelta}" else if (entry.kcalDelta < 0) "−${entry.kcal}" else "0"
                        InfoCard(
                            modifier = Modifier.animateItem(),
                            contentPadding = PaddingValues(start = 14.dp, top = 12.dp, bottom = 12.dp, end = if (onDeleteEntry != null) 6.dp else 14.dp),
                            onClick = { onEntryClick(entry) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isFood) AiHealthyColors.PrimaryContainer else AiHealthyColors.AccentBlueContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isFood) Icons.Rounded.Restaurant else Icons.AutoMirrored.Rounded.DirectionsRun,
                                        contentDescription = null,
                                        tint = if (isFood) AiHealthyColors.PrimaryDark else AiHealthyColors.AccentBlueDark,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${entry.timeLabel} · ${entry.type.label}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AiHealthyColors.TextSecondary
                                    )
                                    Text(
                                        text = entry.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = AiHealthyColors.TextPrimary
                                    )
                                    Text(
                                        text = entry.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AiHealthyColors.TextSecondary
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = deltaText,
                                        style = MaterialTheme.typography.titleMedium.tabular(),
                                        color = if (isPositive) AiHealthyColors.TextPrimary else AiHealthyColors.AccentBlueDark
                                    )
                                    if (onDeleteEntry != null) {
                                        IconButton(
                                            onClick = { pendingDelete = entry },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "Xóa ${entry.title}",
                                                tint = AiHealthyColors.Error.copy(alpha = 0.78f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (hasMore || isLoadingMore) {
                        item(key = "pagination_footer", contentType = "pagination") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isLoadingMore) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        strokeWidth = 2.4.dp,
                                        color = AiHealthyColors.Primary
                                    )
                                } else {
                                    SecondaryButton(
                                        text = "Tải thêm nhật ký",
                                        onClick = onLoadMore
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

@Preview(showBackground = true)
@Composable
private fun HealthJournalPreview() {
    AiHealthyTheme {
        HealthJournalScreen(
            dateLabel = "Hôm nay, 19/12",
            entries = DemoUiDataSource.sampleJournalEntries,
            hasMore = true,
            onBack = {},
            onPreviousDay = {},
            onNextDay = {},
            onEntryClick = {},
            onDeleteEntry = {}
        )
    }
}
