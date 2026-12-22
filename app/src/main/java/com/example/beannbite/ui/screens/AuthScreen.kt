package com.example.beannbite.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.beannbite.model.PasswordStrength
import com.example.beannbite.model.isValidEmail
import com.example.beannbite.model.passwordStrength
import com.example.beannbite.ui.components.CafeTextField
import com.example.beannbite.ui.components.CupBuddy
import com.example.beannbite.ui.components.CupMood
import com.example.beannbite.ui.components.PrimaryButton
import com.example.beannbite.ui.theme.Espresso
import com.example.beannbite.ui.theme.Milk
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class Field { Name, Email, Password, Confirm }

/** Log in and sign up on one screen, so switching keeps whatever was already typed. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthScreen(
    savedEmail: String,
    onLogin: (email: String) -> Unit,
    onSignup: (name: String, email: String) -> Unit
) {
    var signingUp by rememberSaveable { mutableStateOf(savedEmail.isEmpty()) }
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf(savedEmail) }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }

    var focused by remember { mutableStateOf<Field?>(null) }
    var revealed by remember { mutableStateOf(setOf<Field>()) }
    // Fields the user has left; errors wait until then so nobody is told off mid-word
    var visited by remember { mutableStateOf(setOf<Field>()) }
    var done by remember { mutableStateOf(false) }

    val problems: Map<Field, String> = buildMap {
        if (signingUp && name.isBlank()) put(Field.Name, "Enter your name")
        if (!isValidEmail(email)) put(Field.Email, "Enter an email like name@example.com")
        if (signingUp) {
            if (passwordStrength(password) == PasswordStrength.TooShort) put(Field.Password, "Use at least 6 characters")
            if (confirm.isEmpty() || confirm != password) put(Field.Confirm, "Passwords don't match")
        } else if (password.isEmpty()) put(Field.Password, "Enter your password")
    }
    val fields = if (signingUp) Field.entries else listOf(Field.Email, Field.Password)
    fun errorFor(field: Field) = problems[field].takeIf { field in visited }

    val requesters = remember { Field.entries.associateWith { FocusRequester() } }
    val focusManager = LocalFocusManager.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val shake = remember { Animatable(0f) }

    fun onFocus(field: Field, hasFocus: Boolean) {
        if (hasFocus) focused = field
        else if (focused == field) {
            focused = null
            val text = when (field) {
                Field.Name -> name
                Field.Email -> email
                Field.Password -> password
                Field.Confirm -> confirm
            }
            if (text.isNotEmpty()) visited = visited + field
        }
    }

    fun submit() {
        if (done) return
        val firstProblem = fields.firstOrNull { it in problems }
        if (firstProblem != null) {
            visited = fields.toSet()
            requesters.getValue(firstProblem).requestFocus()
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            scope.launch {
                shake.snapTo(0f)
                shake.animateTo(0f, keyframes {
                    durationMillis = 420
                    -14f at 60; 14f at 140; -9f at 220; 9f at 300; -4f at 360
                })
            }
            return
        }
        done = true
        focusManager.clearFocus()
        scope.launch {
            delay(900) // let the cup celebrate
            if (signingUp) onSignup(name, email) else onLogin(email)
        }
    }

    val typedLength = when (focused) {
        Field.Name -> name.length
        Field.Email -> email.length
        else -> 0
    }
    val watching = focused == Field.Name || focused == Field.Email
    val mood = when {
        done -> CupMood.Happy
        focused == Field.Password || focused == Field.Confirm ->
            if (focused in revealed) CupMood.Peeking else CupMood.EyesClosed
        else -> CupMood.Watching
    }
    val compact = WindowInsets.isImeVisible
    val cupSize by animateDpAsState(if (compact) 104.dp else 164.dp, label = "cup")

    Column(Modifier.fillMaxSize().background(Espresso).imePadding()) {
        Column(
            Modifier.fillMaxWidth().statusBarsPadding().padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CupBuddy(
                fill = (fields.size - problems.size) / fields.size.toFloat(),
                lookX = if (watching) (typedLength / 12f - 1f).coerceIn(-1f, 1f) else 0f,
                lookY = if (watching) 1f else 0f,
                mood = mood,
                modifier = Modifier.size(cupSize).graphicsLayer { translationX = shake.value.dp.toPx() }
            )
            AnimatedVisibility(!compact) {
                AnimatedContent(
                    targetState = when {
                        done -> if (signingUp) "You're all set" else "Good to see you"
                        signingUp -> "Create your account"
                        else -> "Welcome back"
                    },
                    transitionSpec = {
                        (fadeIn() + slideInVertically { it / 2 }) togetherWith (fadeOut() + slideOutVertically { -it / 2 })
                    },
                    contentAlignment = Alignment.Center,
                    label = "title"
                ) {
                    Text(
                        it,
                        style = MaterialTheme.typography.headlineLarge,
                        color = Milk,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
                    )
                }
            }
        }
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(24.dp)
        ) {
            ModeSwitch(signingUp, enabled = !done) {
                signingUp = it
                visited = emptySet()
                focusManager.clearFocus()
            }
            Spacer(Modifier.height(18.dp))

            AnimatedVisibility(signingUp) {
                CafeTextField(
                    name, { name = it }, "Full name",
                    modifier = Modifier.padding(bottom = 10.dp).focusRequester(requesters.getValue(Field.Name)),
                    error = errorFor(Field.Name),
                    leadingIcon = Icons.Default.Person,
                    isValid = Field.Name !in problems,
                    onFocusChange = { onFocus(Field.Name, it) },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next
                    )
                )
            }
            CafeTextField(
                email, { email = it }, "Email",
                modifier = Modifier.padding(bottom = 10.dp).focusRequester(requesters.getValue(Field.Email)),
                error = errorFor(Field.Email),
                leadingIcon = Icons.Default.Email,
                isValid = Field.Email !in problems,
                onFocusChange = { onFocus(Field.Email, it) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next)
            )
            CafeTextField(
                password, { password = it }, "Password",
                modifier = Modifier.focusRequester(requesters.getValue(Field.Password)),
                error = errorFor(Field.Password),
                leadingIcon = Icons.Default.Lock,
                isPassword = true,
                onFocusChange = { onFocus(Field.Password, it) },
                onRevealChange = { revealed = if (it) revealed + Field.Password else revealed - Field.Password },
                keyboardOptions = KeyboardOptions(imeAction = if (signingUp) ImeAction.Next else ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onNext = { requesters.getValue(Field.Confirm).requestFocus() },
                    onDone = { submit() }
                )
            )
            AnimatedVisibility(signingUp) {
                Column {
                    AnimatedVisibility(password.isNotEmpty()) { StrengthMeter(passwordStrength(password)) }
                    CafeTextField(
                        confirm, { confirm = it }, "Confirm password",
                        modifier = Modifier.padding(top = 10.dp).focusRequester(requesters.getValue(Field.Confirm)),
                        error = errorFor(Field.Confirm),
                        leadingIcon = Icons.Default.Lock,
                        isPassword = true,
                        isValid = Field.Confirm !in problems,
                        onFocusChange = { onFocus(Field.Confirm, it) },
                        onRevealChange = { revealed = if (it) revealed + Field.Confirm else revealed - Field.Confirm },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { submit() })
                    )
                }
            }
            Spacer(Modifier.height(22.dp))
            PrimaryButton(if (signingUp) "Create account" else "Log in", ::submit, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun ModeSwitch(signingUp: Boolean, enabled: Boolean, onChange: (Boolean) -> Unit) {
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(
        Modifier.fillMaxWidth().clip(CircleShape).background(colors.surfaceVariant).padding(4.dp)
    ) {
        val half = maxWidth / 2
        val x by animateDpAsState(
            if (signingUp) half else 0.dp, spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow), label = "switch"
        )
        Box(Modifier.offset(x = x).size(half, 48.dp).clip(CircleShape).background(colors.primary))
        Row {
            listOf("Log in" to false, "Sign up" to true).forEach { (label, value) ->
                val selected = signingUp == value
                val textColor by animateColorAsState(
                    if (selected) colors.onPrimary else colors.onSurfaceVariant, label = "tab"
                )
                Box(
                    Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(CircleShape)
                        .selectable(selected, enabled = enabled, role = Role.Tab) { if (!selected) onChange(value) },
                    contentAlignment = Alignment.Center
                ) { Text(label, style = MaterialTheme.typography.labelLarge, color = textColor) }
            }
        }
    }
}

@Composable
private fun StrengthMeter(strength: PasswordStrength) {
    val colors = MaterialTheme.colorScheme
    val tint by animateColorAsState(
        if (strength <= PasswordStrength.Weak) colors.error else colors.secondary, label = "strength"
    )
    Row(
        Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        repeat(PasswordStrength.entries.size) { index ->
            val filled by animateFloatAsState(if (index <= strength.ordinal) 1f else 0f, label = "bar")
            Box(Modifier.weight(1f).height(5.dp).clip(CircleShape).background(colors.outlineVariant)) {
                Box(Modifier.fillMaxHeight().fillMaxWidth(filled.coerceIn(0f, 1f)).background(tint))
            }
        }
        Text(
            strength.label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            textAlign = TextAlign.End,
            modifier = Modifier.widthIn(min = 64.dp)
        )
    }
}
