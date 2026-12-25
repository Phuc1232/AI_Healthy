package com.aihealthy.app.feature.profile

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aihealthy.app.core.components.AiHealthyBackground
import com.aihealthy.app.core.components.ConfirmDialog
import com.aihealthy.app.core.components.InfoCard
import com.aihealthy.app.core.components.MascotIllustration
import com.aihealthy.app.core.components.MascotType
import com.aihealthy.app.core.components.ScreenWorld
import com.aihealthy.app.core.components.SecondaryButton
import com.aihealthy.app.core.design.colors.AiHealthyColors
import com.aihealthy.app.core.design.dimensions.AiHealthySpacing
import com.aihealthy.app.core.design.motion.pressScale
import com.aihealthy.app.core.design.motion.staggeredEntrance
import com.aihealthy.app.core.design.theme.AiHealthyTheme
import com.aihealthy.app.core.design.typography.tabular
import com.aihealthy.app.data.demo.DemoUiDataSource
import com.aihealthy.app.domain.model.CalorieFloorMode
import com.aihealthy.app.domain.model.UserProfile
import com.aihealthy.app.domain.usecase.EnergyCalculations
import kotlin.math.roundToInt

@Composable
fun ProfileScreen(
    profile: UserProfile,
    appVersion: String,
    onEditProfile: () -> Unit,
    onOpenAiCoach: () -> Unit,
    onEatBackRatioChanged: (Double) -> Unit,
    onCalorieFloorModeChanged: (CalorieFloorMode) -> Unit,
    onAiConsentChanged: (Boolean) -> Unit,
    onLogout: () -> Unit,
    onDeleteAccount: () -> Unit = {},
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var showLogoutConfirm by remember { mutableStateOf(false) }
    var showDeleteStep1 by remember { mutableStateOf(false) }
    var showDeleteStep2 by remember { mutableStateOf(false) }

    if (showLogoutConfirm) {
        ConfirmDialog(
            title = "Đăng xuất tài khoản?",
            message = "Dữ liệu đã lưu trên máy chủ vẫn được giữ nguyên. Bạn sẽ cần đăng nhập lại để đồng bộ và dùng AI.",
            confirmLabel = "Đăng xuất",
            isDestructive = true,
            onConfirm = {
                showLogoutConfirm = false
                onLogout()
            },
            onDismiss = { showLogoutConfirm = false }
        )
    }

    if (showDeleteStep1) {
        ConfirmDialog(
            title = "Xóa vĩnh viễn tài khoản?",
            message = "Theo chính sách quyền riêng tư (NFR-020), toàn bộ hồ sơ, nhật ký bữa ăn, buổi tập, lịch sử cân nặng, hội thoại AI và ảnh món ăn đã lưu sẽ bị xóa đồng thời khỏi hệ thống.",
            confirmLabel = "Tiếp tục",
            isDestructive = true,
            onConfirm = {
                showDeleteStep1 = false
                showDeleteStep2 = true
            },
            onDismiss = { showDeleteStep1 = false }
        )
    }

    if (showDeleteStep2) {
        ConfirmDialog(
            title = "Xác nhận lần cuối",
            message = "Hành động này không thể hoàn tác. Bạn chắc chắn muốn xóa tài khoản ${profile.email}?",
            confirmLabel = "Xóa tài khoản",
            isDestructive = true,
            onConfirm = {
                showDeleteStep2 = false
                onDeleteAccount()
            },
            onDismiss = { showDeleteStep2 = false }
        )
    }

    val entranceClock = remember { Animatable(0f) }
    val liftPx = with(LocalDensity.current) { 14.dp.toPx() }
    LaunchedEffect(Unit) {
        entranceClock.snapTo(0f)
        entranceClock.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 660, easing = LinearEasing)
        )
    }

    AiHealthyBackground(world = ScreenWorld.PROFILE, modifier = modifier) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = AiHealthySpacing.ScreenHorizontal,
            end = AiHealthySpacing.ScreenHorizontal,
            top = 16.dp,
            bottom = 104.dp
        ),
        verticalArrangement = Arrangement.spacedBy(AiHealthySpacing.Lg)
    ) {
        item {
            Row(
                modifier = Modifier.staggeredEntrance(
                    clockProvider = { entranceClock.value },
                    index = 0,
                    liftPx = liftPx
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (onBack != null) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(AiHealthyColors.Surface.copy(alpha = 0.88f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Quay lại",
                            tint = AiHealthyColors.TextPrimary
                        )
                    }
                }
                Text(
                    text = "Hồ sơ & Cài đặt",
                    style = MaterialTheme.typography.headlineMedium,
                    color = AiHealthyColors.TextPrimary
                )
            }
        }

        item {
            val cardShape = RoundedCornerShape(AiHealthySpacing.CardRadius)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredEntrance(clockProvider = { entranceClock.value }, index = 1, liftPx = liftPx)
                    .clip(cardShape)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                AiHealthyColors.ProfileLavenderTop,
                                Color.White.copy(alpha = 0.96f)
                            )
                        )
                    )
                    .border(1.dp, AiHealthyColors.AccentPurple.copy(alpha = 0.25f), cardShape)
                    .padding(AiHealthySpacing.CardPadding)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    MascotIllustration(
                        mascot = MascotType.MINDI,
                        size = 58.dp,
                        showRing = true,
                        contentDescription = null
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.fullName,
                            style = MaterialTheme.typography.titleLarge,
                            color = AiHealthyColors.TextPrimary
                        )
                        Text(
                            text = profile.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = AiHealthyColors.TextSecondary
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = AiHealthyColors.AccentPurple.copy(alpha = 0.16f))
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ProfileStat("Tuổi", "${profile.age}")
                    ProfileStat("Chiều cao", "${profile.heightCm} cm")
                    ProfileStat("Cân nặng", "${profile.currentWeightKg} kg")
                    ProfileStat("Mục tiêu", profile.goal.label.substringBefore(" "))
                }
            }
        }

        item {
            InfoCard(
                contentPadding = PaddingValues(vertical = 6.dp, horizontal = 16.dp),
                modifier = Modifier.staggeredEntrance(
                    clockProvider = { entranceClock.value },
                    index = 2,
                    liftPx = liftPx
                )
            ) {
                ProfileMenuRow(
                    icon = Icons.Rounded.Tune,
                    iconContainerColor = AiHealthyColors.PrimaryContainer,
                    iconTint = AiHealthyColors.PrimaryDark,
                    title = "Cập nhật thông tin & mục tiêu",
                    subtitle = "${profile.activityLevel.label} · ${profile.goal.label}",
                    onClick = onEditProfile
                )
                HorizontalDivider(color = AiHealthyColors.Border)
                ProfileMenuRow(
                    icon = Icons.Rounded.AutoAwesome,
                    iconContainerColor = AiHealthyColors.AccentPurpleContainer,
                    iconTint = AiHealthyColors.AccentPurpleDark,
                    title = "Mở AI Fitness Coach",
                    subtitle = "Hỏi đáp dựa trên dữ liệu đã ghi nhận",
                    onClick = onOpenAiCoach
                )
            }
        }

        item {
            InfoCard(
                modifier = Modifier.staggeredEntrance(
                    clockProvider = { entranceClock.value },
                    index = 3,
                    liftPx = liftPx
                )
            ) {
                Text(
                    text = "Tỷ lệ tính bù calo tập luyện (Eat-back Ratio)",
                    style = MaterialTheme.typography.titleSmall,
                    color = AiHealthyColors.TextPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Màn Vận động vẫn hiển thị 100% Exercise Burn. Tỷ lệ này chỉ áp dụng khi cộng vào mục tiêu ăn động.",
                    style = MaterialTheme.typography.bodySmall,
                    color = AiHealthyColors.TextSecondary
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EnergyCalculations.supportedEatBackRatios.forEach { ratio ->
                        FilterChip(
                            selected = profile.eatBackRatio == ratio,
                            onClick = { onEatBackRatioChanged(ratio) },
                            label = { Text("${(ratio * 100).roundToInt()}%") },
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
            InfoCard(
                modifier = Modifier.staggeredEntrance(
                    clockProvider = { entranceClock.value },
                    index = 4,
                    liftPx = liftPx
                )
            ) {
                Text(
                    text = "Ngưỡng sàn calo an toàn (${profile.minCalorieFloorKcal} kcal)",
                    style = MaterialTheme.typography.titleSmall,
                    color = AiHealthyColors.TextPrimary
                )
                Spacer(Modifier.height(8.dp))
                CalorieFloorMode.entries.forEach { mode ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                            .clickable { onCalorieFloorModeChanged(mode) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (profile.calorieFloorMode == mode) AiHealthyColors.PrimaryDark else AiHealthyColors.TextPrimary
                            )
                            Text(
                                text = mode.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = AiHealthyColors.TextSecondary
                            )
                        }
                        FilterChip(
                            selected = profile.calorieFloorMode == mode,
                            onClick = { onCalorieFloorModeChanged(mode) },
                            label = { Text(if (profile.calorieFloorMode == mode) "Đang chọn" else "Chọn") }
                        )
                    }
                }
            }
        }

        item {
            InfoCard(
                modifier = Modifier.staggeredEntrance(
                    clockProvider = { entranceClock.value },
                    index = 5,
                    liftPx = liftPx
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(AiHealthyColors.PrimaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PrivacyTip,
                            contentDescription = null,
                            tint = AiHealthyColors.PrimaryDark,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Đồng ý gửi ảnh tới dịch vụ AI",
                            style = MaterialTheme.typography.titleSmall,
                            color = AiHealthyColors.TextPrimary
                        )
                        Text(
                            text = "Cần bật để phân tích ảnh món ăn bằng AI Vision. Ảnh tạm tự xóa sau 24 giờ nếu không xác nhận.",
                            style = MaterialTheme.typography.bodySmall,
                            color = AiHealthyColors.TextSecondary
                        )
                    }
                    Switch(
                        checked = profile.aiImageConsentGranted,
                        onCheckedChange = onAiConsentChanged,
                        colors = SwitchDefaults.colors(checkedTrackColor = AiHealthyColors.Primary)
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SecondaryButton(
                    text = "Đăng xuất",
                    leadingIcon = Icons.AutoMirrored.Rounded.Logout,
                    borderColor = AiHealthyColors.Border,
                    contentColor = AiHealthyColors.TextPrimary,
                    onClick = { showLogoutConfirm = true }
                )
                SecondaryButton(
                    text = "Xóa tài khoản vĩnh viễn",
                    leadingIcon = Icons.Rounded.DeleteForever,
                    borderColor = AiHealthyColors.Error.copy(alpha = 0.45f),
                    contentColor = AiHealthyColors.Error,
                    onClick = { showDeleteStep1 = true }
                )
            }
        }

        item {
            Text(
                text = "AI Healthy · Phiên bản $appVersion (UI Build)",
                style = MaterialTheme.typography.bodySmall,
                color = AiHealthyColors.TextMuted,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
    }
}

@Composable
private fun ProfileStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.titleSmall.tabular(), color = AiHealthyColors.TextPrimary)
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = AiHealthyColors.TextSecondary)
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    iconContainerColor: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(interactionSource, pressedScale = 0.975f)
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = onClick
            )
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconContainerColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(19.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = AiHealthyColors.TextPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = AiHealthyColors.TextSecondary)
        }
        Icon(imageVector = Icons.Rounded.ChevronRight, contentDescription = null, tint = AiHealthyColors.TextMuted)
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileScreenPreview() {
    AiHealthyTheme {
        ProfileScreen(
            profile = DemoUiDataSource.sampleProfile,
            appVersion = "0.1.0-ui",
            onEditProfile = {},
            onOpenAiCoach = {},
            onEatBackRatioChanged = {},
            onCalorieFloorModeChanged = {},
            onAiConsentChanged = {},
            onLogout = {}
        )
    }
}
