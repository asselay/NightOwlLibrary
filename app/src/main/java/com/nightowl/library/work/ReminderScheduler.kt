package com.nightowl.library.work

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.nightowl.library.data.model.Reservation
import java.util.Calendar
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ReminderScheduler(context: Context) {

    private val workManager = WorkManager.getInstance(context.applicationContext)

    val scheduledReminderCount: Flow<Int> = workManager
        .getWorkInfosByTagFlow(TAG_RESERVATION_REMINDER)
        .map { infos -> infos.count { it.state == WorkInfo.State.ENQUEUED } }

    fun scheduleReservationReminder(reservation: Reservation) {
        val request = OneTimeWorkRequestBuilder<ReservationReminderWorker>()
            .setInitialDelay(delayUntilReminder(reservation.startHour), TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(ReservationReminderWorker.KEY_RESERVATION_ID to reservation.id))
            .addTag(TAG_RESERVATION_REMINDER)
            .addTag(workName(reservation.id))
            .build()
        workManager.enqueueUniqueWork(workName(reservation.id), ExistingWorkPolicy.REPLACE, request)
    }

    fun scheduleAll(reservations: List<Reservation>) {
        reservations.forEach { scheduleReservationReminder(it) }
    }

    fun cancelReservationReminder(reservationId: Int) {
        workManager.cancelUniqueWork(workName(reservationId))
    }

    fun cancelAllReservationReminders() {
        workManager.cancelAllWorkByTag(TAG_RESERVATION_REMINDER)
    }

    fun sendTestReminder() {
        val request = OneTimeWorkRequestBuilder<ReservationReminderWorker>()
            .setInitialDelay(TEST_DELAY_SECONDS, TimeUnit.SECONDS)
            .setInputData(workDataOf(ReservationReminderWorker.KEY_IS_TEST to true))
            .addTag(TEST_WORK_NAME)
            .build()
        workManager.enqueueUniqueWork(TEST_WORK_NAME, ExistingWorkPolicy.REPLACE, request)
    }

    companion object {
        const val REMINDER_MINUTES_BEFORE = 15
        const val TEST_DELAY_SECONDS = 10L
        private const val TAG_RESERVATION_REMINDER = "reservation_reminder"
        private const val TEST_WORK_NAME = "test_reminder"

        private fun workName(reservationId: Int) = "reservation_reminder_$reservationId"

        fun delayUntilReminder(startHour: Int, nowMillis: Long = System.currentTimeMillis()): Long {
            val reminderTime = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                set(Calendar.HOUR_OF_DAY, startHour)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                add(Calendar.MINUTE, -REMINDER_MINUTES_BEFORE)
            }
            if (reminderTime.timeInMillis <= nowMillis) {
                reminderTime.add(Calendar.DAY_OF_YEAR, 1)
            }
            return reminderTime.timeInMillis - nowMillis
        }
    }
}