package com.example.ui.screens.auth

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.InterestCategory
import com.example.data.University
import com.example.ui.components.InterestTagChip
import com.example.ui.components.UniCard
import com.example.ui.components.UniImage
import com.example.ui.components.UniWordmark
import com.example.ui.state.UniViewModel
import com.example.ui.theme.UniTeal
import com.example.ui.theme.UniTealSoft
import kotlinx.coroutines.delay

enum class OnboardingStep {
    WELCOME,
    AUTH_SIGNUP,
    AUTH_LOGIN,
    VERIFY_EMAIL,
    SELECT_UNIVERSITY,
    STUDENT_VERIFICATION,
    VERIFIED_SUCCESS,
    PROFILE_SETUP,
    INTERESTS,
}

@Composable
fun OnboardingFlowScreen(
    viewModel: UniViewModel,
    onFinishOnboarding: () -> Unit,
) {
    var step by remember { mutableStateOf(OnboardingStep.WELCOME) }
    var email by remember { mutableStateOf("maya.chen@stanford.edu") }
    var password by remember { mutableStateOf("campus2026") }
    var fullName by remember { mutableStateOf("Maya Chen") }
    var username by remember { mutableStateOf("mayachen") }
    var bio by remember { mutableStateOf("CS junior building student tools & shooting campus film.") }
    var selectedUniversity by remember { mutableStateOf(viewModel.universities.first()) }
    var selectedFaculty by remember { mutableStateOf(viewModel.faculties.first()) }
    var selectedLevel by remember { mutableStateOf(viewModel.academicLevels[2]) }
    val selectedInterests = remember { mutableStateListOf("AI", "Photography", "Startups", "Music") }
    var acceptedTerms by remember { mutableStateOf(true) }
    var showForgotSheet by remember { mutableStateOf(false) }

    BackHandler(enabled = step != OnboardingStep.WELCOME) {
        step = when (step) {
            OnboardingStep.AUTH_SIGNUP, OnboardingStep.AUTH_LOGIN -> OnboardingStep.WELCOME
            OnboardingStep.VERIFY_EMAIL -> OnboardingStep.AUTH_SIGNUP
            OnboardingStep.SELECT_UNIVERSITY -> OnboardingStep.VERIFY_EMAIL
            OnboardingStep.STUDENT_VERIFICATION -> OnboardingStep.SELECT_UNIVERSITY
            OnboardingStep.VERIFIED_SUCCESS -> OnboardingStep.STUDENT_VERIFICATION
            OnboardingStep.PROFILE_SETUP -> OnboardingStep.VERIFIED_SUCCESS
            OnboardingStep.INTERESTS -> OnboardingStep.PROFILE_SETUP
            OnboardingStep.WELCOME -> OnboardingStep.WELCOME
        }
    }

    val progress = when (step) {
        OnboardingStep.WELCOME, OnboardingStep.AUTH_LOGIN -> 0f
        OnboardingStep.AUTH_SIGNUP -> 0.16f
        OnboardingStep.VERIFY_EMAIL -> 0.32f
        OnboardingStep.SELECT_UNIVERSITY -> 0.48f
        OnboardingStep.STUDENT_VERIFICATION -> 0.64f
        OnboardingStep.VERIFIED_SUCCESS -> 0.74f
        OnboardingStep.PROFILE_SETUP -> 0.86f
        OnboardingStep.INTERESTS -> 1f
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp),
        ) {
            if (step != OnboardingStep.WELCOME && step != OnboardingStep.VERIFIED_SUCCESS) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = {
                        step = when (step) {
                            OnboardingStep.AUTH_SIGNUP, OnboardingStep.AUTH_LOGIN -> OnboardingStep.WELCOME
                            OnboardingStep.VERIFY_EMAIL -> OnboardingStep.AUTH_SIGNUP
                            OnboardingStep.SELECT_UNIVERSITY -> OnboardingStep.VERIFY_EMAIL
                            OnboardingStep.STUDENT_VERIFICATION -> OnboardingStep.SELECT_UNIVERSITY
                            OnboardingStep.PROFILE_SETUP -> OnboardingStep.VERIFIED_SUCCESS
                            OnboardingStep.INTERESTS -> OnboardingStep.PROFILE_SETUP
                            else -> OnboardingStep.WELCOME
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    if (progress > 0f) {
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 12.dp)
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                        )
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                    TextButton(onClick = onFinishOnboarding) {
                        Text("Skip")
                    }
                }
            }

            AnimatedContent(
                targetState = step,
                label = "onboardingStep",
                modifier = Modifier.weight(1f),
            ) { current ->
                when (current) {
                    OnboardingStep.WELCOME -> WelcomeStep(
                        onGetStarted = { step = OnboardingStep.AUTH_SIGNUP },
                        onSignIn = { step = OnboardingStep.AUTH_LOGIN },
                        onPreview = onFinishOnboarding,
                    )
                    OnboardingStep.AUTH_SIGNUP -> AuthStep(
                        isSignUp = true,
                        email = email,
                        onEmailChange = { email = it },
                        password = password,
                        onPasswordChange = { password = it },
                        acceptedTerms = acceptedTerms,
                        onTermsChange = { acceptedTerms = it },
                        onPrimaryAction = { step = OnboardingStep.VERIFY_EMAIL },
                        onSecondaryAction = { step = OnboardingStep.AUTH_LOGIN },
                        onForgotPassword = { showForgotSheet = true },
                    )
                    OnboardingStep.AUTH_LOGIN -> AuthStep(
                        isSignUp = false,
                        email = email,
                        onEmailChange = { email = it },
                        password = password,
                        onPasswordChange = { password = it },
                        acceptedTerms = acceptedTerms,
                        onTermsChange = { acceptedTerms = it },
                        onPrimaryAction = onFinishOnboarding,
                        onSecondaryAction = { step = OnboardingStep.AUTH_SIGNUP },
                        onForgotPassword = { showForgotSheet = true },
                    )
                    OnboardingStep.VERIFY_EMAIL -> EmailVerifyStep(
                        email = email,
                        onVerified = { step = OnboardingStep.SELECT_UNIVERSITY },
                    )
                    OnboardingStep.SELECT_UNIVERSITY -> SelectUniversityStep(
                        universities = viewModel.universities,
                        selected = selectedUniversity,
                        onSelect = { selectedUniversity = it },
                        onContinue = { step = OnboardingStep.STUDENT_VERIFICATION },
                    )
                    OnboardingStep.STUDENT_VERIFICATION -> StudentVerificationStep(
                        university = selectedUniversity,
                        onComplete = { step = OnboardingStep.VERIFIED_SUCCESS },
                    )
                    OnboardingStep.VERIFIED_SUCCESS -> VerifiedSuccessStep(
                        university = selectedUniversity,
                        onContinue = { step = OnboardingStep.PROFILE_SETUP },
                    )
                    OnboardingStep.PROFILE_SETUP -> ProfileSetupStep(
                        fullName = fullName,
                        onNameChange = { fullName = it },
                        username = username,
                        onUsernameChange = { username = it },
                        bio = bio,
                        onBioChange = { bio = it },
                        faculties = viewModel.faculties,
                        selectedFaculty = selectedFaculty,
                        onFacultySelect = { selectedFaculty = it },
                        levels = viewModel.academicLevels,
                        selectedLevel = selectedLevel,
                        onLevelSelect = { selectedLevel = it },
                        onContinue = { step = OnboardingStep.INTERESTS },
                    )
                    OnboardingStep.INTERESTS -> InterestsStep(
                        categories = viewModel.interestCategories,
                        selectedTags = selectedInterests,
                        onToggleTag = { tag ->
                            if (selectedInterests.contains(tag)) selectedInterests.remove(tag)
                            else selectedInterests.add(tag)
                        },
                        onFinish = {
                            viewModel.updateProfile(
                                displayName = fullName,
                                username = username,
                                bio = bio,
                                university = selectedUniversity,
                                faculty = selectedFaculty,
                                academicLevel = selectedLevel,
                                interests = selectedInterests.toList(),
                                isVerified = true,
                            )
                            onFinishOnboarding()
                        },
                    )
                }
            }
        }
    }

    if (showForgotSheet) {
        ForgotPasswordSheet(
            initialEmail = email,
            onDismiss = { showForgotSheet = false },
            onSend = {
                showForgotSheet = false
                viewModel.showToast("Recovery link sent to $it")
            },
        )
    }
}

@Composable
private fun WelcomeStep(
    onGetStarted: () -> Unit,
    onSignIn: () -> Unit,
    onPreview: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            UniWordmark()
            Surface(
                shape = RoundedCornerShape(50),
                color = UniTealSoft,
            ) {
                Text(
                    text = "Verified Campuses",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = UniTeal,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        UniImage(
            resId = R.drawable.img_onboarding_campus,
            contentDescription = "University students walking through sunlit campus archway",
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(3.6f / 4f)
                .clip(RoundedCornerShape(24.dp)),
        )

        Spacer(Modifier.height(24.dp))
        Text(
            text = "Your campus.\nYour people. Your world.",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Meet verified students, join communities, find study partners, and explore everything happening on campus.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onGetStarted,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("get_started_button"),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text("Get Started", style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = onSignIn,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("sign_in_button"),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text("I already have an account", style = MaterialTheme.typography.titleSmall)
        }
        Spacer(Modifier.height(4.dp))
        TextButton(
            onClick = onPreview,
            modifier = Modifier.testTag("preview_campus_button"),
        ) {
            Text("Explore Campus Preview", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun AuthStep(
    isSignUp: Boolean,
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    acceptedTerms: Boolean,
    onTermsChange: (Boolean) -> Unit,
    onPrimaryAction: () -> Unit,
    onSecondaryAction: () -> Unit,
    onForgotPassword: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
    ) {
        Text(
            text = if (isSignUp) "Create your UNI account" else "Welcome back",
            style = MaterialTheme.typography.headlineLarge,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (isSignUp) "Use your university email to unlock verified campus access." else "Sign in to reconnect with your campus.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(
            value = email,
            onValueChange = onEmailChange,
            label = { Text("University Email") },
            placeholder = { Text("you@university.edu") },
            leadingIcon = { Icon(Icons.Outlined.Email, null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("auth_email_input"),
            shape = RoundedCornerShape(14.dp),
            singleLine = true,
        )
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = { Text("Password") },
            leadingIcon = { Icon(Icons.Outlined.Lock, null) },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("auth_password_input"),
            shape = RoundedCornerShape(14.dp),
            singleLine = true,
        )
        if (!isSignUp) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onForgotPassword) {
                    Text("Forgot password?")
                }
            }
        } else {
            Spacer(Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onTermsChange(!acceptedTerms) }
                    .padding(vertical = 4.dp),
            ) {
                Checkbox(checked = acceptedTerms, onCheckedChange = onTermsChange)
                Text(
                    text = "I agree to UNI's Terms of Service, Campus Safety Guidelines, and Privacy Policy.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onPrimaryAction,
            enabled = email.contains("@") && password.length >= 4 && (!isSignUp || acceptedTerms),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("auth_submit_button"),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text(if (isSignUp) "Continue" else "Sign In")
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (isSignUp) "Already verified?" else "New to UNI?",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(onClick = onSecondaryAction) {
                Text(if (isSignUp) "Sign In" else "Create Account")
            }
        }
    }
}

@Composable
private fun EmailVerifyStep(email: String, onVerified: () -> Unit) {
    var code by remember { mutableStateOf("482910") }
    var countdown by remember { mutableIntStateOf(30) }
    LaunchedEffect(Unit) {
        while (countdown > 0) {
            delay(1000)
            countdown--
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
    ) {
        Text("Check your inbox", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(8.dp))
        Text(
            text = "We sent a 6-digit verification code to $email to confirm your student status.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(
            value = code,
            onValueChange = { if (it.length <= 6) code = it },
            label = { Text("6-digit verification code") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("verify_code_input"),
            shape = RoundedCornerShape(14.dp),
            singleLine = true,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = if (countdown > 0) "Resend code in ${countdown}s" else "Didn't get it? Tap to resend.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onVerified,
            enabled = code.length == 6,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("verify_email_button"),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text("Verify Email")
        }
    }
}

@Composable
private fun SelectUniversityStep(
    universities: List<University>,
    selected: University,
    onSelect: (University) -> Unit,
    onContinue: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query, universities) {
        universities.filter {
            it.name.contains(query, ignoreCase = true) || it.city.contains(query, ignoreCase = true)
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 12.dp),
    ) {
        Text("Select your university", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(6.dp))
        Text(
            text = "UNI is built campus-first so your feed, communities, and events match your world.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search university or city") },
            leadingIcon = { Icon(Icons.Outlined.Search, null) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            singleLine = true,
        )
        Spacer(Modifier.height(12.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            filtered.forEach { uni ->
                val isSelected = uni.id == selected.id
                Surface(
                    onClick = { onSelect(uni) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        if (isSelected) 1.5.dp else 1.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Outlined.School, null, tint = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(uni.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${uni.city} · @${uni.domain}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (isSelected) {
                            Icon(Icons.Filled.CheckCircle, null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onContinue,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text("Continue with ${selected.shortName}")
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun StudentVerificationStep(university: University, onComplete: () -> Unit) {
    var pickedIdUri by remember { mutableStateOf<Uri?>(null) }
    var checking by remember { mutableStateOf(false) }
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> pickedIdUri = uri },
    )

    LaunchedEffect(checking) {
        if (checking) {
            delay(1100)
            onComplete()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
    ) {
        Text("Verify student status", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Only verified ${university.shortName} students can enter campus communities. Your ID photo is never shown publicly.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(20.dp))
        UniCard(
            onClick = {
                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (pickedIdUri != null) Icons.Filled.CheckCircle else Icons.Outlined.UploadFile,
                        contentDescription = null,
                        tint = if (pickedIdUri != null) UniTeal else MaterialTheme.colorScheme.primary,
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = if (pickedIdUri != null) "Student ID attached" else "Upload Student ID (Optional)",
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Uses Android Photo Picker — zero storage permission needed.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = UniTealSoft,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.Badge, null, tint = UniTeal)
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "Instant @${university.domain} verification is active for your email.",
                    style = MaterialTheme.typography.bodySmall,
                    color = UniTeal,
                )
            }
        }
        Spacer(Modifier.height(28.dp))
        Button(
            onClick = { checking = true },
            enabled = !checking,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("verify_student_button"),
            shape = RoundedCornerShape(16.dp),
        ) {
            if (checking) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp,
                )
                Spacer(Modifier.width(10.dp))
                Text("Verifying...")
            } else {
                Text("Complete Verification")
            }
        }
    }
}

@Composable
private fun VerifiedSuccessStep(university: University, onContinue: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .background(UniTealSoft),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "Verified",
                tint = UniTeal,
                modifier = Modifier.size(48.dp),
            )
        }
        Spacer(Modifier.height(24.dp))
        Text(
            text = "You're verified!",
            style = MaterialTheme.typography.displaySmall,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Welcome to ${university.name} on UNI. Let's personalize your profile and interests.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(32.dp))
        Button(
            onClick = onContinue,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text("Set Up My Profile")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileSetupStep(
    fullName: String,
    onNameChange: (String) -> Unit,
    username: String,
    onUsernameChange: (String) -> Unit,
    bio: String,
    onBioChange: (String) -> Unit,
    faculties: List<String>,
    selectedFaculty: String,
    onFacultySelect: (String) -> Unit,
    levels: List<String>,
    selectedLevel: String,
    onLevelSelect: (String) -> Unit,
    onContinue: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 12.dp),
    ) {
        Text("Build your profile", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Help classmates and clubs recognize you around campus.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = fullName,
            onValueChange = onNameChange,
            label = { Text("Full Name") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            singleLine = true,
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = username,
            onValueChange = onUsernameChange,
            label = { Text("Username") },
            prefix = { Text("@") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            singleLine = true,
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = bio,
            onValueChange = onBioChange,
            label = { Text("Short Bio") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            minLines = 2,
        )
        Spacer(Modifier.height(18.dp))
        Text("Faculty", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            faculties.forEach { fac ->
                InterestTagChip(
                    label = fac,
                    selected = fac == selectedFaculty,
                    onClick = { onFacultySelect(fac) },
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("Academic Level", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            levels.forEach { lvl ->
                InterestTagChip(
                    label = lvl,
                    selected = lvl == selectedLevel,
                    onClick = { onLevelSelect(lvl) },
                )
            }
        }
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onContinue,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text("Choose Interests")
        }
        Spacer(Modifier.height(16.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InterestsStep(
    categories: List<InterestCategory>,
    selectedTags: List<String>,
    onToggleTag: (String) -> Unit,
    onFinish: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 12.dp),
    ) {
        Text("Pick your interests", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Selected (${selectedTags.size}) — powers your feed, student recommendations, and communities.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            categories.forEach { cat ->
                Column {
                    Text(
                        text = "${cat.emoji}  ${cat.name}",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        cat.tags.forEach { tag ->
                            InterestTagChip(
                                label = tag,
                                selected = selectedTags.contains(tag),
                                onClick = { onToggleTag(tag) },
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onFinish,
            enabled = selectedTags.isNotEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("finish_onboarding_button"),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text("Enter UNI Campus")
        }
        Spacer(Modifier.height(8.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ForgotPasswordSheet(
    initialEmail: String,
    onDismiss: () -> Unit,
    onSend: (String) -> Unit,
) {
    var recoveryEmail by remember { mutableStateOf(initialEmail) }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
        ) {
            Text("Reset password", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(6.dp))
            Text(
                "Enter your university email to receive a password reset link.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = recoveryEmail,
                onValueChange = { recoveryEmail = it },
                label = { Text("University Email") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                singleLine = true,
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { onSend(recoveryEmail) },
                enabled = recoveryEmail.contains("@"),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
            ) {
                Text("Send Recovery Link")
            }
        }
    }
}
