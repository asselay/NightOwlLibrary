package com.nightowl.library.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nightowl.library.data.model.ReservationSort
import com.nightowl.library.data.model.ThemeMode
import com.nightowl.library.data.model.UserPreferences
import com.nightowl.library.ui.components.AppTopBar
import com.nightowl.library.ui.components.RadioOptionRow
import com.nightowl.library.ui.theme.NightOwlPreview
import com.nightowl.library.viewmodel.SettingsViewModel
import com.nightowl.library.work.ReminderScheduler

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory)
) {
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val scheduledReminders by viewModel.scheduledReminders.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var permissionDenied by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) pendingAction?.invoke()
        permissionDenied = !granted
        pendingAction = null
    }

    val runWithNotificationPermission: (() -> Unit) -> Unit = { action ->
        val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
        if (needsPermission) {
            pendingAction = action
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            permissionDenied = false
            action()
        }
    }

    SettingsContent(
        preferences = preferences,
        scheduledReminders = scheduledReminders,
        permissionDenied = permissionDenied,
        onThemeModeChange = viewModel::onThemeModeChange,
        onReservationSortChange = viewModel::onReservationSortChange,
        onRemindersChange = { enabled ->
            if (enabled) {
                runWithNotificationPermission { viewModel.onRemindersChange(true) }
            } else {
                viewModel.onRemindersChange(false)
            }
        },
        onTestReminder = { runWithNotificationPermission { viewModel.sendTestReminder() } },
        onBack = onBack
    )
}

@Composable
fun SettingsContent(
    preferences: UserPreferences,
    scheduledReminders: Int,
    permissionDenied: Boolean,
    onThemeModeChange: (ThemeMode) -> Unit,
    onReservationSortChange: (ReservationSort) -> Unit,
    onRemindersChange: (Boolean) -> Unit,
    onTestReminder: () -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(title = "Settings", onBack = onBack)

        Column(
            modifier = Modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SettingsSection(
                title = "App theme",
                description = "Choose how NightOwl looks."
            ) {
                ThemeMode.entries.forEach { mode ->
                    RadioOptionRow(
                        label = mode.label,
                        selected = preferences.themeMode == mode,
                        onClick = { onThemeModeChange(mode) }
                    )
                }
            }

            SettingsSection(
                title = "Reservations order",
                description = "How the Bookings list is sorted."
            ) {
                ReservationSort.entries.forEach { option ->
                    RadioOptionRow(
                        label = option.label,
                        selected = preferences.reservationSort == option,
                        onClick = { onReservationSortChange(option) }
                    )
                }
            }

            SettingsSection(
                title = "Reservation reminders",
                description = "Get a notification ${ReminderScheduler.REMINDER_MINUTES_BEFORE} minutes " +
                        "before your reserved seat starts. Reminders run in the background with WorkManager."
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (preferences.remindersEnabled) "Reminders are on" else "Reminders are off",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = preferences.remindersEnabled,
                        onCheckedChange = onRemindersChange
                    )
                }
                Text(
                    text = "Scheduled reminders: $scheduledReminders",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                OutlinedButton(onClick = onTestReminder, modifier = Modifier.fillMaxWidth()) {
                    Icon(imageVector = Icons.Default.Notifications, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Send test reminder in ${ReminderScheduler.TEST_DELAY_SECONDS} seconds")
                }
                if (permissionDenied) {
                    Text(
                        text = "Notifications are blocked. Allow them in the phone settings to get reminders.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            Text(
                text = "Your choices are saved on this device with DataStore and stay after you close and reopen the app.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    description: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(text = description, style = MaterialTheme.typography.bodySmall)
            content()
        }
    }
}

@PreviewLightDark
@Composable
private fun SettingsPreview() {
    NightOwlPreview {
        SettingsContent(
            preferences = UserPreferences(ThemeMode.DARK, ReservationSort.BY_ZONE, true),
            scheduledReminders = 2,
            permissionDenied = false,
            onThemeModeChange = {},
            onReservationSortChange = {},
            onRemindersChange = {},
            onTestReminder = {},
            onBack = {}
        )
    }
}