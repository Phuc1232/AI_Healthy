package com.aihealthy.app.feature.foodscanner

import android.net.Uri
import androidx.camera.core.ImageCapture
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.aihealthy.app.core.components.PrimaryButton
import com.aihealthy.app.core.components.SecondaryButton
import com.aihealthy.app.core.design.colors.AiHealthyColors
import com.aihealthy.app.core.design.dimensions.AiHealthySpacing
import com.aihealthy.app.core.design.theme.AiHealthyTheme

sealed interface FoodScannerPhase {
    data object Ready : FoodScannerPhase
    data object PermissionDenied : FoodScannerPhase
    data class Analyzing(
        val progressLabel: String = "Đang tải ảnh và phân tích bằng AI...",
        val photoUri: String? = null
    ) : FoodScannerPhase
    data class Error(val message: String) : FoodScannerPhase
}

/**
 * Food Scanner screen backed by live CameraX preview & Photo Picker.
 * Camera permission is requested contextually only when opening this screen;
 * Photo Picker works immediately without camera permission.
 */
@Composable
fun FoodScannerScreen(
    phase: FoodScannerPhase,
    onClose: () -> Unit,
    onPhotoCaptured: (Uri) -> Unit,
    onPickFromGallery: () -> Unit,
    onRequestPermission: () -> Unit,
    onOpenManualEntry: () -> Unit,
    onCameraError: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val isPreview = LocalInspectionMode.current

    var flashEnabled by remember { mutableStateOf(false) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var isCapturing by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AiHealthyColors.ScannerSurface)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = AiHealthySpacing.ScreenHorizontal, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(AiHealthyColors.Surface.copy(alpha = 0.14f))
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Đóng máy quét",
                    tint = AiHealthyColors.Surface
                )
            }
            Text(
                text = "Quét món ăn",
                style = MaterialTheme.typography.titleLarge,
                color = AiHealthyColors.Surface
            )
            TextButton(onClick = onOpenManualEntry) {
                Text(
                    text = "Nhập tay",
                    style = MaterialTheme.typography.labelMedium,
                    color = AiHealthyColors.PrimarySoft
                )
            }
        }

        // Viewfinder area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.82f)
                .clip(RoundedCornerShape(28.dp))
                .background(AiHealthyColors.TextPrimary)
                .border(
                    width = 1.5.dp,
                    color = if (phase is FoodScannerPhase.Ready) AiHealthyColors.ScannerFrame.copy(alpha = 0.72f)
                    else AiHealthyColors.Surface.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(28.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = phase,
                transitionSpec = {
                    (fadeIn(tween(220)) + scaleIn(initialScale = 0.96f, animationSpec = tween(220))) togetherWith
                        fadeOut(tween(150))
                },
                label = "scannerPhaseTransition"
            ) { currentPhase ->
                when (currentPhase) {
                    is FoodScannerPhase.Ready -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            if (!isPreview) {
                                CameraPreviewBox(
                                    flashEnabled = flashEnabled,
                                    onImageCaptureReady = { imageCapture = it },
                                    onCameraError = onCameraError,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                // Design-time preview placeholder
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(AiHealthyColors.TextPrimary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CameraAlt,
                                        contentDescription = null,
                                        tint = AiHealthyColors.PrimarySoft.copy(alpha = 0.5f),
                                        modifier = Modifier.size(48.dp)
                                    )
                                }
                            }

                            // Subtle corner alignment reticle (keeps center clear)
                            Canvas(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(28.dp)
                            ) {
                                val cornerLen = 30.dp.toPx()
                                val stroke = 3.5.dp.toPx()
                                val c = AiHealthyColors.PrimarySoft
                                // Top-left
                                drawLine(c, Offset(0f, 0f), Offset(cornerLen, 0f), stroke, StrokeCap.Round)
                                drawLine(c, Offset(0f, 0f), Offset(0f, cornerLen), stroke, StrokeCap.Round)
                                // Top-right
                                drawLine(c, Offset(size.width, 0f), Offset(size.width - cornerLen, 0f), stroke, StrokeCap.Round)
                                drawLine(c, Offset(size.width, 0f), Offset(size.width, cornerLen), stroke, StrokeCap.Round)
                                // Bottom-left
                                drawLine(c, Offset(0f, size.height), Offset(cornerLen, size.height), stroke, StrokeCap.Round)
                                drawLine(c, Offset(0f, size.height), Offset(0f, size.height - cornerLen), stroke, StrokeCap.Round)
                                // Bottom-right
                                drawLine(c, Offset(size.width, size.height), Offset(size.width - cornerLen, size.height), stroke, StrokeCap.Round)
                                drawLine(c, Offset(size.width, size.height), Offset(size.width, size.height - cornerLen), stroke, StrokeCap.Round)
                            }

                            // Lightweight guidance pill tucked at bottom of viewfinder
                            Surface(
                                shape = RoundedCornerShape(100.dp),
                                color = AiHealthyColors.ScannerOverlay,
                                border = BorderStroke(1.dp, AiHealthyColors.Surface.copy(alpha = 0.2f)),
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 14.dp, start = 16.dp, end = 16.dp)
                            ) {
                                Text(
                                    text = "Đặt món ăn trong khung · đủ sáng, không che khuất",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AiHealthyColors.Surface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    is FoodScannerPhase.PermissionDenied -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VideocamOff,
                                contentDescription = null,
                                tint = AiHealthyColors.AccentYellow,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = "Cần quyền truy cập camera",
                                style = MaterialTheme.typography.titleMedium,
                                color = AiHealthyColors.Surface,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "AI Healthy chỉ dùng camera khi bạn chụp ảnh món ăn. Bạn vẫn có thể chọn ảnh từ thư viện hoặc nhập thủ công.",
                                style = MaterialTheme.typography.bodySmall,
                                color = AiHealthyColors.Surface.copy(alpha = 0.78f),
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(18.dp))
                            PrimaryButton(
                                text = "Cấp quyền camera",
                                onClick = onRequestPermission
                            )
                        }
                    }

                    is FoodScannerPhase.Analyzing -> {
                        val scanTransition = rememberInfiniteTransition(label = "scannerBeam")
                        val scanProgress = scanTransition.animateFloat(
                            initialValue = 0f,
                            targetValue = 1f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "scanLineY"
                        )
                        Box(modifier = Modifier.fillMaxSize()) {
                            if (!currentPhase.photoUri.isNullOrBlank()) {
                                AsyncImage(
                                    model = currentPhase.photoUri,
                                    contentDescription = "Ảnh món ăn đang phân tích",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(AiHealthyColors.ScannerOverlay)
                                )
                            }
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val y = size.height * (0.10f + 0.80f * scanProgress.value)
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            AiHealthyColors.PrimarySoft.copy(alpha = 0.28f),
                                            Color.Transparent
                                        ),
                                        startY = y - 34.dp.toPx(),
                                        endY = y + 34.dp.toPx()
                                    ),
                                    topLeft = Offset(0f, y - 34.dp.toPx()),
                                    size = Size(size.width, 68.dp.toPx())
                                )
                                drawLine(
                                    color = AiHealthyColors.PrimarySoft.copy(alpha = 0.92f),
                                    start = Offset(24.dp.toPx(), y),
                                    end = Offset(size.width - 24.dp.toPx(), y),
                                    strokeWidth = 2.5.dp.toPx()
                                )
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = AiHealthyColors.PrimarySoft,
                                    strokeWidth = 3.5.dp,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(Modifier.height(18.dp))
                                Text(
                                    text = currentPhase.progressLabel,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = AiHealthyColors.Surface,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Kết quả sẽ cần bạn xác nhận trước khi lưu vào nhật ký.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AiHealthyColors.Surface.copy(alpha = 0.86f),
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(16.dp))
                                TextButton(onClick = onClose) {
                                    Text("Hủy phân tích", color = AiHealthyColors.AccentCoral)
                                }
                            }
                        }
                    }

                    is FoodScannerPhase.Error -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = AiHealthyColors.AccentCoral,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = "Chưa phân tích được ảnh",
                                style = MaterialTheme.typography.titleMedium,
                                color = AiHealthyColors.Surface,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = currentPhase.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = AiHealthyColors.Surface.copy(alpha = 0.78f),
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(18.dp))
                            PrimaryButton(text = "Thử lại", onClick = onRetry)
                            Spacer(Modifier.height(10.dp))
                            SecondaryButton(
                                text = "Nhập bữa ăn thủ công",
                                leadingIcon = Icons.Rounded.EditNote,
                                onClick = onOpenManualEntry
                            )
                        }
                    }
                }
            }
        }

        // Bottom controls: Gallery (Photo Picker) | Shutter | Flash
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IconButton(
                    onClick = onPickFromGallery,
                    enabled = phase !is FoodScannerPhase.Analyzing && !isCapturing,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(AiHealthyColors.Surface.copy(alpha = 0.14f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhotoLibrary,
                        contentDescription = "Chọn ảnh từ thư viện",
                        tint = AiHealthyColors.Surface
                    )
                }

                Surface(
                    onClick = {
                        val capture = imageCapture ?: return@Surface
                        if (isCapturing) return@Surface
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        isCapturing = true
                        captureFoodPhoto(
                            context = context,
                            imageCapture = capture,
                            onSuccess = { uri ->
                                isCapturing = false
                                onPhotoCaptured(uri)
                            },
                            onError = { message ->
                                isCapturing = false
                                onCameraError(message)
                            }
                        )
                    },
                    enabled = phase is FoodScannerPhase.Ready && imageCapture != null && !isCapturing,
                    shape = CircleShape,
                    color = if (phase is FoodScannerPhase.Ready && imageCapture != null) AiHealthyColors.Primary
                    else AiHealthyColors.Surface.copy(alpha = 0.25f),
                    border = BorderStroke(4.dp, AiHealthyColors.Surface),
                    modifier = Modifier.size(76.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isCapturing) {
                            CircularProgressIndicator(
                                color = AiHealthyColors.OnPrimary,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(26.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.CameraAlt,
                                contentDescription = "Chụp ảnh món ăn",
                                tint = if (phase is FoodScannerPhase.Ready && imageCapture != null) {
                                    AiHealthyColors.OnPrimary
                                } else AiHealthyColors.Surface.copy(alpha = 0.6f),
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = { flashEnabled = !flashEnabled },
                    enabled = phase is FoodScannerPhase.Ready,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(
                            if (flashEnabled) AiHealthyColors.PrimarySoft.copy(alpha = 0.28f)
                            else AiHealthyColors.Surface.copy(alpha = 0.14f)
                        )
                ) {
                    Icon(
                        imageVector = if (flashEnabled) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff,
                        contentDescription = if (flashEnabled) "Tắt đèn flash" else "Bật đèn flash",
                        tint = if (flashEnabled) AiHealthyColors.PrimarySoft else AiHealthyColors.Surface
                    )
                }
            }

            Text(
                text = "Ảnh chụp lưu tạm trong bộ nhớ riêng của ứng dụng; chỉ gửi AI khi bạn xác nhận.",
                style = MaterialTheme.typography.bodySmall,
                color = AiHealthyColors.Surface.copy(alpha = 0.72f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FoodScannerReadyPreview() {
    AiHealthyTheme {
        FoodScannerScreen(
            phase = FoodScannerPhase.Ready,
            onClose = {},
            onPhotoCaptured = {},
            onPickFromGallery = {},
            onRequestPermission = {},
            onOpenManualEntry = {},
            onCameraError = {},
            onRetry = {}
        )
    }
}
