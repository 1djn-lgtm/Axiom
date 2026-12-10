package com.axiom.learn

import android.Manifest
import android.app.TimePickerDialog
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import android.view.HapticFeedbackConstants
import com.google.firebase.auth.FirebaseAuthException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first

private val Context.axiomStore by preferencesDataStore(name = "axiom_progress")
private val XP_KEY = intPreferencesKey("xp")
private val DONE_KEY = intPreferencesKey("lessons_done")
private val STREAK_KEY = intPreferencesKey("streak")
private val DAILY_DONE_KEY = intPreferencesKey("daily_done")
private val DAILY_DATE_KEY = stringPreferencesKey("daily_date")
private val LAST_STUDY_DAY_KEY = stringPreferencesKey("last_study_day")
private val LANG_KEY = stringPreferencesKey("language")
private val GUEST_ID_KEY = stringPreferencesKey("guest_id")
private val SKILL_STATE_KEY = stringPreferencesKey("skill_state_v1")
private val SOUND_KEY = booleanPreferencesKey("sound_enabled")
private val HAPTICS_KEY = booleanPreferencesKey("haptics_enabled")
private val ANIMATIONS_KEY = booleanPreferencesKey("animations_enabled")
private val DARK_THEME_KEY = booleanPreferencesKey("dark_theme")
private val DAILY_REMINDER_KEY = booleanPreferencesKey("daily_reminder")
private val REMINDER_HOUR_KEY = intPreferencesKey("reminder_hour")
private val REMINDER_MINUTE_KEY = intPreferencesKey("reminder_minute")
private val DAILY_GOAL_KEY = intPreferencesKey("daily_goal")
private val PROFILE_NAME_KEY = stringPreferencesKey("profile_name")
private val AVATAR_KEY = stringPreferencesKey("profile_avatar")
private val EDUCATION_COUNTRY_KEY = stringPreferencesKey("education_country")
private val INSTITUTION_TYPE_KEY = stringPreferencesKey("institution_type")
private val INSTITUTION_NAME_KEY = stringPreferencesKey("institution_name")
private val EDUCATION_LEVEL_KEY = intPreferencesKey("education_level")
private val STUDY_PROGRAM_KEY = stringPreferencesKey("study_program")
private val STUDY_LANGUAGE_KEY = stringPreferencesKey("study_language")
private val EXAM_GOAL_KEY = stringPreferencesKey("exam_goal")

private fun dayStamp(offset: Int = 0): String {
    val calendar = Calendar.getInstance()
    calendar.add(Calendar.DAY_OF_YEAR, offset)
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(calendar.time)
}

internal enum class Lang { RU, EN, ZH }
private enum class Tab { PATH, PRACTICE, AWARDS, PROFILE }
private enum class AccountMode { SIGN_IN, CREATE }
internal enum class Subject { MATH, PHYSICS }

internal data class AxiomPaletteColors(
    val green: Color,
    val greenDark: Color,
    val blue: Color,
    val navy: Color,
    val ink: Color,
    val muted: Color,
    val canvas: Color,
    val line: Color,
    val orange: Color,
    val surface: Color
)

internal object AxiomPaletteState {
    private val light = AxiomPaletteColors(
        green = Color(0xFF58CC02), greenDark = Color(0xFF3D9F00), blue = Color(0xFF28A9E8),
        navy = Color(0xFF172B4D), ink = Color(0xFF243247), muted = Color(0xFF77859A),
        canvas = Color(0xFFF4F7FB), line = Color(0xFFE6ECF3), orange = Color(0xFFFFA52E),
        surface = Color.White
    )
    private val dark = AxiomPaletteColors(
        green = Color(0xFFA875FF), greenDark = Color(0xFFC09BFF), blue = Color(0xFF6ACDF6),
        navy = Color(0xFF17102F), ink = Color(0xFFF3EDFF), muted = Color(0xFFB7A9CE),
        canvas = Color(0xFF0C0918), line = Color(0xFF382654), orange = Color(0xFFFFC56C),
        surface = Color(0xFF1A1230)
    )
    var current by androidx.compose.runtime.mutableStateOf(light)
        private set
    fun setDark(enabled: Boolean) { current = if (enabled) dark else light }
}

internal val currentPalette: AxiomPaletteColors get() = AxiomPaletteState.current
internal val AxiomGreen: Color get() = currentPalette.green
internal val AxiomGreenDark: Color get() = currentPalette.greenDark
internal val AxiomBlue: Color get() = currentPalette.blue
internal val AxiomNavy: Color get() = currentPalette.navy
internal val AxiomInk: Color get() = currentPalette.ink
internal val AxiomMuted: Color get() = currentPalette.muted
internal val AxiomCanvas: Color get() = currentPalette.canvas
internal val AxiomLine: Color get() = currentPalette.line
internal val AxiomOrange: Color get() = currentPalette.orange

internal fun tr(lang: Lang, ru: String, en: String, zh: String): String =
    when (lang) { Lang.RU -> ru; Lang.EN -> en; Lang.ZH -> zh }

internal data class Question(
    val prompt: String,
    val choices: List<String>,
    val correct: Int,
    val explanation: String,
    val grade: Int = 1,
    val topic: String = "foundations",
    val difficulty: Int = 1,
    val skill: String = "",
    val standard: String = "AXIOM-CORE",
    val examTracks: List<String> = emptyList(),
    val misconceptionTags: List<String> = emptyList(),
    val estimatedSeconds: Int = 30,
    val isReview: Boolean = false,
    val questionId: String = "",
    val curriculumCode: String = "RU",
    val curriculumGrade: Int = grade,
    val examGoal: String = "NONE",
    val institutionType: String = "SCHOOL"
)

private fun friendlyAuthMessage(error: Exception?, lang: Lang): String {
    val code = (error as? FirebaseAuthException)?.errorCode.orEmpty()
    return when (code) {
        "ERROR_EMAIL_ALREADY_IN_USE" -> tr(lang, "Этот адрес уже зарегистрирован. Попробуй войти.", "This email is already registered. Try signing in.", "此邮箱已注册，请尝试登录。")
        "ERROR_INVALID_EMAIL" -> tr(lang, "Проверь адрес электронной почты.", "Check the email address.", "请检查邮箱地址。")
        "ERROR_WEAK_PASSWORD" -> tr(lang, "Пароль слишком простой. Используй не менее 6 символов.", "Password is too weak. Use at least 6 characters.", "密码强度不足，请至少使用 6 个字符。")
        "ERROR_WRONG_PASSWORD", "ERROR_USER_NOT_FOUND", "ERROR_INVALID_LOGIN_CREDENTIALS" ->
            tr(lang, "Неверная почта или пароль.", "Incorrect email or password.", "邮箱或密码不正确。")
        "ERROR_TOO_MANY_REQUESTS" -> tr(lang, "Слишком много попыток. Попробуй позже.", "Too many attempts. Try again later.", "尝试次数过多，请稍后再试。")
        "ERROR_NETWORK_REQUEST_FAILED" -> tr(lang, "Нет соединения. Проверь интернет и повтори попытку.", "Network error. Check your connection and try again.", "网络连接失败，请检查网络后重试。")
        else -> error?.localizedMessage?.take(160)
            ?: tr(lang, "Не удалось выполнить действие. Попробуй ещё раз.", "Something went wrong. Please try again.", "操作失败，请重试。")
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val scope = rememberCoroutineScope()
            val firebaseAuth = remember { createAxiomFirebaseAuth(applicationContext) }
            var language by remember { mutableStateOf(Lang.RU) }
            var tab by remember { mutableStateOf(Tab.PATH) }
            var xp by remember { mutableIntStateOf(0) }
            var lessonsDone by remember { mutableIntStateOf(0) }
            var streak by remember { mutableIntStateOf(0) }
            var dailyDone by remember { mutableIntStateOf(0) }
            var guestId by remember { mutableStateOf("") }
            var profileName by remember { mutableStateOf("") }
            var avatarId by remember { mutableStateOf("alex") }
            var showAccountInfo by remember { mutableStateOf(false) }
            var showLessonComplete by remember { mutableStateOf(false) }
            var showSettings by remember { mutableStateOf(false) }
            var appSettings by remember { mutableStateOf(AxiomSettings()) }
            var accountEmail by remember { mutableStateOf("") }
            var accountPassword by remember { mutableStateOf("") }
            var accountDeletePassword by remember { mutableStateOf("") }
            var showDeleteAccountConfirm by remember { mutableStateOf(false) }
            var accountMessage by remember { mutableStateOf("") }
            var accountMode by remember { mutableStateOf(AccountMode.CREATE) }
            var accountLoading by remember { mutableStateOf(false) }
            var hearts by remember { mutableIntStateOf(5) }
            var selectedGrade by remember { mutableIntStateOf(1) }
            var educationProfile by remember { mutableStateOf(EducationProfile()) }
            var activeIsHomework by remember { mutableStateOf(false) }
            var lessonActive by remember { mutableStateOf(false) }
            var activeSubject by remember { mutableStateOf(Subject.MATH) }
            var activeGrade by remember { mutableIntStateOf(1) }
            var activeQuestions by remember { mutableStateOf<List<Question>>(emptyList()) }
            var questionIndex by remember { mutableIntStateOf(0) }
            var selectedAnswer by remember { mutableIntStateOf(-1) }
            var answerChecked by remember { mutableStateOf(false) }
            var engineState by remember { mutableStateOf<Map<String, SkillMemory>>(emptyMap()) }

            fun updateSettings(updated: AxiomSettings) {
                appSettings = updated
                AxiomPaletteState.setDark(updated.darkTheme)
                AxiomAnimationsEnabled = updated.animationsEnabled
                scope.launch {
                    applicationContext.axiomStore.edit { prefs ->
                        prefs[SOUND_KEY] = updated.soundEnabled
                        prefs[HAPTICS_KEY] = updated.hapticsEnabled
                        prefs[ANIMATIONS_KEY] = updated.animationsEnabled
                        prefs[DARK_THEME_KEY] = updated.darkTheme
                        prefs[DAILY_REMINDER_KEY] = updated.dailyReminderEnabled
                        prefs[REMINDER_HOUR_KEY] = updated.reminderHour
                        prefs[REMINDER_MINUTE_KEY] = updated.reminderMinute
                        prefs[DAILY_GOAL_KEY] = updated.dailyGoal
                    }
                }
                applicationContext.getSharedPreferences("axiom_reminder", Context.MODE_PRIVATE).edit()
                    .putBoolean("enabled", updated.dailyReminderEnabled)
                    .putInt("hour", updated.reminderHour)
                    .putInt("minute", updated.reminderMinute)
                    .putString("language", language.name)
                    .apply()
                if (updated.dailyReminderEnabled) {
                    AxiomReminderScheduler.schedule(
                        applicationContext, updated.reminderHour, updated.reminderMinute, language.name
                    )
                } else {
                    AxiomReminderScheduler.cancel(applicationContext)
                }
            }

            var profileNameSyncJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }

            fun updateProfileName(rawValue: String) {
                val safeName = rawValue.replace("\n", "").take(24)
                profileName = safeName
                scope.launch {
                    applicationContext.axiomStore.edit { prefs -> prefs[PROFILE_NAME_KEY] = safeName }
                }
                profileNameSyncJob?.cancel()
                profileNameSyncJob = scope.launch {
                    kotlinx.coroutines.delay(750)
                    val latest = applicationContext.axiomStore.data.first()
                    syncAxiomProfile(
                        firebaseAuth,
                        latest[XP_KEY] ?: 0,
                        latest[DONE_KEY] ?: 0,
                        latest[LANG_KEY] ?: language.name,
                        latest[STREAK_KEY] ?: streak,
                        latest[SKILL_STATE_KEY] ?: "",
                        safeName,
                        avatarId,
                        educationProfile.cloudFields()
                    )
                }
            }

            var educationSyncJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }

            fun updateEducationProfile(updated: EducationProfile) {
                val safe = updated.normalized()
                educationProfile = safe
                selectedGrade = safe.learningGrade
                scope.launch {
                    applicationContext.axiomStore.edit { prefs ->
                        prefs[EDUCATION_COUNTRY_KEY] = safe.countryCode
                        prefs[INSTITUTION_TYPE_KEY] = safe.institutionType
                        prefs[INSTITUTION_NAME_KEY] = safe.institutionName
                        prefs[EDUCATION_LEVEL_KEY] = safe.classLevel
                        prefs[STUDY_PROGRAM_KEY] = safe.studyProgram
                        prefs[STUDY_LANGUAGE_KEY] = safe.studyLanguage
                        prefs[EXAM_GOAL_KEY] = safe.examGoal
                    }
                }
                educationSyncJob?.cancel()
                educationSyncJob = scope.launch {
                    kotlinx.coroutines.delay(750)
                    val latest = applicationContext.axiomStore.data.first()
                    syncAxiomProfile(
                        firebaseAuth,
                        latest[XP_KEY] ?: 0,
                        latest[DONE_KEY] ?: 0,
                        latest[LANG_KEY] ?: language.name,
                        latest[STREAK_KEY] ?: 0,
                        latest[SKILL_STATE_KEY] ?: "",
                        latest[PROFILE_NAME_KEY] ?: profileName,
                        latest[AVATAR_KEY] ?: avatarId,
                        safe.cloudFields()
                    )
                }
            }

            fun updateAvatar(id: String) {
                val safeId = if (id in setOf("alex", "rina")) id else "alex"
                avatarId = safeId
                scope.launch {
                    applicationContext.axiomStore.edit { prefs -> prefs[AVATAR_KEY] = safeId }
                    val latest = applicationContext.axiomStore.data.first()
                    syncAxiomProfile(
                        firebaseAuth,
                        latest[XP_KEY] ?: 0,
                        latest[DONE_KEY] ?: 0,
                        latest[LANG_KEY] ?: language.name,
                        latest[STREAK_KEY] ?: 0,
                        latest[SKILL_STATE_KEY] ?: "",
                        latest[PROFILE_NAME_KEY] ?: profileName,
                        safeId,
                        educationProfile.cloudFields()
                    )
                }
            }

            val notificationPermissionLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { granted ->
                if (granted) {
                    updateSettings(appSettings.copy(dailyReminderEnabled = true))
                } else {
                    Toast.makeText(
                        this@MainActivity,
                        tr(language, "Разрешение на уведомления не выдано.", "Notification permission was not granted.", "未授予通知权限。"),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

            fun toggleDailyReminder(enabled: Boolean) {
                if (!enabled) {
                    updateSettings(appSettings.copy(dailyReminderEnabled = false))
                } else if (
                    Build.VERSION.SDK_INT >= 33 &&
                    checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                ) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    updateSettings(appSettings.copy(dailyReminderEnabled = true))
                }
            }

            fun chooseReminderTime() {
                TimePickerDialog(
                    this@MainActivity,
                    { _, hour, minute ->
                        updateSettings(appSettings.copy(reminderHour = hour, reminderMinute = minute))
                    },
                    appSettings.reminderHour,
                    appSettings.reminderMinute,
                    true
                ).show()
            }

            fun startLesson(
                subject: Subject,
                grade: Int,
                reviewOnly: Boolean = false,
                homework: Boolean = false
            ) {
                val questions = if (reviewOnly) {
                    LearningEngine.buildReviewSession(language, subject, engineState)
                } else {
                    LearningEngine.buildSession(
                        language,
                        subject,
                        grade,
                        engineState,
                        count = if (homework) 15 else 10,
                        curriculumCode = educationProfile.countryCode,
                        curriculumGrade = educationProfile.curriculumGrade,
                        examGoal = educationProfile.examGoal,
                        institutionType = educationProfile.institutionType
                    )
                }
                if (questions.isNotEmpty()) {
                    activeSubject = subject
                    activeGrade = grade
                    activeIsHomework = homework
                    activeQuestions = questions
                    questionIndex = 0
                    selectedAnswer = -1
                    answerChecked = false
                    hearts = 5
                    lessonActive = true
                } else {
                    val message = when {
                        reviewOnly -> tr(
                            language,
                            "Не удалось восстановить карточки ошибок. Пройди новый урок, чтобы создать задания для повторения.",
                            "No review cards could be restored. Complete a new lesson to create review tasks.",
                            "无法恢复错题卡。请先完成新课程以创建复习任务。"
                        )
                        homework -> tr(
                            language,
                            "Для этого профиля пока нет доступных заданий.",
                            "No assignments are available for this profile yet.",
                            "此学习档案暂时没有可用作业。"
                        )
                        else -> tr(
                            language,
                            "Не удалось подготовить урок. Попробуй ещё раз.",
                            "The lesson could not be prepared. Please try again.",
                            "无法准备课程，请重试。"
                        )
                    }
                    Toast.makeText(this@MainActivity, message, Toast.LENGTH_LONG).show()
                }
            }

            LaunchedEffect(firebaseAuth) {
                if (firebaseAuth != null && firebaseAuth.currentUser == null) {
                    firebaseAuth.signInAnonymously()
                }
            }

            LaunchedEffect(Unit) {
                applicationContext.axiomStore.data.collect { prefs ->
                    xp = prefs[XP_KEY] ?: 0
                    engineState = LearningEngine.deserialize(prefs[SKILL_STATE_KEY])
                    appSettings = AxiomSettings(
                        soundEnabled = prefs[SOUND_KEY] ?: true,
                        hapticsEnabled = prefs[HAPTICS_KEY] ?: true,
                        animationsEnabled = prefs[ANIMATIONS_KEY] ?: true,
                        darkTheme = prefs[DARK_THEME_KEY] ?: true,
                        dailyReminderEnabled = prefs[DAILY_REMINDER_KEY] ?: false,
                        reminderHour = prefs[REMINDER_HOUR_KEY] ?: 19,
                        reminderMinute = prefs[REMINDER_MINUTE_KEY] ?: 0,
                        dailyGoal = prefs[DAILY_GOAL_KEY] ?: 3
                    )
                    AxiomPaletteState.setDark(appSettings.darkTheme)
                    AxiomAnimationsEnabled = appSettings.animationsEnabled
                    guestId = prefs[GUEST_ID_KEY] ?: ""
                    profileName = prefs[PROFILE_NAME_KEY].orEmpty()
                    avatarId = prefs[AVATAR_KEY]?.takeIf { it in setOf("alex", "rina") } ?: "alex"
                    educationProfile = EducationProfile(
                        countryCode = prefs[EDUCATION_COUNTRY_KEY] ?: "RU",
                        institutionType = prefs[INSTITUTION_TYPE_KEY] ?: "SCHOOL",
                        institutionName = prefs[INSTITUTION_NAME_KEY].orEmpty(),
                        classLevel = prefs[EDUCATION_LEVEL_KEY] ?: 1,
                        studyProgram = prefs[STUDY_PROGRAM_KEY] ?: "GENERAL",
                        studyLanguage = prefs[STUDY_LANGUAGE_KEY] ?: "RU",
                        examGoal = prefs[EXAM_GOAL_KEY] ?: "NONE"
                    ).normalized()
                    selectedGrade = educationProfile.learningGrade
                    lessonsDone = prefs[DONE_KEY] ?: 0
                    language = when (prefs[LANG_KEY]) {
                        "EN" -> Lang.EN
                        "ZH" -> Lang.ZH
                        else -> Lang.RU
                    }
                    val notificationsAllowed = Build.VERSION.SDK_INT < 33 ||
                        checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                    if (appSettings.dailyReminderEnabled && notificationsAllowed) {
                        AxiomReminderScheduler.schedule(
                            applicationContext, appSettings.reminderHour, appSettings.reminderMinute, language.name
                        )
                    } else if (appSettings.dailyReminderEnabled) {
                        appSettings = appSettings.copy(dailyReminderEnabled = false)
                        applicationContext.getSharedPreferences("axiom_reminder", Context.MODE_PRIVATE).edit().putBoolean("enabled", false).apply()
                        scope.launch { applicationContext.axiomStore.edit { it[DAILY_REMINDER_KEY] = false } }
                    }
                    val today = dayStamp()
                    val lastDay = prefs[LAST_STUDY_DAY_KEY]
                    streak = if (lastDay == today || lastDay == dayStamp(-1)) prefs[STREAK_KEY] ?: 0 else 0
                    dailyDone = if (prefs[DAILY_DATE_KEY] == today) prefs[DAILY_DONE_KEY] ?: 0 else 0
                    if (prefs[GUEST_ID_KEY] == null) {
                        val newGuestId = UUID.randomUUID().toString()
                        applicationContext.axiomStore.edit { it[GUEST_ID_KEY] = newGuestId }
                        guestId = newGuestId
                    }
                }
            }

            val palette = if (appSettings.darkTheme) {
                darkColorScheme(
                    primary = AxiomGreen,
                    onPrimary = Color(0xFF14220E),
                    secondary = AxiomBlue,
                    background = AxiomCanvas,
                    surface = currentPalette.surface,
                    onSurface = AxiomInk
                )
            } else {
                lightColorScheme(
                    primary = AxiomGreen,
                    onPrimary = Color.White,
                    secondary = AxiomBlue,
                    background = AxiomCanvas,
                    surface = currentPalette.surface,
                    onSurface = AxiomInk
                )
            }

            MaterialTheme(colorScheme = palette) {
                SideEffect {
                    window.statusBarColor = AxiomCanvas.toArgb()
                    window.navigationBarColor = currentPalette.surface.toArgb()
                    WindowInsetsControllerCompat(window, window.decorView).apply {
                        isAppearanceLightStatusBars = !appSettings.darkTheme
                        isAppearanceLightNavigationBars = !appSettings.darkTheme
                    }
                }
                Surface(Modifier.fillMaxSize(), color = AxiomCanvas) {
                    if (lessonActive) {
                        val lessonQuestions = activeQuestions
                        val currentQuestion = lessonQuestions[questionIndex.coerceIn(0, lessonQuestions.lastIndex)]
                        LessonScreen(
                            lang = language,
                            subject = activeSubject,
                            question = currentQuestion,
                            index = questionIndex,
                            total = lessonQuestions.size,
                            selected = selectedAnswer,
                            checked = answerChecked,
                            hearts = hearts,
                            soundEnabled = appSettings.soundEnabled,
                            hapticsEnabled = appSettings.hapticsEnabled,
                            animationsEnabled = appSettings.animationsEnabled,
                            onClose = {
                                lessonActive = false
                                selectedAnswer = -1
                                answerChecked = false
                                questionIndex = 0
                            },
                            onSelect = { selectedAnswer = it },
                            onCheck = {
                                val wasCorrect = selectedAnswer == currentQuestion.correct
                                answerChecked = true
                                if (!wasCorrect) hearts = (hearts - 1).coerceAtLeast(0)
                                engineState = LearningEngine.recordAnswer(
                                    engineState, activeSubject, currentQuestion, wasCorrect, System.currentTimeMillis()
                                )
                                scope.launch {
                                    applicationContext.axiomStore.edit { prefs ->
                                        prefs[SKILL_STATE_KEY] = LearningEngine.serialize(engineState)
                                    }
                                }
                            },
                            onRetry = {
                                selectedAnswer = -1
                                answerChecked = false
                            },
                            onNext = {
                                scope.launch {
                                    applicationContext.axiomStore.edit { prefs ->
                                        prefs[XP_KEY] = (prefs[XP_KEY] ?: 0) + 10
                                        if (questionIndex == lessonQuestions.lastIndex) {
                                            prefs[DONE_KEY] = (prefs[DONE_KEY] ?: 0) + 1
                                            val today = dayStamp()
                                            if (prefs[DAILY_DATE_KEY] != today) {
                                                prefs[DAILY_DATE_KEY] = today
                                                prefs[DAILY_DONE_KEY] = 0
                                            }
                                            prefs[DAILY_DONE_KEY] = (prefs[DAILY_DONE_KEY] ?: 0) + 1
                                            if (prefs[LAST_STUDY_DAY_KEY] != today) {
                                                val nextStreak = if (prefs[LAST_STUDY_DAY_KEY] == dayStamp(-1)) {
                                                    (prefs[STREAK_KEY] ?: 0) + 1
                                                } else 1
                                                prefs[STREAK_KEY] = nextStreak
                                                prefs[LAST_STUDY_DAY_KEY] = today
                                            }
                                        }
                                    }
                                    val latestProgress = applicationContext.axiomStore.data.first()
                                    syncAxiomProfile(
                                        firebaseAuth,
                                        latestProgress[XP_KEY] ?: 0,
                                        latestProgress[DONE_KEY] ?: 0,
                                        latestProgress[LANG_KEY] ?: language.name,
                                        latestProgress[STREAK_KEY] ?: streak,
                                        latestProgress[SKILL_STATE_KEY] ?: LearningEngine.serialize(engineState),
                                        profileName,
                                        avatarId,
                                        educationProfile.cloudFields()
                                    )
                                }
                                if (questionIndex == lessonQuestions.lastIndex) {
                                    lessonActive = false
                                    tab = Tab.PATH
                                    questionIndex = 0
                                    showLessonComplete = true
                                } else {
                                    questionIndex += 1
                                }
                                selectedAnswer = -1
                                answerChecked = false
                            }
                        )
                    } else {
                        Scaffold(
                            containerColor = AxiomCanvas,
                            bottomBar = {
                                AxiomBottomBar(
                                    lang = language,
                                    selected = tab,
                                    onSelect = { tab = it }
                                )
                            }
                        ) { padding ->
                            Column(
                                Modifier.fillMaxSize().padding(padding)
                            ) {
                                AxiomTopBar(language = language, femaleAvatar = avatarId == "rina", onProfile = { tab = Tab.PROFILE }, onLanguage = { newLanguage ->
                                    language = newLanguage
                                    scope.launch {
                                        applicationContext.axiomStore.edit { prefs -> prefs[LANG_KEY] = newLanguage.name }
                                    }
                                    if (appSettings.dailyReminderEnabled) {
                                        applicationContext.getSharedPreferences("axiom_reminder", Context.MODE_PRIVATE)
                                            .edit().putString("language", newLanguage.name).apply()
                                        AxiomReminderScheduler.schedule(applicationContext, appSettings.reminderHour, appSettings.reminderMinute, newLanguage.name)
                                    }
                                })
                                Crossfade(
                    targetState = tab,
                    animationSpec = tween(if (appSettings.animationsEnabled) 240 else 0),
                    label = "axiom-tab-transition"
                ) { visibleTab ->
                when (visibleTab) {
                                    Tab.PATH -> PathScreen(
                                        lang = language,
                                        displayName = profileName,
                                        avatarId = avatarId,
                                        xp = xp,
                                        done = lessonsDone,
                                        streak = streak,
                                        dailyDone = dailyDone,
                                        dailyGoal = appSettings.dailyGoal,
                                        educationProfile = educationProfile,
                                        onEducationProfileChange = ::updateEducationProfile,
                                        onStart = { subject -> startLesson(subject, educationProfile.learningGrade) },
                                        onStartHomework = { subject -> startLesson(subject, educationProfile.learningGrade, homework = true) }
                                    )
                                    Tab.PRACTICE -> PracticeScreen(
                                        lang = language,
                                        grade = selectedGrade,
                                        mathMistakes = LearningEngine.pendingReviewCount(engineState, Subject.MATH),
                                        physicsMistakes = LearningEngine.pendingReviewCount(engineState, Subject.PHYSICS),
                                        onStart = { subject -> startLesson(subject, selectedGrade) },
                                        onStartReview = { subject -> startLesson(subject, selectedGrade, reviewOnly = true) }
                                    )
                                    Tab.AWARDS -> AwardsScreen(lang = language, xp = xp, done = lessonsDone)
                                    Tab.PROFILE -> if (showSettings) {
                                        SettingsScreen(
                                            lang = language,
                                            settings = appSettings,
                                            displayName = profileName,
                                            avatarId = avatarId,
                                            educationProfile = educationProfile,
                                            onDisplayNameChange = ::updateProfileName,
                                            onAvatarChange = ::updateAvatar,
                                            onEducationProfileChange = ::updateEducationProfile,
                                            accountLabel = firebaseAuth?.currentUser?.email
                                                ?: tr(language, "Гостевой профиль", "Guest profile", "访客档案"),
                                            onBack = { showSettings = false },
                                            onSettingsChange = { updated ->
                                                if (updated.dailyReminderEnabled != appSettings.dailyReminderEnabled) {
                                                    toggleDailyReminder(updated.dailyReminderEnabled)
                                                } else {
                                                    updateSettings(updated)
                                                }
                                            },
                                            onReminderTime = ::chooseReminderTime,
                                            onOpenAccount = { showAccountInfo = true },
                                            onResetData = {
                                                scope.launch {
                                                    applicationContext.axiomStore.edit { prefs ->
                                                        prefs.remove(XP_KEY)
                                                        prefs.remove(DONE_KEY)
                                                        prefs.remove(STREAK_KEY)
                                                        prefs.remove(DAILY_DONE_KEY)
                                                        prefs.remove(DAILY_DATE_KEY)
                                                        prefs.remove(LAST_STUDY_DAY_KEY)
                                                        prefs.remove(SKILL_STATE_KEY)
                                                    }
                                                    val latest = applicationContext.axiomStore.data.first()
                                                    syncAxiomProfile(
                                                        firebaseAuth,
                                                        latest[XP_KEY] ?: 0,
                                                        latest[DONE_KEY] ?: 0,
                                                        latest[LANG_KEY] ?: language.name,
                                                        latest[STREAK_KEY] ?: 0,
                                                        latest[SKILL_STATE_KEY] ?: "",
                                                        latest[PROFILE_NAME_KEY] ?: profileName,
                                                        latest[AVATAR_KEY] ?: avatarId,
                                                        educationProfile.cloudFields()
                                                    )
                                                    engineState = emptyMap()
                                                    xp = 0
                                                    lessonsDone = 0
                                                    streak = 0
                                                    dailyDone = 0
                                                }
                                            }
                                        )
                                    } else {
                                        ProfileScreen(
                                            lang = language,
                                            guestId = guestId,
                                            displayName = profileName,
                                            avatarId = avatarId,
                                            accountLabel = firebaseAuth?.currentUser?.email
                                                ?: tr(language, "Гостевой профиль", "Guest profile", "访客档案"),
                                            onAccountInfo = { showAccountInfo = true },
                                            onOpenSettings = { showSettings = true },
                                            xp = xp,
                                            done = lessonsDone,
                                            onLanguage = { newLanguage ->
                                                language = newLanguage
                                                scope.launch {
                                                    applicationContext.axiomStore.edit { prefs -> prefs[LANG_KEY] = newLanguage.name }
                                                }
                                            }
                                        )
                                    }
                }
                }
                            }
                        }
                    }
                }
                if (showDeleteAccountConfirm) {
                    AlertDialog(
                        onDismissRequest = {
                            if (!accountLoading) {
                                showDeleteAccountConfirm = false
                                accountDeletePassword = ""
                            }
                        },
                        title = {
                            Text(tr(language, "Удалить аккаунт?", "Delete account?", "删除账户？"))
                        },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                                Text(
                                    tr(
                                        language,
                                        "Облачный профиль и учётная запись Firebase будут удалены. Для подтверждения введи текущий пароль. Локальные данные этого аккаунта также будут очищены.",
                                        "Your Firebase account and cloud profile will be deleted. Enter your current password to confirm. Local data for this account will also be cleared.",
                                        "Firebase 账户和云端档案将被删除。请输入当前密码确认。本设备上此账户的数据也将被清除。"
                                    ),
                                    color = AxiomMuted,
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp
                                )
                                OutlinedTextField(
                                    value = accountDeletePassword,
                                    onValueChange = { accountDeletePassword = it },
                                    label = { Text(tr(language, "Текущий пароль", "Current password", "当前密码")) },
                                    visualTransformation = PasswordVisualTransformation(),
                                    singleLine = true,
                                    enabled = !accountLoading,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        },
                        confirmButton = {
                            Button(
                                enabled = !accountLoading && accountDeletePassword.length >= 6,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                onClick = {
                                    val auth = firebaseAuth
                                    val user = auth?.currentUser
                                    val email = user?.email
                                    if (auth == null || user == null || email.isNullOrBlank()) {
                                        accountMessage = tr(language, "Не удалось определить аккаунт. Войди снова.", "Could not identify the account. Sign in again.", "无法识别账户，请重新登录。")
                                        showDeleteAccountConfirm = false
                                        return@Button
                                    }
                                    accountLoading = true
                                    val credential = com.google.firebase.auth.EmailAuthProvider.getCredential(email, accountDeletePassword)
                                    user.reauthenticate(credential).addOnCompleteListener { reauth ->
                                        if (!reauth.isSuccessful) {
                                            accountLoading = false
                                            accountDeletePassword = ""
                                            accountMessage = friendlyAuthMessage(reauth.exception, language)
                                        } else {
                                            com.google.firebase.firestore.FirebaseFirestore.getInstance(auth.app)
                                                .collection("users")
                                                .document(user.uid)
                                                .delete()
                                                .addOnCompleteListener { profileDelete ->
                                                    if (!profileDelete.isSuccessful) {
                                                        accountLoading = false
                                                        accountMessage = friendlyAuthMessage(profileDelete.exception, language)
                                                    } else {
                                                        user.delete().addOnCompleteListener { accountDelete ->
                                                            if (!accountDelete.isSuccessful) {
                                                                accountLoading = false
                                                                accountMessage = friendlyAuthMessage(accountDelete.exception, language)
                                                            } else {
                                                                auth.signOut()
                                                                scope.launch {
                                                                    applicationContext.axiomStore.edit { prefs ->
                                                                        prefs[XP_KEY] = 0
                                                                        prefs[DONE_KEY] = 0
                                                                        prefs[STREAK_KEY] = 0
                                                                        prefs[DAILY_DONE_KEY] = 0
                                                                        prefs.remove(DAILY_DATE_KEY)
                                                                        prefs.remove(LAST_STUDY_DAY_KEY)
                                                                        prefs[SKILL_STATE_KEY] = ""
                                                                        prefs[PROFILE_NAME_KEY] = ""
                                                                        prefs[AVATAR_KEY] = "alex"
                                                                        prefs[EDUCATION_COUNTRY_KEY] = "RU"
                                                                        prefs[INSTITUTION_TYPE_KEY] = "SCHOOL"
                                                                        prefs[INSTITUTION_NAME_KEY] = ""
                                                                        prefs[EDUCATION_LEVEL_KEY] = 1
                                                                        prefs[STUDY_PROGRAM_KEY] = "GENERAL"
                                                                        prefs[STUDY_LANGUAGE_KEY] = "RU"
                                                                        prefs[EXAM_GOAL_KEY] = "NONE"
                                                                    }
                                                                    xp = 0
                                                                    lessonsDone = 0
                                                                    streak = 0
                                                                    dailyDone = 0
                                                                    engineState = emptyMap()
                                                                    profileName = ""
                                                                    avatarId = "alex"
                                                                    auth.signInAnonymously().addOnCompleteListener { guest ->
                                                                        accountLoading = false
                                                                        accountDeletePassword = ""
                                                                        showDeleteAccountConfirm = false
                                                                        showAccountInfo = false
                                                                        accountMessage = if (guest.isSuccessful)
                                                                            tr(language, "Аккаунт удалён. Гостевой режим снова активен.", "Account deleted. Guest mode is active again.", "账户已删除，访客模式已重新启用。")
                                                                        else friendlyAuthMessage(guest.exception, language)
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                        }
                                    }
                                }
                            ) {
                                Text(
                                    if (accountLoading) tr(language, "Удаляем…", "Deleting…", "正在删除…")
                                    else tr(language, "Удалить навсегда", "Delete permanently", "永久删除")
                                )
                            }
                        },
                        dismissButton = {
                            TextButton(
                                enabled = !accountLoading,
                                onClick = {
                                    showDeleteAccountConfirm = false
                                    accountDeletePassword = ""
                                }
                            ) { Text(tr(language, "Отмена", "Cancel", "取消")) }
                        }
                    )
                }
                if (showLessonComplete) {
                    AlertDialog(
                        onDismissRequest = { showLessonComplete = false },
                        icon = {
                            Box(Modifier.size(136.dp), contentAlignment = Alignment.Center) {
                                AxiomConfetti(Modifier.fillMaxSize(), animationsEnabled = appSettings.animationsEnabled)
                                AxiomHero(
                                    Modifier.size(112.dp),
                                    female = avatarId == "rina",
                                    mood = AxiomHeroMood.CELEBRATE,
                                    animationsEnabled = appSettings.animationsEnabled
                                )
                            }
                        },
                        title = { Text(
                            if (activeIsHomework) tr(language, "Домашнее задание выполнено!", "Homework completed!", "作业完成！")
                            else tr(language, "Урок пройден!", "Lesson complete!", "课程完成！")
                        ) },
                        text = {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("+${activeQuestions.size * 10} XP", color = AxiomGreenDark, fontSize = 25.sp, fontWeight = FontWeight.Black)
                                Text(
                                    if (activeIsHomework) tr(language, "Ты выполнил расширенный набор из 15 заданий по своей учебной программе.", "You completed an extended 15-task set tailored to your study profile.", "你已完成根据学习档案生成的 15 道扩展练习。")
                                    else tr(language, "Алекс и Рина гордятся тобой. Ещё один шаг к большой цели!", "Alex and Rina are proud of you. One more step toward your goal!", "Alex 和 Rina 为你感到骄傲！你又向目标迈进了一步！"),
                                    color = AxiomMuted, textAlign = TextAlign.Center
                                )
                            }
                        },
                        confirmButton = {
                            Button(onClick = { showLessonComplete = false }) {
                                Text(tr(language, "Продолжить", "Continue", "继续"))
                            }
                        }
                    )
                }
                if (showAccountInfo) {
                    val currentUser = firebaseAuth?.currentUser
                    val isSignedIn = currentUser != null && !currentUser.isAnonymous
                    AlertDialog(
                        onDismissRequest = { if (!accountLoading) showAccountInfo = false },
                        title = {
                            Text(
                                if (isSignedIn) tr(language, "Твой аккаунт", "Your account", "你的账户")
                                else tr(language, "Аккаунт Axiom", "Axiom account", "Axiom 账户")
                            )
                        },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    AxiomHero(
                                        Modifier.size(72.dp),
                                        female = avatarId == "rina",
                                        mood = if (isSignedIn) AxiomHeroMood.CELEBRATE else AxiomHeroMood.THINKING
                                    )
                                    Column(Modifier.weight(1f).padding(start = 8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(
                                            if (isSignedIn) currentUser?.email.orEmpty()
                                            else tr(language, "Гостевой профиль", "Guest profile", "访客档案"),
                                            color = AxiomInk, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp
                                        )
                                        Text(
                                            if (isSignedIn) {
                                                if (currentUser?.isEmailVerified == true)
                                                    tr(language, "Почта подтверждена", "Email verified", "邮箱已验证")
                                                else tr(language, "Почта ещё не подтверждена", "Email not verified yet", "邮箱尚未验证")
                                            } else tr(language, "Прогресс пока хранится на устройстве", "Your progress is saved on this device", "进度暂时保存在本设备"),
                                            color = AxiomMuted, fontSize = 10.sp
                                        )
                                    }
                                }
                                if (firebaseAuth == null) {
                                    Text(
                                        tr(
                                            language,
                                            "Гостевой режим работает без регистрации. Для аккаунтов и синхронизации нужно добавить настройки Firebase в секреты сборки по docs/FIREBASE_SETUP.md.",
                                            "Guest mode works without registration. To enable accounts and sync, add the Firebase build secrets described in docs/FIREBASE_SETUP.md.",
                                            "访客模式无需注册即可使用。要启用账户和同步，请按照 docs/FIREBASE_SETUP.md 配置 Firebase 构建密钥。"
                                        ),
                                        color = AxiomMuted, fontSize = 11.sp, lineHeight = 16.sp
                                    )
                                } else if (isSignedIn) {
                                    Text(
                                        tr(language, "Прогресс привязан к этому аккаунту. На другом устройстве войди с тем же адресом почты.", "Your progress is linked to this account. Sign in with the same email on another device.", "进度已关联到此账户。换设备时使用相同邮箱登录即可。"),
                                        color = AxiomMuted, fontSize = 11.sp, lineHeight = 16.sp
                                    )
                                    if (currentUser?.isEmailVerified == false) {
                                        OutlinedButton(
                                            enabled = !accountLoading,
                                            modifier = Modifier.fillMaxWidth(),
                                            onClick = {
                                                accountLoading = true
                                                currentUser.sendEmailVerification().addOnCompleteListener { result ->
                                                    accountLoading = false
                                                    accountMessage = if (result.isSuccessful)
                                                        tr(language, "Письмо отправлено. Проверь почту.", "Verification email sent. Check your inbox.", "验证邮件已发送，请检查邮箱。")
                                                    else friendlyAuthMessage(result.exception, language)
                                                }
                                            }
                                        ) {
                                            Text(tr(language, "Отправить письмо подтверждения", "Resend verification email", "重新发送验证邮件"))
                                        }
                                    }
                                    OutlinedButton(
                                        enabled = !accountLoading,
                                        modifier = Modifier.fillMaxWidth(),
                                        onClick = {
                                            val email = currentUser?.email
                                            if (email.isNullOrBlank()) return@OutlinedButton
                                            accountLoading = true
                                            firebaseAuth.sendPasswordResetEmail(email).addOnCompleteListener { result ->
                                                accountLoading = false
                                                accountMessage = if (result.isSuccessful)
                                                    tr(language, "Ссылка для смены пароля отправлена на почту.", "Password reset link sent to your email.", "密码重置链接已发送到邮箱。")
                                                else friendlyAuthMessage(result.exception, language)
                                            }
                                        }
                                    ) { Text(tr(language, "Сбросить пароль", "Reset password", "重置密码")) }
                                    OutlinedButton(
                                        enabled = !accountLoading,
                                        modifier = Modifier.fillMaxWidth(),
                                        onClick = {
                                            accountLoading = true
                                            scope.launch {
                                                val latest = applicationContext.axiomStore.data.first()
                                                val saveTask = syncAxiomProfile(
                                                    firebaseAuth,
                                                    latest[XP_KEY] ?: 0,
                                                    latest[DONE_KEY] ?: 0,
                                                    latest[LANG_KEY] ?: language.name,
                                                    latest[STREAK_KEY] ?: 0,
                                                    latest[SKILL_STATE_KEY] ?: "",
                                                    latest[PROFILE_NAME_KEY] ?: profileName,
                                                    latest[AVATAR_KEY] ?: avatarId,
                                                    educationProfile.cloudFields()
                                                )
                                                if (saveTask == null) {
                                                    accountLoading = false
                                                    accountMessage = tr(language, "Не удалось сохранить прогресс перед выходом.", "Could not save progress before signing out.", "退出前无法保存学习进度。")
                                                } else {
                                                    saveTask.addOnCompleteListener { saved ->
                                                        if (!saved.isSuccessful) {
                                                            accountLoading = false
                                                            accountMessage = friendlyAuthMessage(saved.exception, language)
                                                        } else {
                                                            firebaseAuth.signOut()
                                                            scope.launch {
                                                                applicationContext.axiomStore.edit { prefs ->
                                                                    prefs[XP_KEY] = 0
                                                                    prefs[DONE_KEY] = 0
                                                                    prefs[STREAK_KEY] = 0
                                                                    prefs[DAILY_DONE_KEY] = 0
                                                                    prefs.remove(DAILY_DATE_KEY)
                                                                    prefs.remove(LAST_STUDY_DAY_KEY)
                                                                    prefs[SKILL_STATE_KEY] = ""
                                                                    prefs[PROFILE_NAME_KEY] = ""
                                                                    prefs[AVATAR_KEY] = "alex"
                                                                    prefs[EDUCATION_COUNTRY_KEY] = "RU"
                                                                    prefs[INSTITUTION_TYPE_KEY] = "SCHOOL"
                                                                    prefs[INSTITUTION_NAME_KEY] = ""
                                                                    prefs[EDUCATION_LEVEL_KEY] = 1
                                                                    prefs[STUDY_PROGRAM_KEY] = "GENERAL"
                                                                    prefs[STUDY_LANGUAGE_KEY] = "RU"
                                                                    prefs[EXAM_GOAL_KEY] = "NONE"
                                                                }
                                                                engineState = emptyMap()
                                                                xp = 0
                                                                lessonsDone = 0
                                                                streak = 0
                                                                dailyDone = 0
                                                                profileName = ""
                                                                avatarId = "alex"
                                                                firebaseAuth.signInAnonymously().addOnCompleteListener { result ->
                                                                    accountLoading = false
                                                                    showAccountInfo = false
                                                                    accountPassword = ""
                                                                    accountMessage = if (result.isSuccessful)
                                                                        tr(language, "Ты вышел из аккаунта. Новый гостевой профиль готов.", "You signed out. A fresh guest profile is ready.", "你已退出账户，新的访客档案已准备就绪。")
                                                                    else friendlyAuthMessage(result.exception, language)
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    ) { Text(tr(language, "Выйти из аккаунта", "Sign out", "退出账户")) }
                                    OutlinedButton(
                                        enabled = !accountLoading,
                                        modifier = Modifier.fillMaxWidth(),
                                        onClick = {
                                            accountDeletePassword = ""
                                            showDeleteAccountConfirm = true
                                        }
                                    ) {
                                        Text(
                                            tr(language, "Удалить аккаунт и облачные данные", "Delete account and cloud data", "删除账户和云端数据"),
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                } else {
                                    Text(
                                        if (accountMode == AccountMode.CREATE)
                                            tr(language, "Создай аккаунт или привяжи почту к гостевому профилю — так проще восстановить прогресс.", "Create an account or link an email to your guest profile to restore progress later.", "创建账户或将邮箱关联到访客档案，以便以后恢复进度。")
                                        else tr(language, "Войди, чтобы восстановить облачный прогресс. Локальный прогресс объединится с сохранённым.", "Sign in to restore cloud progress. Local progress will be merged with the saved profile.", "登录以恢复云端进度。本地进度会与已保存的档案合并。"),
                                        color = AxiomMuted, fontSize = 11.sp, lineHeight = 16.sp
                                    )
                                    OutlinedTextField(
                                        value = accountEmail,
                                        onValueChange = { accountEmail = it.trimStart() },
                                        label = { Text("Email") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = accountPassword,
                                        onValueChange = { accountPassword = it },
                                        label = { Text(tr(language, "Пароль (минимум 6 символов)", "Password (at least 6 characters)", "密码（至少 6 位）")) },
                                        visualTransformation = PasswordVisualTransformation(),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        TextButton(
                                            enabled = !accountLoading,
                                            onClick = {
                                                accountMode = if (accountMode == AccountMode.CREATE) AccountMode.SIGN_IN else AccountMode.CREATE
                                                accountMessage = ""
                                            }
                                        ) {
                                            Text(
                                                if (accountMode == AccountMode.CREATE)
                                                    tr(language, "Уже есть аккаунт? Войти", "Already have an account? Sign in", "已有账户？登录")
                                                else tr(language, "Нет аккаунта? Создать", "New here? Create account", "没有账户？创建账户"),
                                                fontSize = 10.sp
                                            )
                                        }
                                        Spacer(Modifier.weight(1f))
                                        if (accountMode == AccountMode.SIGN_IN) {
                                            TextButton(
                                                enabled = !accountLoading && accountEmail.contains("@"),
                                                onClick = {
                                                    accountLoading = true
                                                    firebaseAuth.sendPasswordResetEmail(accountEmail.trim()).addOnCompleteListener { result ->
                                                        accountLoading = false
                                                        accountMessage = if (result.isSuccessful)
                                                            tr(language, "Ссылка отправлена на почту.", "Reset link sent to your email.", "重置链接已发送到邮箱。")
                                                        else friendlyAuthMessage(result.exception, language)
                                                    }
                                                }
                                            ) { Text(tr(language, "Забыли пароль?", "Forgot password?", "忘记密码？"), fontSize = 10.sp) }
                                        }
                                    }
                                }
                                if (accountMessage.isNotBlank()) {
                                    Surface(
                                        color = AxiomBlue.copy(alpha = .10f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(accountMessage, Modifier.fillMaxWidth().padding(10.dp), color = AxiomInk, fontSize = 10.sp, lineHeight = 15.sp)
                                    }
                                }
                            }
                        },
                        confirmButton = {
                            if (firebaseAuth != null && !isSignedIn) {
                                Button(
                                    enabled = !accountLoading && accountEmail.contains("@") && accountPassword.length >= 6,
                                    onClick = {
                                        accountLoading = true
                                        val task = if (accountMode == AccountMode.CREATE) {
                                            linkAxiomGuestToEmail(firebaseAuth, accountEmail.trim(), accountPassword)
                                        } else {
                                            firebaseAuth.signInWithEmailAndPassword(accountEmail.trim(), accountPassword)
                                        }
                                        task.addOnCompleteListener { result ->
                                            accountLoading = false
                                            if (result.isSuccessful) {
                                                val user = firebaseAuth.currentUser
                                                if (accountMode == AccountMode.CREATE) {
                                                    user?.sendEmailVerification()
                                                    scope.launch {
                                                        syncAxiomProfile(
                                                            firebaseAuth, xp, lessonsDone, language.name, streak,
                                                            LearningEngine.serialize(engineState), profileName, avatarId,
                                                            educationProfile.cloudFields()
                                                        )
                                                    }
                                                    accountMessage = tr(language, "Аккаунт создан и привязан. Мы отправили письмо для подтверждения почты.", "Account created and linked. A verification email has been sent.", "账户已创建并关联。验证邮件已发送。")
                                                    accountPassword = ""
                                                } else if (user != null) {
                                                    com.google.firebase.firestore.FirebaseFirestore.getInstance(firebaseAuth.app)
                                                        .collection("users").document(user.uid).get()
                                                        .addOnSuccessListener { document ->
                                                            scope.launch {
                                                                applicationContext.axiomStore.edit { prefs ->
                                                                    prefs[XP_KEY] = maxOf(prefs[XP_KEY] ?: 0, document.getLong("xp")?.toInt() ?: 0)
                                                                    prefs[DONE_KEY] = maxOf(prefs[DONE_KEY] ?: 0, document.getLong("lessonsDone")?.toInt() ?: 0)
                                                                    prefs[STREAK_KEY] = maxOf(prefs[STREAK_KEY] ?: 0, document.getLong("streak")?.toInt() ?: 0)
                                                                    document.getString("language")?.let { prefs[LANG_KEY] = it }
                                                                    document.getString("displayName")?.takeIf { it.isNotBlank() }?.let { cloudName ->
                                                                        if (prefs[PROFILE_NAME_KEY].isNullOrBlank()) prefs[PROFILE_NAME_KEY] = cloudName.take(24)
                                                                    }
                                                                    document.getString("avatarId")?.takeIf { it in setOf("alex", "rina") }?.let { cloudAvatar ->
                                                                        if (prefs[AVATAR_KEY].isNullOrBlank()) prefs[AVATAR_KEY] = cloudAvatar
                                                                    }
                                                                    document.getString("educationCountry")?.let { prefs[EDUCATION_COUNTRY_KEY] = it }
                                                                    document.getString("institutionType")?.let { prefs[INSTITUTION_TYPE_KEY] = it }
                                                                    document.getString("institutionName")?.let { prefs[INSTITUTION_NAME_KEY] = it }
                                                                    document.getLong("classLevel")?.toInt()?.let { prefs[EDUCATION_LEVEL_KEY] = it }
                                                                    document.getString("studyProgram")?.let { prefs[STUDY_PROGRAM_KEY] = it }
                                                                    document.getString("studyLanguage")?.let { prefs[STUDY_LANGUAGE_KEY] = it }
                                                                    document.getString("examGoal")?.let { prefs[EXAM_GOAL_KEY] = it }
                                                                    val cloudSkills = document.getString("skillState")
                                                                    if (prefs[SKILL_STATE_KEY].isNullOrBlank() && !cloudSkills.isNullOrBlank()) {
                                                                        prefs[SKILL_STATE_KEY] = cloudSkills
                                                                    }
                                                                }
                                                                val restored = applicationContext.axiomStore.data.first()
                                                                xp = restored[XP_KEY] ?: 0
                                                                lessonsDone = restored[DONE_KEY] ?: 0
                                                                streak = restored[STREAK_KEY] ?: 0
                                                                engineState = LearningEngine.deserialize(restored[SKILL_STATE_KEY])
                                                                profileName = restored[PROFILE_NAME_KEY].orEmpty()
                                                                educationProfile = EducationProfile(
                                                                    countryCode = restored[EDUCATION_COUNTRY_KEY] ?: "RU",
                                                                    institutionType = restored[INSTITUTION_TYPE_KEY] ?: "SCHOOL",
                                                                    institutionName = restored[INSTITUTION_NAME_KEY].orEmpty(),
                                                                    classLevel = restored[EDUCATION_LEVEL_KEY] ?: 1,
                                                                    studyProgram = restored[STUDY_PROGRAM_KEY] ?: "GENERAL",
                                                                    studyLanguage = restored[STUDY_LANGUAGE_KEY] ?: "RU",
                                                                    examGoal = restored[EXAM_GOAL_KEY] ?: "NONE"
                                                                ).normalized()
                                                                selectedGrade = educationProfile.learningGrade
                                                                syncAxiomProfile(
                                                                    firebaseAuth, xp, lessonsDone,
                                                                    restored[LANG_KEY] ?: language.name, streak,
                                                                    LearningEngine.serialize(engineState), profileName, avatarId,
                                                                    educationProfile.cloudFields()
                                                                )
                                                                showAccountInfo = false
                                                                accountPassword = ""
                                                            }
                                                        }
                                                        .addOnFailureListener { error ->
                                                            accountMessage = friendlyAuthMessage(error, language)
                                                        }
                                                }
                                            } else {
                                                accountMessage = friendlyAuthMessage(result.exception, language)
                                            }
                                        }
                                    }
                                ) {
                                    Text(
                                        when {
                                            accountLoading -> tr(language, "Подключаем…", "Connecting…", "连接中…")
                                            accountMode == AccountMode.CREATE -> tr(language, "Создать аккаунт", "Create account", "创建账户")
                                            else -> tr(language, "Войти", "Sign in", "登录")
                                        }
                                    )
                                }
                            } else {
                                TextButton(onClick = { showAccountInfo = false }) { Text(tr(language, "Готово", "Done", "完成")) }
                            }
                        },
                        dismissButton = {
                            TextButton(enabled = !accountLoading, onClick = { showAccountInfo = false }) {
                                Text(tr(language, "Закрыть", "Close", "关闭"))
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AxiomTopBar(language: Lang, femaleAvatar: Boolean, onProfile: () -> Unit, onLanguage: (Lang) -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(currentPalette.surface).padding(horizontal = 20.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AxiomLogo(42)
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text("AXIOM", color = AxiomInk, fontSize = 19.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
            Text("MATH  •  PHYSICS", color = AxiomMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
        }
        Row(
            Modifier.clip(CircleShape).background(AxiomCanvas).padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            listOf(Lang.RU to "RU", Lang.EN to "EN", Lang.ZH to "中").forEach { (item, label) ->
                Surface(
                    shape = CircleShape,
                    color = if (language == item) AxiomNavy else Color.Transparent,
                    modifier = Modifier.clickable { onLanguage(item) }
                ) {
                    Text(
                        label,
                        Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                        color = if (language == item) Color.White else AxiomMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Spacer(Modifier.width(8.dp))
        Surface(
            modifier = Modifier.size(36.dp).clickable(onClick = onProfile),
            shape = CircleShape,
            color = AxiomBlue.copy(alpha = 0.12f),
            border = BorderStroke(1.dp, AxiomBlue.copy(alpha = 0.35f))
        ) {
            AxiomHeroAvatar(Modifier.fillMaxSize(), female = femaleAvatar)
        }
    }
}

@Composable
private fun AxiomLogo(size: Int) {
    Box(
        Modifier.size(size.dp).background(
            Brush.linearGradient(listOf(AxiomNavy, Color(0xFF315D85), Color(0xFF18BFA2))),
            RoundedCornerShape((size * 0.28f).dp)
        ),
        contentAlignment = Alignment.Center
    ) {
        Text("∑", color = Color.White, fontSize = (size * 0.58f).sp, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun AxiomBottomBar(lang: Lang, selected: Tab, onSelect: (Tab) -> Unit) {
    NavigationBar(containerColor = currentPalette.surface, tonalElevation = 8.dp) {
        NavigationBarItem(
            selected = selected == Tab.PATH,
            onClick = { onSelect(Tab.PATH) },
            icon = { Icon(Icons.Filled.Route, null) },
            label = { Text(tr(lang, "Путь", "Path", "学习路径")) }
        )
        NavigationBarItem(
            selected = selected == Tab.PRACTICE,
            onClick = { onSelect(Tab.PRACTICE) },
            icon = { Icon(Icons.Filled.Bolt, null) },
            label = { Text(tr(lang, "Практика", "Practice", "练习")) }
        )
        NavigationBarItem(
            selected = selected == Tab.AWARDS,
            onClick = { onSelect(Tab.AWARDS) },
            icon = { Icon(Icons.Filled.EmojiEvents, null) },
            label = { Text(tr(lang, "Награды", "Awards", "成就")) }
        )
        NavigationBarItem(
            selected = selected == Tab.PROFILE,
            onClick = { onSelect(Tab.PROFILE) },
            icon = { Icon(Icons.Filled.Person, null) },
            label = { Text(tr(lang, "Профиль", "Profile", "我的")) }
        )
    }
}

private fun gradeOverview(lang: Lang, grade: Int): String = when (grade) {
    1 -> tr(lang, "Счёт, сложение, вычитание, формы и измерения.", "Counting, addition, subtraction, shapes and measurement.", "数数、加法、减法、图形与测量。")
    2 -> tr(lang, "Таблица умножения, деление, длина, масса и время.", "Multiplication, division, length, mass and time.", "乘法、除法、长度、质量与时间。")
    3 -> tr(lang, "Дроби, периметр, площадь, задачи в несколько действий.", "Fractions, perimeter, area and multi-step problems.", "分数、周长、面积与多步骤应用题。")
    4 -> tr(lang, "Десятичные числа, углы, координаты и основы данных.", "Decimals, angles, coordinates and data basics.", "小数、角度、坐标与数据基础。")
    5 -> tr(lang, "Обыкновенные дроби, проценты, геометрия и измерения.", "Fractions, percentages, geometry and measurement.", "分数、百分数、几何与测量。")
    6 -> tr(lang, "Отрицательные числа, отношения, пропорции и площадь.", "Negative numbers, ratios, proportions and area.", "负数、比与比例、面积。")
    7 -> tr(lang, "Алгебра, линейные уравнения, сила, движение и давление.", "Algebra, linear equations, forces, motion and pressure.", "代数、一次方程、力、运动与压强。")
    8 -> tr(lang, "Функции, системы уравнений, энергия, тепло и электричество.", "Functions, systems, energy, heat and electricity.", "函数、方程组、能量、热与电学。")
    9 -> tr(lang, "Квадратные уравнения, вероятность, волны и оптика.", "Quadratics, probability, waves and optics.", "二次方程、概率、波与光学。")
    10 -> tr(lang, "Тригонометрия, производная, механика и термодинамика.", "Trigonometry, derivatives, mechanics and thermodynamics.", "三角函数、导数、力学与热力学。")
    11 -> tr(lang, "Интегралы, вероятности, электродинамика и магнитное поле.", "Integrals, probability, electrodynamics and magnetic fields.", "积分、概率、电动力学与磁场。")
    12 -> tr(lang, "Углублённая математика, лабораторная физика и подготовка к вузу.", "Advanced mathematics, physics labs and university preparation.", "高等数学、物理实验与大学预备。")
    13 -> tr(lang, "Линейная алгебра, анализ, дифференциальные уравнения и современная физика.", "Linear algebra, analysis, differential equations and modern physics.", "线性代数、数学分析、微分方程与现代物理。")
    else -> tr(lang, "Нестандартные задачи, доказательства, моделирование и олимпиадные методы.", "Non-routine problems, proofs, modelling and olympiad methods.", "非常规问题、证明、建模与竞赛方法。")
}

@Composable
private fun DailyGoalCard(lang: Lang, completed: Int, target: Int) {
    Card(
        colors = CardDefaults.cardColors(containerColor = currentPalette.surface),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Bolt, null, tint = AxiomBlue)
                Spacer(Modifier.width(8.dp))
                Text(
                    tr(lang, "ЦЕЛЬ ДНЯ", "DAILY GOAL", "每日目标"),
                    color = AxiomBlue, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp
                )
                Spacer(Modifier.weight(1f))
                Text("$completed / $target", color = AxiomInk, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
            }
            val russianLessonWord = when (target) {
                1 -> "урок"
                in 2..4 -> "урока"
                else -> "уроков"
            }
            Text(
                when (lang) {
                    Lang.RU -> "Заверши $target $russianLessonWord сегодня"
                    Lang.EN -> "Complete $target lessons today"
                    Lang.ZH -> "今天完成 $target 节课程"
                },
                color = AxiomInk, fontWeight = FontWeight.Bold, fontSize = 15.sp
            )
            LinearProgressIndicator(
                progress = { (completed / target.toFloat()).coerceIn(0f, 1f) },
                Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                color = AxiomBlue,
                trackColor = Color(0xFFD4ECFA)
            )
            Text(
                if (completed >= target) tr(lang, "Цель выполнена — ты молодец!", "Goal completed — fantastic work!", "目标完成，做得真棒！")
                else tr(lang, "Небольшой шаг каждый день создаёт большой результат.", "Small steps every day add up to big progress.", "每天进步一点点，积累成大成果。"),
                color = AxiomMuted, fontSize = 10.sp
            )
        }
    }
}

@Composable
private fun PathScreen(
    lang: Lang,
    displayName: String,
    avatarId: String,
    xp: Int,
    done: Int,
    streak: Int,
    dailyDone: Int,
    dailyGoal: Int,
    educationProfile: EducationProfile,
    onEducationProfileChange: (EducationProfile) -> Unit,
    onStart: (Subject) -> Unit,
    onStartHomework: (Subject) -> Unit
) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(17.dp)
    ) {
        item {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(224.dp)
                    .clip(RoundedCornerShape(25.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF21103D), Color(0xFF3B1A69), Color(0xFF100D21))))
                    .animateContentSize()
            ) {
                AxiomHero(
                    Modifier.align(Alignment.CenterEnd).fillMaxHeight().width(198.dp),
                    female = avatarId == "rina"
                )
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF140D27), Color(0xE6140D27), Color(0x33140D27), Color.Transparent)
                        )
                    )
                )
                Column(
                    Modifier.align(Alignment.CenterStart).padding(start = 18.dp, end = 12.dp, top = 14.dp, bottom = 14.dp).width(215.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        tr(lang, "AXIOM • РЕПЕТИТОР", "AXIOM • YOUR TUTOR", "AXIOM • 学习伙伴"),
                        color = Color(0xFFD4B7FF), fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp
                    )
                    Text(
                        tr(
                            lang,
                            "Привет, ${displayName.ifBlank { "исследователь" }}!",
                            "Hello, ${displayName.ifBlank { "learner" }}!",
                            "你好，${displayName.ifBlank { "同学" }}！"
                        ),
                        color = Color.White, fontSize = 22.sp, lineHeight = 27.sp, fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        tr(lang, "Готов к новым знаниям?", "Ready for something new?", "准备好学习新知识了吗？"),
                        color = Color(0xFFE4DDF2), fontSize = 11.sp
                    )
                    Button(
                        onClick = { onStart(Subject.MATH) },
                        contentPadding = PaddingValues(horizontal = 13.dp, vertical = 7.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF8650F5),
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Filled.PlayArrow, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(tr(lang, "Начать урок", "Start lesson", "开始课程"), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HeroStat("⚡", "$xp XP")
                        HeroStat("🔥", "$streak")
                    }
                }
            }
        }
        item {
            DailyGoalCard(lang = lang, completed = dailyDone, target = dailyGoal)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(tr(lang, "ОПЫТ", "EXPERIENCE", "经验"), "$xp", Modifier.weight(1f), Color(0xFFA875FF))
                StatCard(tr(lang, "УРОКИ", "LESSONS", "课程"), "$done", Modifier.weight(1f), AxiomBlue)
                StatCard(tr(lang, "СЕРИЯ", "STREAK", "连续"), "$streak", Modifier.weight(1f), AxiomOrange)
            }
        }
        item {
            SectionTitle(
                tr(lang, "Учебное заведение и программа", "School and study programme", "学校与学习计划"),
                tr(lang, "Выбери систему, учреждение и свой класс / курс", "Choose your curriculum, institution and grade / year", "选择课程体系、学校类型和年级")
            )
        }
        item {
            EducationProfileCard(
                lang = lang,
                profile = educationProfile,
                onChange = onEducationProfileChange
            )
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = currentPalette.surface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, AxiomLine)
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(15.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Assignment, null, tint = AxiomOrange)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            tr(lang, "Домашнее задание от Axiom", "Axiom homework", "Axiom 作业"),
                            color = AxiomInk, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Text(
                        tr(
                            lang,
                            "Получи отдельный набор из 15 задач по выбранному классу, стране и учебной цели.",
                            "Generate a separate 15-question assignment for your selected grade, country and learning goal.",
                            "根据所选年级、国家和学习目标生成 15 道独立练习。"
                        ),
                        color = AxiomMuted, fontSize = 11.sp, lineHeight = 16.sp
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            modifier = Modifier.weight(1f),
                            onClick = { onStartHomework(Subject.MATH) },
                            shape = RoundedCornerShape(13.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8650F5))
                        ) {
                            Icon(Icons.Filled.Calculate, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(tr(lang, "Математика", "Maths", "数学"), fontSize = 11.sp)
                        }
                        Button(
                            modifier = Modifier.weight(1f),
                            onClick = { onStartHomework(Subject.PHYSICS) },
                            shape = RoundedCornerShape(13.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF287EB8))
                        ) {
                            Icon(Icons.Filled.Science, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(tr(lang, "Физика", "Physics", "物理"), fontSize = 11.sp)
                        }
                    }
                }
            }
        }
        item {
            SubjectLessonCard(
                lang = lang,
                subject = Subject.MATH,
                progress = done,
                enabled = true,
                title = tr(lang, "Математика", "Mathematics", "数学"),
                description = tr(lang, "Числа, логика и первые открытия", "Numbers, logic and first discoveries", "数字、逻辑与第一次发现"),
                badge = tr(lang, "РАЗДЕЛ 01", "UNIT 01", "单元 01"),
                onClick = { onStart(Subject.MATH) }
            )
        }
        item {
            SubjectLessonCard(
                lang = lang,
                subject = Subject.PHYSICS,
                progress = done,
                enabled = true,
                title = tr(lang, "Физика", "Physics", "物理"),
                description = tr(lang, "Движение, измерения и энергия", "Motion, measurement and energy", "运动、测量与能量"),
                badge = tr(lang, "РАЗДЕЛ 01", "UNIT 01", "单元 01"),
                onClick = { onStart(Subject.PHYSICS) }
            )
        }
        item {
            RoadmapNote(lang)
        }
    }
}

@Composable
private fun HeroStat(icon: String, label: String) {
    Surface(color = Color.White.copy(alpha = 0.13f), shape = CircleShape) {
        Row(Modifier.padding(horizontal = 11.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 12.sp)
            Spacer(Modifier.width(6.dp))
            Text(label, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier, accent: Color) {
    Card(modifier, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = currentPalette.surface)) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(label, color = AxiomMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = .7.sp)
            Text(value, color = accent, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, color = AxiomInk, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        Text(subtitle, color = AxiomMuted, fontSize = 12.sp)
    }
}

@Composable
private fun SubjectLessonCard(
    lang: Lang,
    subject: Subject,
    progress: Int,
    enabled: Boolean,
    title: String,
    description: String,
    badge: String,
    onClick: () -> Unit
) {
    val tint = if (subject == Subject.MATH) AxiomGreen else AxiomBlue
    Card(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = currentPalette.surface, disabledContainerColor = currentPalette.surface)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(50.dp).background(tint.copy(alpha = .13f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (subject == Subject.MATH) Icons.Filled.Calculate else Icons.Filled.Science,
                        null, tint = tint, modifier = Modifier.size(27.dp)
                    )
                }
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(badge, color = tint, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = .9.sp)
                    Text(title, color = AxiomInk, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                    Text(description, color = AxiomMuted, fontSize = 11.sp)
                }
                Icon(if (enabled) Icons.Filled.ChevronRight else Icons.Filled.Lock, null, tint = if (enabled) tint else AxiomMuted)
            }
            if (enabled) {
                LinearProgressIndicator(
                    progress = { (progress / 3f).coerceIn(0f, 1f) },
                    Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                    color = tint,
                    trackColor = AxiomCanvas
                )
                Text(
                    tr(lang, "Продолжить обучение", "Continue learning", "继续学习"),
                    color = tint, fontSize = 11.sp, fontWeight = FontWeight.Bold
                )
            } else {
                Text(
                    tr(lang, "Этот уровень откроется в следующем учебном этапе.", "This level will unlock in a future learning release.", "此阶段将在后续课程更新中开放。"),
                    color = AxiomMuted, fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun RoadmapNote(lang: Lang) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF2FF)),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Filled.AutoAwesome, null, tint = AxiomBlue)
            Spacer(Modifier.width(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(tr(lang, "Большая программа Axiom", "The Axiom curriculum", "Axiom 完整课程体系"), color = AxiomInk, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(
                    tr(lang, "Для каждого уровня доступны 50 параметризованных заданий по математике и 50 по физике. Задания имеют теги темы, навыка, сложности и экзаменационной траектории; привязка к национальным стандартам требует выбора страны.", "Each level has 50 parameterized mathematics tasks and 50 physics tasks. Items include topic, skill, difficulty and exam-track tags; exact national-standard mapping requires a country selection.", "每个阶段均有 50 道数学题和 50 道物理题，并带有主题、技能、难度和考试方向标签；精确对齐国家课程标准需要先选择国家。"),
                    color = AxiomInk, fontSize = 11.sp, lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
private fun PracticeScreen(lang: Lang, grade: Int, mathMistakes: Int, physicsMistakes: Int, onStart: (Subject) -> Unit, onStartReview: (Subject) -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        item {
            SectionTitle(
                tr(lang, "Тренировочная зона", "Practice arena", "练习空间"),
                tr(lang, "Закрепляй знания короткими раундами", "Build confidence with quick rounds", "通过短练习巩固知识")
            )
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = AxiomNavy),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(Modifier.fillMaxWidth().padding(19.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text(tr(lang, "ЕЖЕДНЕВНЫЙ ВЫЗОВ", "DAILY CHALLENGE", "每日挑战"), color = Color(0xFF9FE8D6), fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.sp)
                    Text(tr(lang, "Десять задач.\nОдин сильный мозг.", "Ten questions.\nOne stronger mind.", "十道题目，\n练就更强大脑。"), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 28.sp)
                    Text(tr(lang, "Выбери предмет и начни тренировку.", "Choose a subject and start a round.", "选择科目，开始练习。"), color = Color(0xFFD8E5F0), fontSize = 12.sp)
                }
            }
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF7E9)),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, Color(0xFFFFE1B3))
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AxiomHero(Modifier.size(58.dp), female = true)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(tr(lang, "Вернись к сложным задачам", "Bring back the tricky questions", "重新练习难题"), color = AxiomInk, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                            Text(tr(lang, "Ошибки не теряются — они возвращаются, пока навык не закрепится.", "Mistakes are saved and return until the skill sticks.", "错误会被保存，并在掌握前再次出现。"), color = AxiomMuted, fontSize = 11.sp, lineHeight = 15.sp)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            modifier = Modifier.weight(1f),
                            enabled = mathMistakes > 0,
                            onClick = { onStartReview(Subject.MATH) },
                            shape = RoundedCornerShape(13.dp)
                        ) {
                            Text(tr(lang, "∑  Математика ($mathMistakes)", "∑  Math ($mathMistakes)", "∑ 数学 ($mathMistakes)"), fontSize = 10.sp)
                        }
                        OutlinedButton(
                            modifier = Modifier.weight(1f),
                            enabled = physicsMistakes > 0,
                            onClick = { onStartReview(Subject.PHYSICS) },
                            shape = RoundedCornerShape(13.dp)
                        ) {
                            Text(tr(lang, "⚛  Физика ($physicsMistakes)", "⚛  Physics ($physicsMistakes)", "⚛ 物理 ($physicsMistakes)"), fontSize = 10.sp)
                        }
                    }
                }
            }
        }
        item {
            SubjectLessonCard(lang, Subject.MATH, 0, true,
                tr(lang, "Математика", "Mathematics", "数学"),
                tr(lang, "Счёт и логические задачи", "Arithmetic and logic puzzles", "计算与逻辑题"),
                tr(lang, "10 ЗАДАНИЙ", "10 QUESTIONS", "10 道题")
            ) { onStart(Subject.MATH) }
        }
        item {
            SubjectLessonCard(lang, Subject.PHYSICS, 0, true,
                tr(lang, "Физика", "Physics", "物理"),
                tr(lang, "Измерения и основы движения", "Measurement and motion basics", "测量与运动基础"),
                tr(lang, "3 ЗАДАНИЯ", "3 QUESTIONS", "3 道题")
            ) { onStart(Subject.PHYSICS) }
        }
        item {
            Text(
                tr(lang, "Раунд выбирает 10 заданий из банка выбранного класса и показывает объяснение после каждого ответа.", "Each round selects 10 tasks from the chosen grade bank and explains every answer.", "每轮从所选年级题库中抽取 10 道题，并在每次作答后显示讲解。"),
                color = AxiomMuted, fontSize = 11.sp, lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun AwardsScreen(lang: Lang, xp: Int, done: Int) {
    val badges = listOf(
        Triple("🌱", tr(lang, "Первый шаг", "First step", "迈出第一步"), done >= 1),
        Triple("⚡", tr(lang, "Искра знаний", "Knowledge spark", "知识火花"), xp >= 20),
        Triple("🧠", tr(lang, "Любознательный ум", "Curious mind", "好奇之心"), done >= 3),
        Triple("🏅", tr(lang, "Постоянство", "Consistency", "坚持不懈"), done >= 5),
        Triple("🔭", tr(lang, "Исследователь", "Explorer", "探索者"), done >= 10)
    )
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            SectionTitle(
                tr(lang, "Твои достижения", "Your achievements", "你的成就"),
                tr(lang, "Каждый урок приближает к новой награде", "Every lesson brings a new reward closer", "每节课都让你离新成就更近")
            )
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3DB)), shape = RoundedCornerShape(21.dp)) {
                Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("🏆", fontSize = 34.sp)
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("$xp XP", color = AxiomInk, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                        Text(tr(lang, "Накопленный опыт", "Total experience", "累计经验"), color = AxiomMuted, fontSize = 11.sp)
                    }
                }
            }
        }
        items(badges.size) { index ->
            val (emoji, name, unlocked) = badges[index]
            Card(shape = RoundedCornerShape(17.dp), colors = CardDefaults.cardColors(containerColor = currentPalette.surface)) {
                Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(46.dp).background(if (unlocked) Color(0xFFFFF3DB) else AxiomCanvas, CircleShape), contentAlignment = Alignment.Center) {
                        Text(if (unlocked) emoji else "🔒", fontSize = 22.sp)
                    }
                    Spacer(Modifier.width(13.dp))
                    Column(Modifier.weight(1f)) {
                        Text(name, color = AxiomInk, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(if (unlocked) tr(lang, "Получено", "Unlocked", "已解锁") else tr(lang, "Продолжай заниматься", "Keep learning to unlock", "继续学习即可解锁"), color = AxiomMuted, fontSize = 10.sp)
                    }
                    if (unlocked) Icon(Icons.Filled.CheckCircle, null, tint = AxiomGreen)
                }
            }
        }
    }
}

@Composable
private fun ProfileScreen(
    lang: Lang,
    xp: Int,
    done: Int,
    guestId: String,
    displayName: String,
    avatarId: String,
    accountLabel: String,
    onAccountInfo: () -> Unit,
    onOpenSettings: () -> Unit,
    onLanguage: (Lang) -> Unit
) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = AxiomNavy),
                shape = RoundedCornerShape(26.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text(
                            tr(lang, "ТВОЯ ВСЕЛЕННАЯ", "YOUR UNIVERSE", "你的学习宇宙"),
                            color = Color(0xFF9FE8D6), fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp
                        )
                        Text(
                            tr(
                                lang,
                                "Привет, ${displayName.ifBlank { "исследователь" }}!",
                                "Hello, ${displayName.ifBlank { "explorer" }}!",
                                "你好，${displayName.ifBlank { "探索者" }}！"
                            ),
                            color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Black
                        )
                        Text(
                            tr(lang, "Ты уже заработал $xp XP и прошёл $done уроков.", "You have earned $xp XP and completed $done lessons.", "你已获得 $xp 经验并完成 $done 节课程。"),
                            color = Color(0xFFD7E7F3), fontSize = 11.sp, lineHeight = 16.sp
                        )
                    }
                    AxiomHero(
                        Modifier.size(112.dp),
                        female = avatarId == "rina",
                        mood = AxiomHeroMood.CELEBRATE
                    )
                }
                Row(
                    Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, bottom = 15.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProfileMetric(tr(lang, "ОПЫТ", "XP", "经验"), xp.toString())
                    ProfileMetric(tr(lang, "УРОКИ", "LESSONS", "课程"), done.toString())
                    ProfileMetric(tr(lang, "УРОВЕНЬ", "LEVEL", "等级"), (1 + xp / 100).toString())
                }
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(21.dp),
                colors = CardDefaults.cardColors(containerColor = currentPalette.surface),
                border = BorderStroke(1.dp, AxiomLine)
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AxiomHero(
                            Modifier.size(62.dp),
                            female = avatarId == "rina"
                        )
                        Column(Modifier.weight(1f).padding(start = 10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(accountLabel, color = AxiomInk, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                            Text(
                                if (accountLabel.contains("@"))
                                    tr(lang, "Аккаунт подключён", "Account connected", "账户已连接")
                                else
                                    tr(lang, "Гостевой режим • данные на устройстве", "Guest mode • data on this device", "访客模式 • 数据保存在本设备"),
                                color = AxiomMuted, fontSize = 10.sp
                            )
                        }
                        Icon(Icons.Filled.Shield, null, tint = AxiomGreen)
                    }
                    Text(
                        tr(lang, "ID профиля: ${guestId.takeLast(8)}", "Profile ID: ${guestId.takeLast(8)}", "档案 ID：${guestId.takeLast(8)}"),
                        color = AxiomMuted, fontSize = 10.sp
                    )
                    OutlinedButton(onClick = onAccountInfo, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                        Icon(Icons.Filled.Person, null)
                        Spacer(Modifier.width(8.dp))
                        Text(tr(lang, "Управление аккаунтом", "Manage account", "管理账户"))
                    }
                }
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(21.dp),
                colors = CardDefaults.cardColors(containerColor = currentPalette.surface),
                border = BorderStroke(1.dp, AxiomLine)
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(tr(lang, "Язык приложения", "App language", "应用语言"), color = AxiomInk, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                            Text(tr(lang, "Выбери язык интерфейса и заданий", "Choose the interface and lesson language", "选择界面和课程语言"), color = AxiomMuted, fontSize = 10.sp)
                        }
                        AxiomHero(Modifier.size(54.dp), female = false)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(Lang.RU to "Русский", Lang.EN to "English", Lang.ZH to "中文").forEach { (item, label) ->
                            val active = item == lang
                            Surface(
                                modifier = Modifier.weight(1f).clickable { onLanguage(item) },
                                shape = RoundedCornerShape(13.dp),
                                color = if (active) AxiomGreen.copy(alpha = .14f) else AxiomCanvas,
                                border = if (active) BorderStroke(1.dp, AxiomGreen) else null
                            ) {
                                Text(label, Modifier.padding(vertical = 11.dp), color = if (active) AxiomGreenDark else AxiomInk, fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(21.dp),
                colors = CardDefaults.cardColors(containerColor = currentPalette.surface),
                border = BorderStroke(1.dp, AxiomLine),
                modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenSettings)
            ) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(13.dp), color = AxiomBlue.copy(alpha = .12f), modifier = Modifier.size(44.dp)) {
                        Icon(Icons.Filled.Settings, null, tint = AxiomBlue, modifier = Modifier.padding(10.dp))
                    }
                    Column(Modifier.weight(1f).padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(tr(lang, "Все настройки", "All settings", "全部设置"), color = AxiomInk, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                        Text(tr(lang, "Тема, звук, вибрация, анимации и напоминания", "Theme, sound, haptics, motion and reminders", "主题、声音、触觉反馈、动画与提醒"), color = AxiomMuted, fontSize = 10.sp)
                    }
                    Icon(Icons.Filled.ChevronRight, null, tint = AxiomMuted)
                }
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(19.dp),
                colors = CardDefaults.cardColors(containerColor = currentPalette.surface)
            ) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    AxiomHero(Modifier.size(55.dp), female = true, mood = AxiomHeroMood.CELEBRATE)
                    Column(Modifier.weight(1f).padding(start = 10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(tr(lang, "Axiom • версия 0.7.0", "Axiom • version 0.7.0", "Axiom • 版本 0.7.0"), color = AxiomInk, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(tr(lang, "Математика и физика с Алексом и Риной.", "Mathematics and physics with Alex and Rina.", "与 Alex 和 Rina 一起探索数学与物理。"), color = AxiomMuted, fontSize = 10.sp, lineHeight = 15.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(value, color = AxiomInk, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
        Text(label, color = AxiomMuted, fontWeight = FontWeight.Bold, fontSize = 9.sp)
    }
}

@Composable
private fun LessonScreen(
    lang: Lang,
    subject: Subject,
    question: Question,
    index: Int,
    total: Int,
    selected: Int,
    checked: Boolean,
    hearts: Int,
    soundEnabled: Boolean,
    hapticsEnabled: Boolean,
    animationsEnabled: Boolean,
    onClose: () -> Unit,
    onSelect: (Int) -> Unit,
    onCheck: () -> Unit,
    onRetry: () -> Unit,
    onNext: () -> Unit
) {
    val correct = selected == question.correct
    val view = LocalView.current
    val toneGenerator = remember { ToneGenerator(AudioManager.STREAM_MUSIC, 40) }
    DisposableEffect(toneGenerator) { onDispose { toneGenerator.release() } }
    Column(
        Modifier.fillMaxSize().background(AxiomCanvas).padding(horizontal = 20.dp, vertical = 15.dp).animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(17.dp)
        ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onClose) { Icon(Icons.Filled.Close, tr(lang, "Закрыть", "Close", "关闭"), tint = AxiomMuted) }
            LinearProgressIndicator(
                progress = { (index + if (checked && correct) 1 else 0).toFloat() / total },
                Modifier.weight(1f).height(9.dp).clip(CircleShape),
                color = AxiomGreen,
                trackColor = AxiomLine
            )
            Text("❤️ $hearts", Modifier.padding(start = 12.dp), color = AxiomInk, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
        Text(
            tr(lang, if (subject == Subject.MATH) "МАТЕМАТИКА • УРОВЕНЬ ${question.grade}" else "ФИЗИКА • УРОВЕНЬ ${question.grade}",
                if (subject == Subject.MATH) "MATH • LEVEL ${question.grade}" else "PHYSICS • LEVEL ${question.grade}",
                if (subject == Subject.MATH) "数学 • 阶段 ${question.grade}" else "物理 • 阶段 ${question.grade}"),
            color = if (subject == Subject.MATH) AxiomGreenDark else AxiomBlue,
            fontWeight = FontWeight.ExtraBold, fontSize = 10.sp, letterSpacing = 1.sp
        )
        Text(tr(lang, "Тема: ${question.topic.replace('_', ' ')} • уровень сложности ${question.difficulty}/5", "Topic: ${question.topic.replace('_', ' ')} • adaptive difficulty ${question.difficulty}/5", "主题：${question.topic.replace('_', ' ')} • 难度 ${question.difficulty}/5"), color = AxiomMuted, fontSize = 10.sp)
        if (question.isReview) {
            Surface(
                color = Color(0xFFFFE7C2),
                shape = RoundedCornerShape(9.dp)
            ) {
                Text(
                    tr(lang, "ПОВТОРЕНИЕ • РАБОТА НАД ОШИБКОЙ", "REVIEW • MISTAKE RETRIEVAL", "复习 • 错题回顾"),
                    Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    color = Color(0xFF8B5515), fontSize = 9.sp, fontWeight = FontWeight.ExtraBold
                )
            }
        }
        Text(question.prompt, color = AxiomInk, fontSize = 27.sp, lineHeight = 33.sp, fontWeight = FontWeight.ExtraBold)
        Text(tr(lang, "Выбери правильный ответ", "Choose the correct answer", "选择正确答案"), color = AxiomMuted, fontSize = 12.sp)
        question.choices.forEachIndexed { choiceIndex, choice ->
            val isSelected = selected == choiceIndex
            val isCorrect = choiceIndex == question.correct
            val fill = when {
                checked && isCorrect -> Color(0xFFE8F8DD)
                checked && isSelected && !isCorrect -> Color(0xFFFFE9E8)
                isSelected -> Color(0xFFE8F4FF)
                else -> currentPalette.surface
            }
            val stroke = when {
                checked && isCorrect -> AxiomGreen
                checked && isSelected -> Color(0xFFE45C55)
                isSelected -> AxiomBlue
                else -> AxiomLine
            }
            Card(
                onClick = { if (!checked) onSelect(choiceIndex) },
                enabled = !checked,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(17.dp),
                border = BorderStroke(if (isSelected || checked && isCorrect) 2.dp else 1.dp, stroke),
                colors = CardDefaults.cardColors(containerColor = fill, disabledContainerColor = fill)
            ) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 17.dp, vertical = 17.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(('A'.code + choiceIndex).toChar().toString(), color = AxiomMuted, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(Modifier.width(15.dp))
                    Text(choice, color = AxiomInk, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    if (checked && isCorrect) Icon(Icons.Filled.CheckCircle, null, tint = AxiomGreen)
                }
            }
        }
        AnimatedVisibility(
            visible = checked,
            enter = if (animationsEnabled)
                fadeIn(animationSpec = tween(220)) + slideInVertically(animationSpec = tween(260)) { it / 4 }
            else EnterTransition.None
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = if (correct) Color(0xFFE8F8DD) else Color(0xFFFFF1DF)),
                shape = RoundedCornerShape(17.dp)
            ) {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    AxiomHero(
                        Modifier.size(66.dp),
                        female = !correct,
                        mood = if (correct) AxiomHeroMood.CELEBRATE else AxiomHeroMood.THINKING,
                        animationsEnabled = animationsEnabled
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            if (correct) tr(lang, "Отлично! +10 XP", "Great job! +10 XP", "太棒了！+10 经验") else tr(lang, "Разберёмся вместе", "Let's work it out", "让我们一起理解"),
                            color = if (correct) AxiomGreenDark else Color(0xFF9A641A),
                            fontWeight = FontWeight.ExtraBold, fontSize = 13.sp
                        )
                        Text(question.explanation, color = AxiomInk, fontSize = 12.sp, lineHeight = 17.sp)
                    }
                }
            }
        }
        }
        Button(
            onClick = {
                when {
                    !checked -> {
                        val answerWasCorrect = selected == question.correct
                        if (hapticsEnabled) {
                            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                        }
                        if (soundEnabled) {
                            toneGenerator.startTone(
                                if (answerWasCorrect) ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_PROP_NACK,
                                115
                            )
                        }
                        onCheck()
                    }
                    correct -> onNext()
                    else -> onRetry()
                }
            },
            enabled = selected >= 0,
            modifier = Modifier.fillMaxWidth().height(56.dp).animateContentSize(),
            shape = RoundedCornerShape(17.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AxiomGreen, disabledContainerColor = Color(0xFFB9DDA1))
        ) {
            Text(
                when {
                    !checked -> tr(lang, "Проверить", "Check answer", "检查答案")
                    correct -> if (index == total - 1) tr(lang, "Завершить урок", "Finish lesson", "完成课程") else tr(lang, "Дальше", "Continue", "继续")
                    else -> tr(lang, "Попробовать ещё", "Try again", "再试一次")
                },
                fontWeight = FontWeight.ExtraBold, fontSize = 15.sp
            )
        }
    }
}
