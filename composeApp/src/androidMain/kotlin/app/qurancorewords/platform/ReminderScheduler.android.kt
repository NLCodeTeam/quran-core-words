package app.qurancorewords.platform

import android.Manifest
import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import app.qurancorewords.AndroidContextHolder
import app.qurancorewords.MainActivity
import app.qurancorewords.data.db.createAppDatabase
import java.util.Calendar
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

private const val WORK_NAME = "qcw_daily_reminder"
private const val CHANNEL_ID = "study_reminders"

object AndroidNotificationPermissionBridge {
    var requester: (() -> Unit)? = null
    private var callback: ((Boolean) -> Unit)? = null

    fun request(callback: (Boolean) -> Unit) {
        this.callback = callback
        requester?.invoke() ?: callback(false)
    }

    fun complete(granted: Boolean) {
        callback?.invoke(granted)
        callback = null
    }
}

class QcwApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AndroidContextHolder.appContext = applicationContext
    }
}

actual fun createReminderScheduler(): ReminderScheduler = AndroidReminderScheduler

private object AndroidReminderScheduler : ReminderScheduler {
    override suspend fun requestPermission(): Boolean {
        val context = AndroidContextHolder.appContext
        if (Build.VERSION.SDK_INT < 33 || context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            return NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
        return suspendCancellableCoroutine { continuation ->
            AndroidNotificationPermissionBridge.request { granted ->
                continuation.resume(granted && NotificationManagerCompat.from(context).areNotificationsEnabled())
            }
        }
    }

    override fun scheduleDaily(hour: Int, minute: Int) {
        val delay = initialDelay(hour, minute)
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(AndroidContextHolder.appContext)
            .enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, request)
    }

    override fun cancel() {
        WorkManager.getInstance(AndroidContextHolder.appContext).cancelUniqueWork(WORK_NAME)
    }

    private fun initialDelay(hour: Int, minute: Int): Long {
        val now = Calendar.getInstance()
        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (before(now)) add(Calendar.DAY_OF_YEAR, 1)
        }
        return (next.timeInMillis - now.timeInMillis).coerceAtLeast(1000)
    }
}

class ReminderWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        AndroidContextHolder.appContext = applicationContext
        val database = createAppDatabase()
        val due = try {
            database.wordDao().dueCount(System.currentTimeMillis())
        } finally {
            database.close()
        }
        showNotification(due)
        Result.success()
    }

    private fun showNotification(due: Int) {
        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "Напоминания об обучении", NotificationManager.IMPORTANCE_DEFAULT),
        )
        val intent = Intent(applicationContext, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val text = if (due > 0) "Слов к повторению: $due" else "Пора повторить слова"
        val notification = android.app.Notification.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(app.qurancorewords.R.mipmap.ic_launcher)
            .setContentTitle("Quran Core Words")
            .setContentText(text)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        try {
            manager.notify(1001, notification)
        } catch (_: SecurityException) {
        }
    }
}
