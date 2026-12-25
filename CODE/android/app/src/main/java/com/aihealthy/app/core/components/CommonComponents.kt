package com.aihealthy.app.core.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.text.TextStyle
import com.aihealthy.app.core.design.motion.AiHealthyMotion
import com.aihealthy.app.core.design.motion.pressScale
import com.aihealthy.app.core.design.typography.tabular
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aihealthy.app.core.design.colors.AiHealthyColors
import com.aihealthy.app.core.design.dimensions.AiHealthySpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBackClick: (() -> Unit)? = null,
    containerColor: Color = AiHealthyColors.Background,
    actions: @Composable () -> Unit = {}
) {
    TopAppBar(
        modifier = modifier,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = containerColor,
            titleContentColor = AiHealthyColors.TextPrimary,
            navigationIconContentColor = AiHealthyColors.TextPrimary,
            actionIconContentColor = AiHealthyColors.TextPrimary
        ),
        title = {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = AiHealthyColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        navigationIcon = {
            if (onBackClick != null) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Quay lại"
                    )
                }
            }
        },
        actions = { actions() }
    )
}

/**
 * Reusable Material 3 DatePickerDialog blocking future dates (UTC-day aligned for LocalDate).
 * Aligned with SRS FR-019 (workoutDate) and UC-08 (weight record date).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PastOrTodayDatePickerDialog(
    initialIsoDate: String,
    onDateSelected: (String) -> Unit,
    onDismiss: () -> Unit,
    minIsoDate: String? = null,
    maxIsoDate: String? = null
) {
    val today = remember { java.time.LocalDate.now() }
    val maxDate = remember(maxIsoDate, today) {
        maxIsoDate?.let { runCatching { java.time.LocalDate.parse(it) }.getOrNull() }
            ?.takeIf { !it.isAfter(today) }
            ?: today
    }
    val minDate = remember(minIsoDate) {
        minIsoDate?.let { runCatching { java.time.LocalDate.parse(it) }.getOrNull() }
    }
    val maxUtcMillis = remember(maxDate) {
        maxDate.atStartOfDay(java.time.ZoneOffset.UTC).toInstant().toEpochMilli()
    }
    val minUtcMillis = remember(minDate) {
        minDate?.atStartOfDay(java.time.ZoneOffset.UTC)?.toInstant()?.toEpochMilli()
    }
    val initialMillis = remember(initialIsoDate, minUtcMillis, maxUtcMillis) {
        val raw = runCatching {
            java.time.LocalDate.parse(initialIsoDate)
                .atStartOfDay(java.time.ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli()
        }.getOrDefault(maxUtcMillis)
        raw.coerceIn(minUtcMillis ?: Long.MIN_VALUE, maxUtcMillis)
    }
    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialMillis,
        selectableDates = remember(minUtcMillis, maxUtcMillis, minDate, maxDate) {
            object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis <= maxUtcMillis && (minUtcMillis == null || utcTimeMillis >= minUtcMillis)

                override fun isSelectableYear(year: Int): Boolean =
                    year <= maxDate.year && (minDate == null || year >= minDate.year)
            }
        }
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val millis = pickerState.selectedDateMillis
                    if (millis != null) {
                        val picked = java.time.Instant.ofEpochMilli(millis)
                            .atZone(java.time.ZoneOffset.UTC)
                            .toLocalDate()
                        onDateSelected(picked.toString())
                    }
                    onDismiss()
                }
            ) {
                Text("Chọn", color = AiHealthyColors.PrimaryDark, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy", color = AiHealthyColors.TextSecondary)
            }
        }
    ) {
        DatePicker(state = pickerState)
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    leadingIcon: ImageVector? = null,
    containerColor: Color = AiHealthyColors.Primary,
    contentColor: Color = AiHealthyColors.OnPrimary
) {
    val interactionSource = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        interactionSource = interactionSource,
        modifier = modifier
            .fillMaxWidth()
            .height(AiHealthySpacing.ButtonHeight)
            .pressScale(interactionSource),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = AiHealthyColors.SurfaceHigh,
            disabledContentColor = AiHealthyColors.TextMuted
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.2.dp,
                color = contentColor
            )
            Spacer(Modifier.width(AiHealthySpacing.Sm))
        } else if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(AiHealthySpacing.Sm))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Per-digit vertical odometer / slot-roll number inspired by modern fintech & product showcase UIs.
 * Uses tabular numeral metrics so changing digits never jitter horizontally.
 */
@Composable
fun AnimatedOdometerNumber(
    value: Int,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    prefix: String = "",
    suffix: String = ""
) {
    val text = "$prefix$value$suffix"
    val tabularStyle = remember(style) { style.tabular() }
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        text.forEachIndexed { idx, ch ->
            // Key each character slot by distance from right so changing 99 -> 100 rolls naturally
            val slotKey = text.length - idx
            AnimatedContent(
                targetState = ch,
                transitionSpec = {
                    val isDigitUp = targetState.isDigit() && initialState.isDigit() && targetState > initialState
                    val slideSpec = tween<androidx.compose.ui.unit.IntOffset>(
                        durationMillis = 220,
                        easing = AiHealthyMotion.EmphasizedEasing
                    )
                    (slideInVertically(animationSpec = slideSpec) { h -> if (isDigitUp) h else -h } + fadeIn(tween(160)))
                        .togetherWith(
                            slideOutVertically(animationSpec = slideSpec) { h -> if (isDigitUp) -h else h } + fadeOut(tween(120))
                        )
                },
                label = "odometerSlot_$slotKey"
            ) { digit ->
                Text(
                    text = digit.toString(),
                    style = tabularStyle,
                    color = color,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Primary action pill that smoothly morphs into a circular checkmark badge with a soft expanding ring
 * upon confirmation (inspired by modern high-craft checkout/save buttons).
 */
@Composable
fun MorphingConfirmButton(
    text: String,
    isConfirmed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    leadingIcon: ImageVector? = Icons.Rounded.Check,
    containerColor: Color = AiHealthyColors.Primary,
    confirmedColor: Color = AiHealthyColors.PrimaryDark,
    contentColor: Color = AiHealthyColors.OnPrimary
) {
    val interactionSource = remember { MutableInteractionSource() }
    val ringProgress = remember { Animatable(0f) }

    LaunchedEffect(isConfirmed) {
        if (isConfirmed) {
            ringProgress.snapTo(0f)
            ringProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 480, easing = AiHealthyMotion.EmphasizedEasing)
            )
        } else {
            ringProgress.snapTo(0f)
        }
    }

    val cornerRadius by animateDpAsState(
        targetValue = if (isConfirmed) 999.dp else 16.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "morphCorner"
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            isConfirmed -> confirmedColor
            !enabled -> AiHealthyColors.SurfaceHigh
            else -> containerColor
        },
        animationSpec = tween(durationMillis = 220, easing = AiHealthyMotion.StandardEasing),
        label = "morphBg"
    )
    val fgColor by animateColorAsState(
        targetValue = when {
            isConfirmed -> Color.White
            !enabled -> AiHealthyColors.TextMuted
            else -> contentColor
        },
        animationSpec = tween(durationMillis = 200),
        label = "morphFg"
    )

    Box(
        modifier = modifier
            .height(AiHealthySpacing.ButtonHeight)
            .drawBehind {
                val p = ringProgress.value
                if (p > 0f && p < 1f) {
                    val baseR = size.minDimension / 2f
                    val expandR = baseR + (18.dp.toPx() * p)
                    drawCircle(
                        color = containerColor.copy(alpha = (1f - p) * 0.55f),
                        radius = expandR,
                        style = Stroke(width = (3.dp.toPx() * (1f - p * 0.5f)))
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .then(
                    if (isConfirmed) Modifier.size(AiHealthySpacing.ButtonHeight)
                    else Modifier.fillMaxWidth().height(AiHealthySpacing.ButtonHeight)
                )
                .pressScale(interactionSource)
                .clip(RoundedCornerShape(cornerRadius))
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(),
                    enabled = enabled && !isLoading && !isConfirmed,
                    onClick = onClick
                ),
            shape = RoundedCornerShape(cornerRadius),
            color = bgColor
        ) {
            Box(contentAlignment = Alignment.Center) {
                AnimatedContent(
                    targetState = isConfirmed,
                    transitionSpec = {
                        (scaleIn(initialScale = 0.65f, animationSpec = spring(dampingRatio = 0.65f, stiffness = 460f)) +
                            fadeIn(tween(150))) togetherWith fadeOut(tween(100))
                    },
                    label = "morphContent"
                ) { confirmed ->
                    if (confirmed) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Đã xác nhận",
                            tint = fgColor,
                            modifier = Modifier.size(26.dp)
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.2.dp,
                                    color = fgColor
                                )
                                Spacer(Modifier.width(AiHealthySpacing.Sm))
                            } else if (leadingIcon != null) {
                                Icon(
                                    imageVector = leadingIcon,
                                    contentDescription = null,
                                    tint = fgColor,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(AiHealthySpacing.Sm))
                            }
                            Text(
                                text = text,
                                style = MaterialTheme.typography.labelLarge,
                                color = fgColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    borderColor: Color = AiHealthyColors.Border,
    contentColor: Color = AiHealthyColors.TextPrimary
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(AiHealthySpacing.ButtonHeight),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.2.dp, if (enabled) borderColor else AiHealthyColors.Border),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = AiHealthyColors.Surface,
            contentColor = contentColor
        )
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(AiHealthySpacing.Sm))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    errorMessage: String? = null,
    supportingText: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    leadingIcon: ImageVector? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    enabled: Boolean = true
) {
    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            placeholder = placeholder?.let { { Text(it, color = AiHealthyColors.TextMuted) } },
            leadingIcon = leadingIcon?.let {
                {
                    Icon(
                        imageVector = it,
                        contentDescription = null,
                        tint = if (errorMessage != null) AiHealthyColors.Error else AiHealthyColors.TextSecondary
                    )
                }
            },
            trailingIcon = trailingIcon,
            isError = errorMessage != null,
            enabled = enabled,
            singleLine = singleLine,
            minLines = minLines,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            visualTransformation = visualTransformation,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = AiHealthyColors.Surface,
                unfocusedContainerColor = AiHealthyColors.Surface,
                disabledContainerColor = AiHealthyColors.SurfaceLow,
                focusedBorderColor = AiHealthyColors.PrimaryDark,
                unfocusedBorderColor = AiHealthyColors.Border,
                errorBorderColor = AiHealthyColors.Error,
                focusedLabelColor = AiHealthyColors.PrimaryDark,
                unfocusedLabelColor = AiHealthyColors.TextSecondary,
                focusedTextColor = AiHealthyColors.TextPrimary,
                unfocusedTextColor = AiHealthyColors.TextPrimary
            ),
            modifier = Modifier.fillMaxWidth()
        )
        if (!errorMessage.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = AiHealthyColors.Error,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        } else if (!supportingText.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = supportingText,
                style = MaterialTheme.typography.bodySmall,
                color = AiHealthyColors.TextSecondary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

/**
 * Ticket/coupon silhouette with rounded corners and two semicircular side cutouts aligned at [notchYFraction].
 * Inspired by modern high-craft summary cards (safe down to minSdk = 26).
 */
class TicketShape(
    private val cornerRadius: Dp = 24.dp,
    private val notchRadius: Dp = 11.dp,
    private val notchYFraction: Float = 0.56f
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val cornerPx = with(density) { cornerRadius.toPx() }
        val notchPx = with(density) { notchRadius.toPx() }
        val notchY = size.height * notchYFraction

        val base = Path().apply {
            addRoundRect(
                RoundRect(
                    rect = Rect(Offset.Zero, size),
                    cornerRadius = CornerRadius(cornerPx, cornerPx)
                )
            )
        }
        val cutouts = Path().apply {
            addOval(Rect(center = Offset(0f, notchY), radius = notchPx))
            addOval(Rect(center = Offset(size.width, notchY), radius = notchPx))
        }
        val finalPath = Path.combine(PathOperation.Difference, base, cutouts)
        return Outline.Generic(finalPath)
    }
}

/**
 * Editorial ticket-style summary card featuring semicircular side cutouts and a dashed tear line.
 */
@Composable
fun TicketSummaryCard(
    modifier: Modifier = Modifier,
    notchYFraction: Float = 0.56f,
    containerBrush: Brush = Brush.verticalGradient(
        colors = listOf(Color(0xFF1E3A34), Color(0xFF154E3E))
    ),
    dividerColor: Color = Color.White.copy(alpha = 0.34f),
    topContent: @Composable ColumnScope.() -> Unit,
    bottomContent: @Composable ColumnScope.() -> Unit
) {
    val shape = remember(notchYFraction) { TicketShape(notchYFraction = notchYFraction) }
    val notchPx = 11.dp
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(brush = containerBrush)
            .drawBehind {
                val y = size.height * notchYFraction
                val startX = notchPx.toPx() + 8.dp.toPx()
                val endX = size.width - notchPx.toPx() - 8.dp.toPx()
                drawLine(
                    color = dividerColor,
                    start = Offset(startX, y),
                    end = Offset(endX, y),
                    strokeWidth = 1.4.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                )
            }
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 18.dp),
                content = topContent
            )
            Spacer(Modifier.height(10.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 16.dp),
                content = bottomContent
            )
        }
    }
}

@Composable
fun InfoCard(
    modifier: Modifier = Modifier,
    containerColor: Color = AiHealthyColors.Surface.copy(alpha = 0.90f),
    borderColor: Color? = AiHealthyColors.Border.copy(alpha = 0.85f),
    contentPadding: PaddingValues = PaddingValues(AiHealthySpacing.CardPadding),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val interactionSource = if (onClick != null) remember { MutableInteractionSource() } else null
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null && interactionSource != null) {
                    Modifier
                        .pressScale(interactionSource, pressedScale = 0.975f)
                        .clip(RoundedCornerShape(AiHealthySpacing.CardRadius))
                        .clickable(
                            interactionSource = interactionSource,
                            indication = ripple(),
                            onClick = onClick
                        )
                } else {
                    Modifier
                }
            ),
        shape = RoundedCornerShape(AiHealthySpacing.CardRadius),
        color = containerColor,
        border = borderColor?.let { BorderStroke(1.dp, it) },
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = AiHealthyColors.TextPrimary,
            modifier = Modifier.weight(1f)
        )
        if (actionLabel != null && onActionClick != null) {
            TextButton(
                onClick = onActionClick,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = AiHealthyColors.PrimaryDark,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(100.dp),
        color = containerColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun EstimatedBadge(
    modifier: Modifier = Modifier,
    label: String = "Ước tính"
) {
    StatusPill(
        text = label,
        containerColor = AiHealthyColors.SurfaceLow,
        contentColor = AiHealthyColors.TextSecondary,
        modifier = modifier
    )
}

enum class BannerTone { INFO, WARNING, ERROR, SUCCESS }

@Composable
fun InlineBanner(
    message: String,
    tone: BannerTone,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    val (bg, fg, icon) = when (tone) {
        BannerTone.INFO -> Triple(AiHealthyColors.AccentBlueContainer, AiHealthyColors.OnAccentBlueContainer, Icons.Rounded.Info)
        BannerTone.WARNING -> Triple(AiHealthyColors.WarningContainer, AiHealthyColors.OnWarningContainer, Icons.Rounded.WarningAmber)
        BannerTone.ERROR -> Triple(AiHealthyColors.ErrorContainer, AiHealthyColors.OnErrorContainer, Icons.Rounded.ErrorOutline)
        BannerTone.SUCCESS -> Triple(AiHealthyColors.SuccessContainer, AiHealthyColors.OnSuccessContainer, Icons.Rounded.Info)
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(18.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = fg
                )
                if (actionLabel != null && onActionClick != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = fg,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable(onClick = onActionClick)
                    )
                }
            }
        }
    }
}

@Composable
fun DateSelector(
    dateLabel: String,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    modifier: Modifier = Modifier,
    onDateClick: (() -> Unit)? = null,
    canGoNext: Boolean = false
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = AiHealthyColors.Surface,
        border = BorderStroke(1.dp, AiHealthyColors.Border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onPreviousDay) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = "Ngày trước",
                    tint = AiHealthyColors.TextPrimary
                )
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .then(if (onDateClick != null) Modifier.clickable(onClick = onDateClick) else Modifier)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarToday,
                    contentDescription = null,
                    tint = AiHealthyColors.PrimaryDark,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = AiHealthyColors.TextPrimary
                )
            }
            IconButton(onClick = onNextDay, enabled = canGoNext) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Ngày sau",
                    tint = if (canGoNext) AiHealthyColors.TextPrimary else AiHealthyColors.Border
                )
            }
        }
    }
}

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    ctaLabel: String? = null,
    onCtaClick: (() -> Unit)? = null,
    iconContainerColor: Color = AiHealthyColors.PrimaryContainer,
    iconTint: Color = AiHealthyColors.PrimaryDark
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 28.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(iconContainerColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(30.dp)
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = AiHealthyColors.TextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = AiHealthyColors.TextSecondary,
            textAlign = TextAlign.Center
        )
        if (ctaLabel != null && onCtaClick != null) {
            Spacer(Modifier.height(20.dp))
            PrimaryButton(
                text = ctaLabel,
                onClick = onCtaClick,
                modifier = Modifier.width(220.dp)
            )
        }
    }
}

@Composable
fun ErrorState(
    title: String,
    description: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(AiHealthyColors.ErrorContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = AiHealthyColors.Error,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = AiHealthyColors.TextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = AiHealthyColors.TextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        PrimaryButton(text = "Thử lại", onClick = onRetry)
        if (secondaryActionLabel != null && onSecondaryAction != null) {
            Spacer(Modifier.height(10.dp))
            SecondaryButton(text = secondaryActionLabel, onClick = onSecondaryAction)
        }
    }
}

@Composable
fun LoadingState(
    message: String = "Đang tải dữ liệu...",
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            color = AiHealthyColors.PrimaryDark,
            strokeWidth = 3.dp,
            modifier = Modifier.size(36.dp)
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = AiHealthyColors.TextSecondary
        )
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissLabel: String = "Hủy",
    isDestructive: Boolean = false
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AiHealthyColors.Surface,
        titleContentColor = AiHealthyColors.TextPrimary,
        textContentColor = AiHealthyColors.TextSecondary,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDestructive) AiHealthyColors.Error else AiHealthyColors.Primary,
                    contentColor = if (isDestructive) AiHealthyColors.OnError else AiHealthyColors.OnPrimary
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(confirmLabel, style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(dismissLabel, color = AiHealthyColors.TextSecondary)
            }
        }
    )
}
