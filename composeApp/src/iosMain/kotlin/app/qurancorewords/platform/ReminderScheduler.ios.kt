package app.qurancorewords.platform

import platform.Foundation.NSDateComponents
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNUserNotificationCenter
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

private const val REMINDER_ID = "qcw_daily_reminder"

actual fun createReminderScheduler(): ReminderScheduler = IosReminderScheduler

private object IosReminderScheduler : ReminderScheduler {
    private val center = UNUserNotificationCenter.currentNotificationCenter()

    override suspend fun requestPermission(): Boolean = suspendCancellableCoroutine { continuation ->
        center.requestAuthorizationWithOptions(
            UNAuthorizationOptionAlert or UNAuthorizationOptionSound,
        ) { granted, _ ->
            continuation.resume(granted)
        }
    }

    override fun scheduleDaily(hour: Int, minute: Int) {
        val components = NSDateComponents().apply {
            this.hour = hour.toLong()
            this.minute = minute.toLong()
        }
        val content = UNMutableNotificationContent().apply {
            setTitle("Quran Core Words")
            setBody("Пора повторить слова")
            setSound(platform.UserNotifications.UNNotificationSound.defaultSound)
        }
        val request = UNNotificationRequest.requestWithIdentifier(
            identifier = REMINDER_ID,
            content = content,
            trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(
                components,
                repeats = true,
            ),
        )
        center.removePendingNotificationRequestsWithIdentifiers(listOf(REMINDER_ID))
        center.addNotificationRequest(request) { _ -> }
    }

    override fun cancel() {
        center.removePendingNotificationRequestsWithIdentifiers(listOf(REMINDER_ID))
    }
}
