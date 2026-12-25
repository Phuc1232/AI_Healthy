package com.aihealthy.app.feature.onboarding

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aihealthy.app.core.components.AiHealthyBackground
import com.aihealthy.app.core.components.MascotIllustration
import com.aihealthy.app.core.components.MascotType
import com.aihealthy.app.core.components.PrimaryButton
import com.aihealthy.app.core.components.ScreenWorld
import com.aihealthy.app.core.design.colors.AiHealthyColors
import com.aihealthy.app.core.design.dimensions.AiHealthySpacing
import com.aihealthy.app.core.design.theme.AiHealthyTheme
import kotlinx.coroutines.launch

private data class OnboardingSlide(
    val title: String,
    val description: String,
    val mascot: MascotType,
    val badgeText: String,
    val watermark: String
)

private val slides = listOf(
    OnboardingSlide(
        title = "Theo dõi dinh dưỡng từ ảnh",
        description = "Chụp bữa ăn để AI ước tính calo và macro. Bạn luôn kiểm tra, chỉnh sửa và xác nhận trước khi lưu.",
        mascot = MascotType.NOURI,
        badgeText = "Nouri · Nutrition Coach",
        watermark = "NOURI"
    ),
    OnboardingSlide(
        title = "Ghi nhận vận động rõ ràng",
        description = "Ước tính calo tiêu hao theo công thức Net MET mà không cộng trùng với năng lượng sinh hoạt nền.",
        mascot = MascotType.MOVI,
        badgeText = "Movi · Fitness Coach",
        watermark = "MOVI"
    ),
    OnboardingSlide(
        title = "Tiến trình & AI Fitness Coach",
        description = "Theo dõi cân nặng, nhật ký sức khỏe theo ngày và trò chuyện cùng AI dựa trên dữ liệu thực tế của bạn.",
        mascot = MascotType.MINDI,
        badgeText = "Mindi · AI Wellness Coach",
        watermark = "MINDI"
    )
)

@Composable
fun OnboardingScreen(
    onGetStarted: () -> Unit,
    onSignIn: () -> Unit,
    onSkip: () -> Unit = onGetStarted,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(pageCount = { slides.size })
    val scope = rememberCoroutineScope()
    val floatTransition = rememberInfiniteTransition(label = "onboardingHeroFloat")
    val floatOffsetPx by floatTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascotFloatY"
    )

    AiHealthyBackground(world = ScreenWorld.ONBOARDING_DEEP, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = AiHealthySpacing.ScreenHorizontal, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "AI Healthy",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = AiHealthyColors.PrimarySoft
                )
                TextButton(onClick = onSkip) {
                    Text("Bỏ qua", color = AiHealthyColors.OnDeepSecondary)
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { page ->
                val slide = slides[page]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(268.dp),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        // Oversized editorial watermark perched behind the upper rim of the 3D mascot
                        Text(
                            text = slide.watermark,
                            fontSize = 84.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 10.sp,
                            color = Color.White.copy(alpha = 0.14f),
                            maxLines = 1,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .graphicsLayer {
                                    val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                                    translationX = pageOffset * 72f
                                    translationY = 4.dp.toPx() - (floatOffsetPx * 0.35f)
                                }
                        )
                        MascotIllustration(
                            mascot = slide.mascot,
                            size = 210.dp,
                            isDarkBackdrop = true,
                            showRing = true,
                            contentDescription = slide.badgeText,
                            modifier = Modifier.graphicsLayer { translationY = floatOffsetPx }
                        )
                    }
                    Spacer(Modifier.height(22.dp))
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = AiHealthyColors.OnDeepGlassFill,
                        border = BorderStroke(1.dp, AiHealthyColors.OnDeepGlassBorder)
                    ) {
                        Text(
                            text = slide.badgeText,
                            style = MaterialTheme.typography.labelMedium,
                            color = AiHealthyColors.OnDeepPrimary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                    Spacer(Modifier.height(18.dp))
                    Text(
                        text = slide.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = AiHealthyColors.OnDeepPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = slide.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = AiHealthyColors.OnDeepSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(slides.size) { index ->
                        val selected = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(if (selected) 26.dp else 8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) AiHealthyColors.PrimarySoft
                                    else Color.White.copy(alpha = 0.28f)
                                )
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                val isLastPage = pagerState.currentPage == slides.lastIndex
                PrimaryButton(
                    text = if (isLastPage) "Bắt đầu ngay" else "Tiếp theo",
                    containerColor = AiHealthyColors.PrimarySoft,
                    contentColor = AiHealthyColors.OnPrimary,
                    onClick = {
                        if (isLastPage) onGetStarted()
                        else scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    }
                )
                OutlinedButton(
                    onClick = onSignIn,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(AiHealthySpacing.ButtonHeight),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.2.dp, AiHealthyColors.OnDeepGlassBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = AiHealthyColors.OnDeepGlassFill,
                        contentColor = AiHealthyColors.OnDeepPrimary
                    )
                ) {
                    Text("Tôi đã có tài khoản", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun OnboardingScreenPreview() {
    AiHealthyTheme {
        OnboardingScreen(onGetStarted = {}, onSignIn = {})
    }
}
