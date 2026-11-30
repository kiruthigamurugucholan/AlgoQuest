package com.example.myapplication

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.viewmodel.AuthViewModel

private val Bg = Color(0xFF0F1220)
private val TextPrimary = Color(0xFFF4F6FF)
private val TextSecondary = Color(0xFFC3CBE2)
private val TextMuted = Color(0xFF98A2C0)
private val Purple = Color(0xFF6C5CE7)
private val PurpleLight = Color(0xFFA29BFE)
private val LinkColor = Color(0xFFAA9FFF)
private val Green = Color(0xFF00E676)
private val Pink = Color(0xFFFF5C8A)
private val FieldBg = Color(0xFF1A1F36)
private val CardBg = Color(0xFF272347)
private val BorderColor = Color(0xFF303853)
private val Inter: FontFamily = FontFamily.SansSerif

enum class ForgotPasswordStep {
    REQUEST_LINK,
    RESET_PASSWORD,
    SUCCESS
}

@Composable
fun ForgotPasswordScreen(
    authViewModel: AuthViewModel? = null,
    initialEmail: String = "",
    initialToken: String = "",
    onNavigateToLogin: (prefilledEmail: String) -> Unit = {},
    onBack: () -> Unit = {}
) {
    var step by remember {
        mutableStateOf(if (initialToken.isNotBlank()) ForgotPasswordStep.RESET_PASSWORD else ForgotPasswordStep.REQUEST_LINK)
    }

    var email by remember { mutableStateOf(initialEmail) }
    var token by remember { mutableStateOf(initialToken) }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var isNewPasswordVisible by remember { mutableStateOf(false) }
    var isConfirmPasswordVisible by remember { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf("") }
    var successMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Back Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(FieldBg)
                    .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                    .clickable {
                        if (step == ForgotPasswordStep.RESET_PASSWORD && initialToken.isBlank()) {
                            step = ForgotPasswordStep.REQUEST_LINK
                            localError = ""
                        } else {
                            onBack()
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(16.dp)) {
                    val p = Path().apply {
                        moveTo(size.width * 0.65f, size.height * 0.2f)
                        lineTo(size.width * 0.35f, size.height * 0.5f)
                        lineTo(size.width * 0.65f, size.height * 0.8f)
                    }
                    drawPath(
                        path = p,
                        color = TextPrimary,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = "Back to Login",
                modifier = Modifier.clickable { onNavigateToLogin(email.trim()) },
                style = TextStyle(fontFamily = Inter, fontSize = 14.sp, color = TextSecondary)
            )
        }

        when (step) {
            ForgotPasswordStep.REQUEST_LINK -> {
                // Header
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ForgotPasswordShieldIcon(56.dp)
                    Text(
                        text = "Reset Password",
                        style = TextStyle(
                            fontFamily = Inter,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = TextPrimary
                        )
                    )
                    Text(
                        text = "Enter your registered email address below. We'll send you a secure link and code to reset your password.",
                        style = TextStyle(
                            fontFamily = Inter,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    )
                }

                // Email field
                AuthInputBox(
                    label = "Registered email",
                    value = email,
                    onValueChange = { email = it; localError = ""; successMessage = "" },
                    placeholder = "Enter your account email",
                    keyboardType = KeyboardType.Email,
                    icon = { d -> drawMailIcon(d) }
                )

                // Error message
                if (localError.isNotEmpty()) {
                    Text(
                        text = localError,
                        style = TextStyle(fontFamily = Inter, fontSize = 13.sp, color = Pink)
                    )
                }

                // Success message
                if (successMessage.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Green.copy(alpha = 0.12f))
                            .border(1.dp, Green.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .padding(14.dp)
                    ) {
                        Text(
                            text = successMessage,
                            style = TextStyle(fontFamily = Inter, fontSize = 13.sp, color = Green, lineHeight = 19.sp)
                        )
                    }
                }

                // Send Reset Link Button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isLoading) Purple.copy(alpha = 0.5f) else Purple)
                        .clickable(enabled = !isLoading) {
                            val cleanEmail = email.trim()
                            if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
                                localError = "Please enter a valid email address."
                                return@clickable
                            }
                            isLoading = true
                            localError = ""
                            if (authViewModel != null) {
                                authViewModel.forgotPassword(cleanEmail) { isSuccess, msg ->
                                    isLoading = false
                                    if (isSuccess) {
                                        successMessage = msg
                                    } else {
                                        localError = msg
                                    }
                                }
                            } else {
                                isLoading = false
                                successMessage = "A password reset link has been dispatched to your email."
                            }
                        },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Sending Link...",
                            style = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 15.sp, color = Color.White)
                        )
                    } else {
                        Text(
                            text = "Send Reset Link",
                            style = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Color.White)
                        )
                    }
                }

                // Switch to token entry
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Already have a reset code? ",
                        style = TextStyle(fontFamily = Inter, fontSize = 13.sp, color = TextMuted)
                    )
                    Text(
                        text = "Enter Code",
                        modifier = Modifier.clickable {
                            step = ForgotPasswordStep.RESET_PASSWORD
                            localError = ""
                        },
                        style = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = LinkColor)
                    )
                }
            }

            ForgotPasswordStep.RESET_PASSWORD -> {
                // Header
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ForgotPasswordKeyIcon(56.dp)
                    Text(
                        text = "Set New Password",
                        style = TextStyle(
                            fontFamily = Inter,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = TextPrimary
                        )
                    )
                    Text(
                        text = "Enter the reset code sent to your email and create a strong password.",
                        style = TextStyle(
                            fontFamily = Inter,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    )
                }

                // Reset Code / Token
                AuthInputBox(
                    label = "Reset Code / Token",
                    value = token,
                    onValueChange = { token = it; localError = "" },
                    placeholder = "Paste your single-use reset code",
                    keyboardType = KeyboardType.Text,
                    icon = { d -> drawKeyIcon(d) }
                )

                // New Password
                AuthInputBox(
                    label = "New Password",
                    value = newPassword,
                    onValueChange = { newPassword = it; localError = "" },
                    placeholder = "At least 8 characters",
                    keyboardType = KeyboardType.Password,
                    isPassword = !isNewPasswordVisible,
                    trailingIcon = {
                        Text(
                            text = if (isNewPasswordVisible) "Hide" else "Show",
                            modifier = Modifier.clickable { isNewPasswordVisible = !isNewPasswordVisible },
                            style = TextStyle(fontFamily = Inter, fontSize = 12.sp, color = LinkColor, fontWeight = FontWeight.Medium)
                        )
                    },
                    icon = { d -> drawLockIcon(d) }
                )

                // Confirm Password
                AuthInputBox(
                    label = "Confirm New Password",
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it; localError = "" },
                    placeholder = "Re-enter new password",
                    keyboardType = KeyboardType.Password,
                    isPassword = !isConfirmPasswordVisible,
                    trailingIcon = {
                        Text(
                            text = if (isConfirmPasswordVisible) "Hide" else "Show",
                            modifier = Modifier.clickable { isConfirmPasswordVisible = !isConfirmPasswordVisible },
                            style = TextStyle(fontFamily = Inter, fontSize = 12.sp, color = LinkColor, fontWeight = FontWeight.Medium)
                        )
                    },
                    icon = { d -> drawLockIcon(d) }
                )

                // Error message
                if (localError.isNotEmpty()) {
                    Text(
                        text = localError,
                        style = TextStyle(fontFamily = Inter, fontSize = 13.sp, color = Pink)
                    )
                }

                // Reset Password Submit Button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isLoading) Purple.copy(alpha = 0.5f) else Purple)
                        .clickable(enabled = !isLoading) {
                            val cleanToken = token.trim()
                            if (cleanToken.isEmpty()) {
                                localError = "Please enter the reset code from your email."
                                return@clickable
                            }
                            if (newPassword.length < 8) {
                                localError = "Password must be at least 8 characters long."
                                return@clickable
                            }
                            if (newPassword != confirmPassword) {
                                localError = "Passwords do not match."
                                return@clickable
                            }

                            isLoading = true
                            localError = ""
                            if (authViewModel != null) {
                                authViewModel.resetPassword(cleanToken, newPassword) { isSuccess, msg ->
                                    isLoading = false
                                    if (isSuccess) {
                                        step = ForgotPasswordStep.SUCCESS
                                    } else {
                                        localError = msg
                                    }
                                }
                            } else {
                                isLoading = false
                                step = ForgotPasswordStep.SUCCESS
                            }
                        },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Updating Password...",
                            style = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 15.sp, color = Color.White)
                        )
                    } else {
                        Text(
                            text = "Reset Password",
                            style = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Color.White)
                        )
                    }
                }
            }

            ForgotPasswordStep.SUCCESS -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 32.dp, bottom = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ForgotPasswordCheckIcon(64.dp)
                    Text(
                        text = "Password Reset Complete!",
                        style = TextStyle(
                            fontFamily = Inter,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = TextPrimary
                        )
                    )
                    Text(
                        text = "Your password has been successfully updated. You can now log in using your new password.",
                        style = TextStyle(
                            fontFamily = Inter,
                            fontSize = 14.sp,
                            lineHeight = 22.sp,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    )

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Purple)
                            .clickable {
                                onNavigateToLogin(email.trim())
                            },
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Proceed to Log In",
                            style = TextStyle(
                                fontFamily = Inter,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                color = Color.White
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthInputBox(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    trailingIcon: (@Composable () -> Unit)? = null,
    icon: (DrawScope) -> Unit
) {
    val fieldShape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = TextStyle(fontFamily = Inter, fontSize = 13.sp, color = TextSecondary)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(fieldShape)
                .background(FieldBg)
                .border(1.dp, BorderColor, fieldShape)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Canvas(modifier = Modifier.size(18.dp)) { icon(this) }
            Spacer(Modifier.width(10.dp))
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.weight(1f),
                textStyle = TextStyle(
                    fontFamily = Inter,
                    fontSize = 14.sp,
                    color = TextPrimary
                ),
                singleLine = true,
                visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                cursorBrush = SolidColor(PurpleLight),
                decorationBox = { inner ->
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = TextStyle(fontFamily = Inter, fontSize = 14.sp, color = TextMuted)
                        )
                    }
                    inner()
                }
            )
            if (trailingIcon != null) {
                Spacer(Modifier.width(8.dp))
                trailingIcon()
            }
        }
    }
}

@Composable
private fun ForgotPasswordShieldIcon(size: Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val s = this.size.width
        val path = Path().apply {
            moveTo(s * 0.5f, s * 0.1f)
            lineTo(s * 0.85f, s * 0.25f)
            lineTo(s * 0.85f, s * 0.55f)
            cubicTo(s * 0.85f, s * 0.75f, s * 0.5f, s * 0.92f, s * 0.5f, s * 0.92f)
            cubicTo(s * 0.5f, s * 0.92f, s * 0.15f, s * 0.75f, s * 0.15f, s * 0.55f)
            lineTo(s * 0.15f, s * 0.25f)
            close()
        }
        drawPath(path, color = Purple.copy(alpha = 0.25f))
        drawPath(path, color = PurpleLight, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun ForgotPasswordKeyIcon(size: Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val s = this.size.width
        drawCircle(
            color = PurpleLight,
            radius = s * 0.2f,
            center = Offset(s * 0.35f, s * 0.45f),
            style = Stroke(width = 2.dp.toPx())
        )
        drawLine(
            color = PurpleLight,
            start = Offset(s * 0.5f, s * 0.5f),
            end = Offset(s * 0.85f, s * 0.75f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = PurpleLight,
            start = Offset(s * 0.7f, s * 0.65f),
            end = Offset(s * 0.75f, s * 0.58f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun ForgotPasswordCheckIcon(size: Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val s = this.size.width
        drawCircle(color = Green.copy(alpha = 0.15f), radius = s * 0.45f)
        drawCircle(color = Green, radius = s * 0.45f, style = Stroke(width = 2.dp.toPx()))
        val check = Path().apply {
            moveTo(s * 0.3f, s * 0.5f)
            lineTo(s * 0.45f, s * 0.65f)
            lineTo(s * 0.72f, s * 0.35f)
        }
        drawPath(check, color = Green, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

private fun drawMailIcon(d: DrawScope) {
    val k = d.size.width / 18f
    val c = TextMuted
    d.drawRoundRect(
        color = c,
        topLeft = Offset(2f * k, 4f * k),
        size = Size(14f * k, 10f * k),
        cornerRadius = CornerRadius(2f * k),
        style = Stroke(width = 1.5f * k, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    d.drawLine(c, Offset(2.5f * k, 5.5f * k), Offset(9f * k, 10f * k), 1.5f * k, StrokeCap.Round)
    d.drawLine(c, Offset(9f * k, 10f * k), Offset(15.5f * k, 5.5f * k), 1.5f * k, StrokeCap.Round)
}

private fun drawLockIcon(d: DrawScope) {
    val k = d.size.width / 18f
    val c = TextMuted
    d.drawRoundRect(
        color = c,
        topLeft = Offset(3f * k, 8f * k),
        size = Size(12f * k, 8f * k),
        cornerRadius = CornerRadius(2f * k),
        style = Stroke(width = 1.5f * k, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    d.drawArc(
        color = c,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(5.5f * k, 2.5f * k),
        size = Size(7f * k, 7f * k),
        style = Stroke(width = 1.5f * k, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun drawKeyIcon(d: DrawScope) {
    val k = d.size.width / 18f
    val c = TextMuted
    d.drawCircle(color = c, radius = 3.5f * k, center = Offset(6f * k, 8f * k), style = Stroke(width = 1.5f * k))
    d.drawLine(color = c, start = Offset(8.5f * k, 10.5f * k), end = Offset(15f * k, 17f * k), strokeWidth = 1.5f * k, cap = StrokeCap.Round)
    d.drawLine(color = c, start = Offset(12.5f * k, 14.5f * k), end = Offset(14f * k, 13f * k), strokeWidth = 1.5f * k, cap = StrokeCap.Round)
}
