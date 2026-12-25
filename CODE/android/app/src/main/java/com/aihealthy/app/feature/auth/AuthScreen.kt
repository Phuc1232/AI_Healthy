package com.aihealthy.app.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aihealthy.app.core.components.AiHealthyBackground
import com.aihealthy.app.core.components.AppTextField
import com.aihealthy.app.core.components.BannerTone
import com.aihealthy.app.core.components.InlineBanner
import com.aihealthy.app.core.components.MascotIllustration
import com.aihealthy.app.core.components.MascotType
import com.aihealthy.app.core.components.PrimaryButton
import com.aihealthy.app.core.components.ScreenWorld
import com.aihealthy.app.core.design.colors.AiHealthyColors
import com.aihealthy.app.core.design.dimensions.AiHealthySpacing
import com.aihealthy.app.core.design.theme.AiHealthyTheme
import com.aihealthy.app.domain.usecase.ValidationRules

@Composable
fun AuthScreen(
    isLoading: Boolean = false,
    serverError: String? = null,
    initialRegisterMode: Boolean = false,
    prefilledName: String = "",
    setupSummaryNote: String? = null,
    onSubmitSuccess: (isRegister: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var isRegisterMode by remember { mutableStateOf(initialRegisterMode) }
    val scrollState = rememberScrollState()

    AiHealthyBackground(world = ScreenWorld.AUTH, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(scrollState)
                .padding(horizontal = AiHealthySpacing.ScreenHorizontal, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AuthHeader(isRegisterMode = isRegisterMode)

            if (!setupSummaryNote.isNullOrBlank()) {
                InlineBanner(message = setupSummaryNote, tone = BannerTone.SUCCESS)
            }

            if (!serverError.isNullOrBlank()) {
                InlineBanner(message = serverError, tone = BannerTone.ERROR)
            }

            // Typing state is isolated inside AuthFormContent so keystrokes do not recompose
            // AiHealthyBackground, AuthHeader, or banners above.
            AuthFormContent(
                isRegisterMode = isRegisterMode,
                isLoading = isLoading,
                prefilledName = prefilledName,
                onToggleMode = { isRegisterMode = !isRegisterMode },
                onSubmitSuccess = onSubmitSuccess
            )
        }
    }
}

@Composable
private fun AuthHeader(isRegisterMode: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Spacer(Modifier.height(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MascotIllustration(
                mascot = MascotType.NOURI,
                size = 56.dp,
                contentDescription = null
            )
            Text(
                text = "AI Healthy",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = AiHealthyColors.PrimaryDark
            )
        }
        Text(
            text = if (isRegisterMode) "Tạo tài khoản AI Healthy" else "Đăng nhập",
            style = MaterialTheme.typography.headlineMedium,
            color = AiHealthyColors.TextPrimary
        )
        Text(
            text = if (isRegisterMode) {
                "Bắt đầu theo dõi dinh dưỡng, vận động và mục tiêu sức khỏe cá nhân."
            } else {
                "Tiếp tục hành trình theo dõi dinh dưỡng và vận động của bạn."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = AiHealthyColors.TextSecondary
        )
    }
}

@Composable
private fun AuthFormContent(
    isRegisterMode: Boolean,
    isLoading: Boolean,
    prefilledName: String,
    onToggleMode: () -> Unit,
    onSubmitSuccess: (isRegister: Boolean) -> Unit
) {
    val focusManager = LocalFocusManager.current
    var fullName by remember { mutableStateOf(prefilledName) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    fun validateAndSubmit() {
        nameError = if (isRegisterMode && fullName.isBlank()) "Vui lòng nhập họ tên" else null
        emailError = when {
            email.isBlank() -> "Vui lòng nhập email"
            !email.contains("@") || !email.contains(".") -> "Email chưa đúng định dạng"
            else -> null
        }
        passwordError = ValidationRules.validatePassword(password)
        if (nameError == null && emailError == null && passwordError == null) {
            focusManager.clearFocus()
            onSubmitSuccess(isRegisterMode)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (isRegisterMode) {
            AppTextField(
                value = fullName,
                onValueChange = {
                    fullName = it
                    nameError = null
                },
                label = "Họ và tên",
                leadingIcon = Icons.Rounded.Person,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                errorMessage = nameError,
                enabled = !isLoading
            )
        }

        AppTextField(
            value = email,
            onValueChange = {
                email = it
                emailError = null
            },
            label = "Email",
            placeholder = "ten@example.com",
            leadingIcon = Icons.Rounded.Email,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            errorMessage = emailError,
            enabled = !isLoading
        )

        AppTextField(
            value = password,
            onValueChange = {
                password = it
                passwordError = null
            },
            label = "Mật khẩu",
            leadingIcon = Icons.Rounded.Lock,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { validateAndSubmit() }),
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = if (passwordVisible) "Ẩn mật khẩu" else "Hiện mật khẩu",
                        tint = AiHealthyColors.TextSecondary
                    )
                }
            },
            supportingText = if (isRegisterMode) "Từ ${ValidationRules.PASSWORD_MIN_LENGTH} – ${ValidationRules.PASSWORD_MAX_LENGTH} ký tự" else null,
            errorMessage = passwordError,
            enabled = !isLoading
        )

        Spacer(Modifier.height(6.dp))

        PrimaryButton(
            text = if (isRegisterMode) "Đăng ký" else "Đăng nhập",
            isLoading = isLoading,
            onClick = ::validateAndSubmit
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isRegisterMode) "Đã có tài khoản?" else "Chưa có tài khoản?",
                style = MaterialTheme.typography.bodyMedium,
                color = AiHealthyColors.TextSecondary
            )
            TextButton(
                onClick = {
                    nameError = null
                    emailError = null
                    passwordError = null
                    onToggleMode()
                },
                enabled = !isLoading
            ) {
                Text(
                    text = if (isRegisterMode) "Đăng nhập" else "Đăng ký ngay",
                    fontWeight = FontWeight.SemiBold,
                    color = AiHealthyColors.PrimaryDark
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AuthScreenPreview() {
    AiHealthyTheme {
        AuthScreen(onSubmitSuccess = {})
    }
}
