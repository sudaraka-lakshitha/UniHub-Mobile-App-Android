package com.example.ui.screens

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.utils.MOTIVATIONAL_QUOTES
import com.example.ui.utils.calculateOverallGpa
import com.example.ui.utils.showNotification
import com.example.ui.utils.stopAlarm
import com.example.ui.utils.triggerAlarm
import com.example.viewmodel.AcademicViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UniHubApp(
    viewModel: AcademicViewModel,
    isDarkTheme: Boolean,
    onThemeToggle: () -> Unit
) {
    val context = LocalContext.current

    val userProfile by viewModel.userProfile.collectAsState()
    val semesters by viewModel.semesters.collectAsState()
    val reminders by viewModel.reminders.collectAsState()
    val allSubjects by viewModel.allSubjects.collectAsState()
    val tasks by viewModel.tasks.collectAsState()

    var activeTab by remember { mutableStateOf(0) }

    var activeNotification by remember { mutableStateOf<String?>(null) }
    var notificationType by remember { mutableStateOf("info") }

    val showBannerNotification = { text: String, type: String ->
        activeNotification = text
        notificationType = type
    }

    LaunchedEffect(activeNotification) {
        if (activeNotification != null) {
            delay(3000)
            activeNotification = null
        }
    }

    val prefs = remember { context.getSharedPreferences("unihub_prefs", Context.MODE_PRIVATE) }

    var focusDurationMin by remember { mutableStateOf(prefs.getInt("focus_duration", 25)) }
    var shortBreakDurationMin by remember { mutableStateOf(prefs.getInt("short_break_duration", 5)) }
    var longBreakDurationMin by remember { mutableStateOf(prefs.getInt("long_break_duration", 15)) }

    var totalFocusSessions by remember { mutableStateOf(prefs.getInt("total_focus_sessions", 0)) }
    var totalStudySessionsToday by remember { mutableStateOf(prefs.getInt("today_study_sessions", 0)) }
    var totalFocusedMinutes by remember { mutableStateOf(prefs.getInt("total_focus_minutes", 0)) }
    var studyStreakDays by remember { mutableStateOf(prefs.getInt("study_streak", 1)) }
    var currentSessionDots by remember { mutableStateOf(prefs.getInt("session_dots", 0)) }

    var sessionNotesText by remember { mutableStateOf(prefs.getString("session_notes", "") ?: "") }

    var isTimerRunning by remember { mutableStateOf(false) }
    var timerMode by remember { mutableStateOf("Focus") }
    var secondsRemaining by remember { mutableStateOf(focusDurationMin * 60) }
    var initialDurationSeconds by remember { mutableStateOf(focusDurationMin * 60) }

    var showTimerFinishedPopup by remember { mutableStateOf(false) }
    var timerFinishedMessage by remember { mutableStateOf("") }
    var quoteString by remember { mutableStateOf(MOTIVATIONAL_QUOTES.random()) }

    var timeString by remember { mutableStateOf("") }
    var dateString by remember { mutableStateOf("") }

    var isMusicPlaying by remember { mutableStateOf(false) }
    var musicVolume by remember { mutableStateOf(0.5f) }
    
    val savedDefaultUri = prefs.getString("default_music_uri", "") ?: ""
    val savedDefaultName = prefs.getString("default_music_name", "No track loaded yet") ?: "No track loaded yet"
    
    var customMusicFileName by remember { mutableStateOf(prefs.getString("music_file_name", savedDefaultName) ?: savedDefaultName) }
    var customMusicFileUriString by remember { mutableStateOf(prefs.getString("music_file_uri", savedDefaultUri) ?: savedDefaultUri) }
    var hasUploadedAnyMusic by remember { mutableStateOf(prefs.getBoolean("has_uploaded_any_music", false)) }

    var musicTracksList by remember {
        val set = prefs.getStringSet("music_tracks_list", null)
        val list = mutableListOf<Pair<String, String>>()
        if (set != null) {
            for (s in set) {
                val parts = s.split("|||")
                if (parts.size == 2) {
                    list.add(parts[0] to parts[1])
                }
            }
        }
        mutableStateOf(list.toList())
    }

    val mediaPlayer = remember { MediaPlayer() }
    var currentLoadedSource by remember { mutableStateOf("") }

    fun playAudioSource(source: String) {
        try {
            mediaPlayer.reset()
            if (source.isNotEmpty()) {
                val uri = Uri.parse(source)
                mediaPlayer.setDataSource(context, uri)
                mediaPlayer.isLooping = true
                mediaPlayer.prepareAsync()
                mediaPlayer.setOnPreparedListener { mp ->
                    mp.setVolume(musicVolume, musicVolume)
                    if (isMusicPlaying) {
                        mp.start()
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            showBannerNotification("⚠️ Unable to play selected track", "warning")
        }
    }

    LaunchedEffect(customMusicFileUriString) {
        val source = customMusicFileUriString
        if (source.isNotEmpty() && source != currentLoadedSource) {
            currentLoadedSource = source
            playAudioSource(source)
        }
    }

    LaunchedEffect(isMusicPlaying) {
        try {
            if (isMusicPlaying) {
                if (!mediaPlayer.isPlaying && currentLoadedSource.isNotEmpty()) {
                    mediaPlayer.start()
                }
            } else {
                if (mediaPlayer.isPlaying) {
                    mediaPlayer.pause()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    LaunchedEffect(musicVolume) {
        try {
            mediaPlayer.setVolume(musicVolume, musicVolume)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                mediaPlayer.release()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            val now = Calendar.getInstance().time
            timeString = SimpleDateFormat("hh:mm:ss a", Locale.getDefault()).format(now)
            dateString = SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault()).format(now)
            delay(1000)
        }
    }

    LaunchedEffect(isTimerRunning, secondsRemaining) {
        if (isTimerRunning && secondsRemaining > 0) {
            delay(1000)
            secondsRemaining -= 1
        } else if (isTimerRunning && secondsRemaining <= 0) {
            isTimerRunning = false
            
            triggerAlarm(context)
            showNotification(context, "Timer Completed!", "Your current $timerMode session has finished.")

            if (timerMode == "Focus") {
                val addedMins = focusDurationMin
                totalFocusSessions += 1
                totalStudySessionsToday += 1
                totalFocusedMinutes += addedMins
                currentSessionDots += 1

                prefs.edit().apply {
                    putInt("total_focus_sessions", totalFocusSessions)
                    putInt("today_study_sessions", totalStudySessionsToday)
                    putInt("total_focus_minutes", totalFocusedMinutes)
                    putInt("session_dots", currentSessionDots)
                }.apply()

                showBannerNotification("⭐ Focus session completed!", "success")
                quoteString = MOTIVATIONAL_QUOTES.random()

                if (currentSessionDots >= 4) {
                    currentSessionDots = 0
                    prefs.edit().putInt("session_dots", 0).apply()
                    timerFinishedMessage = "Amazing job! You have completed a full Pomodoro Cycle (4 sessions). Take a well-deserved Long Break!"
                    timerMode = "Long Break"
                    secondsRemaining = longBreakDurationMin * 60
                    initialDurationSeconds = longBreakDurationMin * 60
                } else {
                    timerFinishedMessage = "Focus Session Finished! Time to take a short break."
                    timerMode = "Short Break"
                    secondsRemaining = shortBreakDurationMin * 60
                    initialDurationSeconds = shortBreakDurationMin * 60
                }
            } else {
                timerFinishedMessage = if (timerMode == "Short Break") {
                    "Break Finished! Ready to study again?"
                } else {
                    "Long Break Finished! Ready to start a brand new cycle?"
                }
                timerMode = "Focus"
                secondsRemaining = focusDurationMin * 60
                initialDurationSeconds = focusDurationMin * 60
                showBannerNotification("⏰ Break finished. Let's study!", "info")
            }
            showTimerFinishedPopup = true
        }
    }

    val updateTimerDurations = { focus: Int, short: Int, long: Int ->
        focusDurationMin = focus
        shortBreakDurationMin = short
        longBreakDurationMin = long
        prefs.edit().apply {
            putInt("focus_duration", focus)
            putInt("short_break_duration", short)
            putInt("long_break_duration", long)
        }.apply()
        isTimerRunning = false
        timerMode = "Focus"
        secondsRemaining = focus * 60
        initialDurationSeconds = focus * 60
        showBannerNotification("⏱️ Durations updated and auto-saved!", "success")
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    icon = { Icon(Icons.Filled.HourglassEmpty, "Focus Timer") },
                    label = { Text("Timer", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
                NavigationBarItem(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    icon = { Icon(Icons.Filled.School, "GPA Planner") },
                    label = { Text("GPA", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
                NavigationBarItem(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    icon = { Icon(Icons.Filled.NotificationsActive, "Reminders") },
                    label = { Text("Deadlines", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
                NavigationBarItem(
                    selected = activeTab == 3,
                    onClick = { activeTab = 3 },
                    icon = { Icon(Icons.Filled.Assignment, "Tasks") },
                    label = { Text("Tasks", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
                NavigationBarItem(
                    selected = activeTab == 4,
                    onClick = { activeTab = 4 },
                    icon = { Icon(Icons.Filled.AccountCircle, "Profile") },
                    label = { Text("Profile", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
            }
        },
        topBar = {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "UniHub",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = (-0.5).sp
                        )
                        Text(
                            text = "Your Secure Academic HQ",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = onThemeToggle,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                                .testTag("theme_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Filled.WbSunny else Icons.Filled.NightsStay,
                                contentDescription = "Toggle Theme Mode",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        val displayName = userProfile?.name ?: "Student"
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AccountCircle,
                                    contentDescription = "User Name Badge",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = displayName,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = activeNotification != null,
                    enter = slideInVertically() + fadeIn(),
                    exit = slideOutVertically() + fadeOut()
                ) {
                    val backgroundColor = when (notificationType) {
                        "success" -> Color(0xFF10B981)
                        "warning" -> Color(0xFFF59E0B)
                        else -> MaterialTheme.colorScheme.primary
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(backgroundColor)
                            .padding(vertical = 10.dp, horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = "Notification Icon",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = activeNotification ?: "",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeTab) {
                0 -> FocusTimerScreen(
                    timeString = timeString,
                    dateString = dateString,
                    focusDurationMin = focusDurationMin,
                    shortBreakDurationMin = shortBreakDurationMin,
                    longBreakDurationMin = longBreakDurationMin,
                    totalFocusSessions = totalFocusSessions,
                    totalStudySessionsToday = totalStudySessionsToday,
                    totalFocusedMinutes = totalFocusedMinutes,
                    studyStreakDays = studyStreakDays,
                    currentSessionDots = currentSessionDots,
                    sessionNotesText = sessionNotesText,
                    isTimerRunning = isTimerRunning,
                    timerMode = timerMode,
                    secondsRemaining = secondsRemaining,
                    initialDurationSeconds = initialDurationSeconds,
                    quoteString = quoteString,
                    isMusicPlaying = isMusicPlaying,
                    musicVolume = musicVolume,
                    customMusicFileName = customMusicFileName,
                    hasUploadedAnyMusic = hasUploadedAnyMusic,
                    onTimerToggle = { isTimerRunning = !isTimerRunning },
                    onTimerReset = {
                        isTimerRunning = false
                        val mins = when (timerMode) {
                            "Focus" -> focusDurationMin
                            "Short Break" -> shortBreakDurationMin
                            else -> longBreakDurationMin
                        }
                        secondsRemaining = mins * 60
                        initialDurationSeconds = mins * 60
                        showBannerNotification("⏱️ Timer reloaded to start!", "info")
                    },
                    onModeChange = { mode ->
                        isTimerRunning = false
                        timerMode = mode
                        val mins = when (mode) {
                            "Focus" -> focusDurationMin
                            "Short Break" -> shortBreakDurationMin
                            else -> longBreakDurationMin
                        }
                        secondsRemaining = mins * 60
                        initialDurationSeconds = mins * 60
                        showBannerNotification("Switch to $mode", "info")
                    },
                    onNotesChange = { text ->
                        sessionNotesText = text
                        prefs.edit().putString("session_notes", text).apply()
                    },
                    onNotesSave = {
                        prefs.edit().putString("session_notes", sessionNotesText).apply()
                        showBannerNotification("📝 Practical Study Notes auto-saved!", "success")
                    },
                    onNotesClear = {
                        sessionNotesText = ""
                        prefs.edit().putString("session_notes", "").apply()
                        showBannerNotification("🗑️ Notes cleared", "warning")
                    },
                    onMusicPlayToggle = {
                        if (customMusicFileUriString.isNotEmpty()) {
                            isMusicPlaying = !isMusicPlaying
                            showBannerNotification(if (isMusicPlaying) "🎵 Playing study track" else "⏸️ Audio paused", "info")
                        } else {
                            showBannerNotification("⚠️ No custom soundtrack loaded yet. Upload one first!", "warning")
                        }
                    },
                    onVolumeChange = { vol -> musicVolume = vol },
                    onMusicRestart = {
                        isMusicPlaying = true
                        showBannerNotification("↺ Restarted soundtrack", "info")
                    },
                    onMusicRemove = {
                        customMusicFileName = "No track loaded yet"
                        customMusicFileUriString = ""
                        isMusicPlaying = false
                        hasUploadedAnyMusic = false
                        prefs.edit()
                            .putString("music_file_name", "No track loaded yet")
                            .putString("music_file_uri", "")
                            .putString("default_music_name", "")
                            .putString("default_music_uri", "")
                            .putBoolean("has_uploaded_any_music", false)
                            .apply()
                        showBannerNotification("🗑️ Track cleared. Upload a new track to configure default settings.", "warning")
                    },
                    onMusicUploaded = { name, uriString, setAsDefault ->
                        val updatedList = musicTracksList.toMutableList()
                        if (updatedList.none { it.second == uriString }) {
                            updatedList.add(name to uriString)
                            musicTracksList = updatedList.toList()
                            val set = updatedList.map { "${it.first}|||${it.second}" }.toSet()
                            prefs.edit().putStringSet("music_tracks_list", set).apply()
                        }

                        customMusicFileName = name
                        customMusicFileUriString = uriString
                        isMusicPlaying = true
                        
                        val editor = prefs.edit()
                        editor.putString("music_file_name", name)
                        editor.putString("music_file_uri", uriString)
                        
                        if (!hasUploadedAnyMusic || setAsDefault) {
                            hasUploadedAnyMusic = true
                            editor.putBoolean("has_uploaded_any_music", true)
                            editor.putString("default_music_name", name)
                            editor.putString("default_music_uri", uriString)
                            showBannerNotification("🎵 Loaded & Set as Default: $name", "success")
                        } else {
                            showBannerNotification("🎵 Loaded track: $name", "success")
                        }
                        editor.apply()
                        hasUploadedAnyMusic = prefs.getBoolean("has_uploaded_any_music", true)
                    },
                    musicTracksList = musicTracksList,
                    onMusicTrackSelect = { name, uriString ->
                        customMusicFileName = name
                        customMusicFileUriString = uriString
                        isMusicPlaying = true
                        prefs.edit()
                            .putString("music_file_name", name)
                            .putString("music_file_uri", uriString)
                            .apply()
                        showBannerNotification("🎵 Loaded track: $name", "success")
                    },
                    onMusicTracksListUpdate = { newList ->
                        musicTracksList = newList.toList()
                        val set = newList.map { "${it.first}|||${it.second}" }.toSet()
                        prefs.edit().putStringSet("music_tracks_list", set).apply()
                    },
                    onUpdateTimerDurations = updateTimerDurations,
                    completedTaskCount = tasks.filter { it.isCompleted }.size
                )
                1 -> AcademicGpaScreen(
                    semesters = semesters,
                    allSubjects = allSubjects,
                    viewModel = viewModel,
                    showBannerNotification = showBannerNotification
                )
                2 -> DeadlinesRemindersScreen(
                    reminders = reminders,
                    viewModel = viewModel,
                    showBannerNotification = showBannerNotification
                )
                3 -> TaskManagerScreen(
                    tasks = tasks,
                    viewModel = viewModel,
                    showBannerNotification = showBannerNotification
                )
                4 -> ProfileAuthScreen(
                    userProfile = userProfile,
                    viewModel = viewModel,
                    gpaScore = calculateOverallGpa(allSubjects, viewModel),
                    completedTasks = tasks.filter { it.isCompleted }.size,
                    focusMins = totalFocusedMinutes,
                    sessions = totalFocusSessions,
                    studyStreak = studyStreakDays,
                    isDarkTheme = isDarkTheme,
                    onThemeToggle = onThemeToggle,
                    showBannerNotification = showBannerNotification
                )
            }

            if (showTimerFinishedPopup) {
                Dialog(onDismissRequest = { 
                    showTimerFinishedPopup = false 
                    stopAlarm()
                }) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
                            .padding(24.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.HourglassDisabled,
                                    contentDescription = "Done Alert",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(32.dp)
                                )
                            }

                            Text(
                                text = "Timer Completed!",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Text(
                                text = timerFinishedMessage,
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )

                            Button(
                                onClick = { 
                                    showTimerFinishedPopup = false 
                                    stopAlarm()
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Acknowledge", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
