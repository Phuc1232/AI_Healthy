package com.aihealthy.app.feature.aicoach

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aihealthy.app.core.components.AiHealthyBackground
import com.aihealthy.app.core.components.ChatMessageBubble
import com.aihealthy.app.core.components.GlassSurface
import com.aihealthy.app.core.components.MascotIllustration
import com.aihealthy.app.core.components.MascotType
import com.aihealthy.app.core.components.ScreenWorld
import com.aihealthy.app.core.design.colors.AiHealthyColors
import com.aihealthy.app.core.design.dimensions.AiHealthySpacing
import com.aihealthy.app.core.design.motion.AiHealthyMotion
import com.aihealthy.app.core.design.motion.pressScale
import com.aihealthy.app.core.design.theme.AiHealthyTheme
import com.aihealthy.app.data.demo.DemoUiDataSource
import com.aihealthy.app.domain.model.AiConversationSummary
import com.aihealthy.app.domain.model.ChatMessage
import kotlin.math.PI
import kotlin.math.sin

private val suggestedPrompts = listOf(
    "Tóm tắt năng lượng hôm nay",
    "Bữa tối nên ăn gì cho cân đối?",
    "Mình đang thiếu đạm bao nhiêu?"
)

private val FloatingPillFill = Color(0xFF211C4A) // Opaque dark indigo prevents scrolled text bleed-through
private val FloatingChipFill = Color(0xFF282259).copy(alpha = 0.92f)
private val FloatingPillBorder = Color.White.copy(alpha = 0.26f)
private val DarkSheetBg = Color(0xFF191538)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiCoachScreen(
    messages: List<ChatMessage>,
    isTyping: Boolean,
    conversations: List<AiConversationSummary> = emptyList(),
    activeConversationId: String? = null,
    onSelectConversation: (String) -> Unit = {},
    onNewConversation: () -> Unit = {},
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onRetryMessage: (ChatMessage) -> Unit,
    modifier: Modifier = Modifier
) {
    var inputText by remember { mutableStateOf("") }
    var showHistorySheet by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val isImeOpen = WindowInsets.ime.asPaddingValues().calculateBottomPadding() > 0.dp
    val showSuggestedChips = inputText.isBlank() && !isImeOpen && !isTyping
    val canSend = inputText.isNotBlank() && !isTyping

    LaunchedEffect(messages.size, isImeOpen, isTyping, activeConversationId) {
        val lastIndex = messages.size + (if (isTyping) 1 else 0)
        if (lastIndex >= 0 && messages.isNotEmpty()) {
            listState.animateScrollToItem(lastIndex)
        }
    }

    if (showHistorySheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showHistorySheet = false },
            sheetState = sheetState,
            containerColor = DarkSheetBg,
            contentColor = AiHealthyColors.OnDeepPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Lịch sử hội thoại",
                            style = MaterialTheme.typography.titleLarge,
                            color = AiHealthyColors.OnDeepPrimary
                        )
                        Text(
                            text = "${conversations.size} phiên trò chuyện đã lưu",
                            style = MaterialTheme.typography.bodySmall,
                            color = AiHealthyColors.OnDeepSecondary
                        )
                    }
                    Surface(
                        onClick = {
                            showHistorySheet = false
                            onNewConversation()
                        },
                        shape = RoundedCornerShape(100.dp),
                        color = AiHealthyColors.PrimarySoft
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = AiHealthyColors.OnPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Chat mới",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = AiHealthyColors.OnPrimary
                            )
                        }
                    }
                }

                if (conversations.isEmpty()) {
                    Text(
                        text = "Chưa có phiên trò chuyện nào.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AiHealthyColors.OnDeepSecondary,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = conversations,
                            key = { it.id },
                            contentType = { "conversation_row" }
                        ) { conv ->
                            val isActive = conv.id == activeConversationId
                            val rowInteraction = remember { MutableInteractionSource() }
                            val preview = conv.messages.lastOrNull()?.content ?: "Phiên trò chuyện mới"
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .pressScale(rowInteraction, pressedScale = 0.98f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable(
                                        interactionSource = rowInteraction,
                                        indication = ripple(),
                                        onClick = {
                                            showHistorySheet = false
                                            onSelectConversation(conv.id)
                                        }
                                    ),
                                shape = RoundedCornerShape(16.dp),
                                color = if (isActive) AiHealthyColors.OnDeepGlassStrong else AiHealthyColors.OnDeepGlassFill,
                                border = BorderStroke(
                                    width = if (isActive) 1.2.dp else 1.dp,
                                    color = if (isActive) AiHealthyColors.PrimarySoft.copy(alpha = 0.7f) else AiHealthyColors.OnDeepGlassBorder
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isActive) AiHealthyColors.PrimarySoft.copy(alpha = 0.22f)
                                                else Color.White.copy(alpha = 0.10f)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Chat,
                                            contentDescription = null,
                                            tint = if (isActive) AiHealthyColors.PrimarySoft else AiHealthyColors.OnDeepSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = conv.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = AiHealthyColors.OnDeepPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = conv.updatedLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = AiHealthyColors.OnDeepSecondary.copy(alpha = 0.8f)
                                            )
                                        }
                                        Text(
                                            text = preview,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = AiHealthyColors.OnDeepSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (isActive) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Đang mở",
                                            tint = AiHealthyColors.PrimarySoft,
                                            modifier = Modifier.size(18.dp)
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

    val sendBgColor by animateColorAsState(
        targetValue = if (canSend) AiHealthyColors.PrimarySoft else Color.White.copy(alpha = 0.12f),
        animationSpec = tween(durationMillis = 180, easing = AiHealthyMotion.StandardEasing),
        label = "sendButtonBg"
    )
    val sendIconTint by animateColorAsState(
        targetValue = if (canSend) AiHealthyColors.OnPrimary else AiHealthyColors.OnDeepSecondary.copy(alpha = 0.7f),
        animationSpec = tween(durationMillis = 180, easing = AiHealthyMotion.StandardEasing),
        label = "sendButtonTint"
    )
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val imeBottom = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
    val listBottomClearance = if (showSuggestedChips) 146.dp else 94.dp

    AiHealthyBackground(world = ScreenWorld.AI_COACH_DEEP, modifier = modifier) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header with History & New Chat actions (FR-041 / UC-09)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(AiHealthyColors.OnDeepGlassFill)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Quay lại",
                            tint = AiHealthyColors.OnDeepPrimary
                        )
                    }
                    MascotIllustration(
                        mascot = MascotType.MINDI,
                        size = 42.dp,
                        isDarkBackdrop = true,
                        showRing = true,
                        contentDescription = "Mindi — AI Wellness Coach"
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "AI Fitness Coach",
                            style = MaterialTheme.typography.titleMedium,
                            color = AiHealthyColors.OnDeepPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Mindi · dữ liệu đã xác thực",
                            style = MaterialTheme.typography.bodySmall,
                            color = AiHealthyColors.OnDeepSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = { showHistorySheet = true },
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(AiHealthyColors.OnDeepGlassFill)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = "Lịch sử hội thoại",
                            tint = AiHealthyColors.OnDeepPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onNewConversation,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(AiHealthyColors.PrimarySoft.copy(alpha = 0.22f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Tạo phiên chat mới",
                            tint = AiHealthyColors.PrimarySoft,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(
                        start = AiHealthySpacing.ScreenHorizontal,
                        end = AiHealthySpacing.ScreenHorizontal,
                        top = 6.dp,
                        bottom = listBottomClearance + maxOf(navBarBottom, imeBottom)
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "disclaimer", contentType = "disclaimer") {
                        GlassSurface(
                            isDark = true,
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = AiHealthyColors.PrimarySoft,
                                    modifier = Modifier
                                        .padding(top = 1.dp)
                                        .size(18.dp)
                                )
                                Text(
                                    text = "Mindi chỉ hỗ trợ theo dõi dinh dưỡng & vận động mang tính ước tính. Không chẩn đoán bệnh, không kê đơn và không tự ý sửa nhật ký khi chưa có xác nhận.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AiHealthyColors.OnDeepSecondary
                                )
                            }
                        }
                    }

                    if (messages.isEmpty()) {
                        item(key = "empty_welcome", contentType = "welcome") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MascotIllustration(
                                    mascot = MascotType.MINDI,
                                    size = 86.dp,
                                    isDarkBackdrop = true,
                                    showRing = true,
                                    contentDescription = "Mindi sẵn sàng hỗ trợ"
                                )
                                Text(
                                    text = "Bắt đầu phiên trò chuyện mới",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = AiHealthyColors.OnDeepPrimary
                                )
                                Text(
                                    text = "Hỏi về calo còn lại, lượng đạm hôm nay hoặc chọn gợi ý nhanh phía dưới.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AiHealthyColors.OnDeepSecondary
                                )
                            }
                        }
                    } else {
                        items(
                            items = messages,
                            key = { it.id },
                            contentType = { if (it.isUser) "user_msg" else "ai_msg" }
                        ) { msg ->
                            ChatMessageBubble(
                                message = msg,
                                onRetry = { onRetryMessage(msg) },
                                isDarkSurface = true
                            )
                        }
                    }

                    if (isTyping) {
                        item(key = "typing", contentType = "typing") {
                            TypingIndicatorDots()
                        }
                    }
                }
            }

            // Soft bottom fade scrim tracks the floating pill (including above IME)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .imePadding()
                    .height(if (isImeOpen) 110.dp else 170.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                AiHealthyColors.CoachDeepBottom.copy(alpha = 0.72f),
                                AiHealthyColors.CoachDeepBottom.copy(alpha = 0.96f)
                            )
                        )
                    )
            )

            // Floating Gemini-style prompt chips + capsule input composer
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AnimatedVisibility(
                    visible = showSuggestedChips,
                    enter = fadeIn(tween(180)) + expandVertically(tween(200)),
                    exit = fadeOut(tween(120)) + shrinkVertically(tween(160))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        suggestedPrompts.forEach { prompt ->
                            Surface(
                                onClick = { onSendMessage(prompt) },
                                shape = RoundedCornerShape(100.dp),
                                color = FloatingChipFill,
                                border = BorderStroke(1.dp, FloatingPillBorder)
                            ) {
                                Text(
                                    text = prompt,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AiHealthyColors.OnDeepPrimary,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                                )
                            }
                        }
                    }
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(28.dp),
                    color = FloatingPillFill,
                    border = BorderStroke(1.dp, FloatingPillBorder),
                    shadowElevation = 8.dp,
                    tonalElevation = 0.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 18.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (inputText.isEmpty()) {
                                Text(
                                    text = "Hỏi Mindi về dinh dưỡng, vận động...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AiHealthyColors.OnDeepSecondary.copy(alpha = 0.72f),
                                    maxLines = 1
                                )
                            }
                            BasicTextField(
                                value = inputText,
                                onValueChange = { inputText = it },
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = AiHealthyColors.OnDeepPrimary
                                ),
                                cursorBrush = SolidColor(AiHealthyColors.PrimarySoft),
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Sentences
                                ),
                                maxLines = 4,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        IconButton(
                            onClick = {
                                val trimmed = inputText.trim()
                                if (trimmed.isNotEmpty()) {
                                    onSendMessage(trimmed)
                                    inputText = ""
                                }
                            },
                            enabled = canSend,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(sendBgColor)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Gửi tin nhắn",
                                tint = sendIconTint,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TypingIndicatorDots() {
    val transition = rememberInfiniteTransition(label = "mindiTypingDots")
    val phase = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "typingPhase"
    )
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = AiHealthyColors.OnDeepGlassFill,
        border = BorderStroke(1.dp, AiHealthyColors.OnDeepGlassBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            repeat(3) { index ->
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .graphicsLayer {
                            val angle = ((phase.value + index * 0.2f) % 1f) * 2f * PI.toFloat()
                            val wave = (sin(angle) + 1f) / 2f
                            translationY = -wave * 5.dp.toPx()
                            alpha = 0.45f + 0.55f * wave
                        }
                        .clip(CircleShape)
                        .background(AiHealthyColors.PrimarySoft)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AiCoachPreview() {
    AiHealthyTheme {
        AiCoachScreen(
            messages = DemoUiDataSource.sampleChatMessages,
            isTyping = false,
            conversations = DemoUiDataSource.sampleConversations,
            activeConversationId = "conv-1",
            onBack = {},
            onSendMessage = {},
            onRetryMessage = {}
        )
    }
}
