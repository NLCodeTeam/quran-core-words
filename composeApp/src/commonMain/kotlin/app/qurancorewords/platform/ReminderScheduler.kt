package app.qurancorewords.platform

interface ReminderScheduler {
    suspend fun requestPermission(): Boolean
    fun scheduleDaily(hour: Int, minute: Int)
    fun cancel()
}

expect fun createReminderScheduler(): ReminderScheduler
