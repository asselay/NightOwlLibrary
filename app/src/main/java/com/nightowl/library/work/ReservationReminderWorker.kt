package com.nightowl.library.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.nightowl.library.NightOwlApplication
import com.nightowl.library.notifications.NotificationHelper
import kotlinx.coroutines.flow.first

class ReservationReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        if (inputData.getBoolean(KEY_IS_TEST, false)) {
            NotificationHelper.showReminder(
                context = applicationContext,
                notificationId = TEST_NOTIFICATION_ID,
                title = "NightOwl test reminder",
                message = "WorkManager works! Your seat reminders will look like this."
            )
            return Result.success()
        }

        val reservationId = inputData.getInt(KEY_RESERVATION_ID, -1)
        if (reservationId <= 0) return Result.failure()

        val container = (applicationContext as NightOwlApplication).container
        val preferences = container.userPreferencesRepository.preferences.first()
        if (!preferences.remindersEnabled) return Result.success()

        val reservation = container.reservationRepository.getReservation(reservationId)
            ?: return Result.success()

        NotificationHelper.showReminder(
            context = applicationContext,
            notificationId = reservation.id,
            title = "Your study seat starts soon",
            message = "${reservation.seatName} in ${reservation.zoneName} is reserved for " +
                    "${reservation.studentName} at ${reservation.timeRange}."
        )
        return Result.success()
    }

    companion object {
        const val KEY_RESERVATION_ID = "reservation_id"
        const val KEY_IS_TEST = "is_test"
        const val TEST_NOTIFICATION_ID = 9999
    }
}