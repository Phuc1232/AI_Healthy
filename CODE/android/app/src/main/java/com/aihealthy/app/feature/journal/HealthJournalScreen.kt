package com.aihealthy.app.feature.journal

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import com.aihealthy.app.core.components.AiHealthyBackground
import com.aihealthy.app.core.components.AppTopBar
import com.aihealthy.app.core.components.BannerTone
import com.aihealthy.app.core.components.DateSelector
import com.aihealthy.app.core.components.EmptyState
import com.aihealthy.app.core.components.InfoCard
import com.aihealthy.app.core.components.InlineBanner
import com.aihealthy.app.core.components.ScreenWorld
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

@Composable
fun HealthJournalScreen(
    dateLabel: String,
    entries: List<JournalEntry>,
    onBack: () -> Unit,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onEntryClick: (JournalEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    var filter by remember { mutableStateOf(JournalFilter.ALL) }
    val filteredEntries = remember(filter, entries) {
        when (filter) {
            JournalFilter.ALL -> entries
            JournalFilter.FOOD -> entries.filter { it.type == JournalEntryType.FOOD }
            JournalFilter.ACTIVITY -> entries.filter { it.type == JournalEntryType.ACTIVITY }
        }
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
            item {
                DateSelector(
                    dateLabel = dateLabel,
                    onPreviousDay = onPreviousDay,
                    onNextDay = onNextDay
                )
            }

            item {
                InlineBanner(
                    message = "Lịch sử giữ nguyên snapshot ngày (Base TDEE, cân nặng tham chiếu, eat-back ratio tại thời điểm ghi nhận).",
                    tone = BannerTone.INFO
                )
            }

            item {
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
                item {
                    EmptyState(
                        icon = Icons.Rounded.History,
                        title = "Chưa có hoạt động trong ngày",
                        description = "Các bữa ăn đã xác nhận và buổi tập bạn ghi nhận sẽ xuất hiện tại đây."
                    )
                }
            } else {
                items(filteredEntries, key = { it.id }) { entry ->
                    val isFood = entry.type == JournalEntryType.FOOD
                    InfoCard(
                        modifier = Modifier.animateItem(),
                        contentPadding = PaddingValues(14.dp),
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
                            Text(
                                text = if (isFood) "+${entry.kcal}" else "−${entry.kcal}",
                                style = MaterialTheme.typography.titleMedium.tabular(),
                                color = if (isFood) AiHealthyColors.TextPrimary else AiHealthyColors.AccentBlueDark
                            )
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
            onBack = {},
            onPreviousDay = {},
            onNextDay = {},
            onEntryClick = {}
        )
    }
}
