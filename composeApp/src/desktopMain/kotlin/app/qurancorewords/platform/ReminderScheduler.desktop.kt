package app.qurancorewords.platform

actual fun createReminderScheduler(): ReminderScheduler = object : ReminderScheduler {
    override suspend fun requestPermission(): Boolean = false
    override fun scheduleDaily(hour: Int, minute: Int) = Unit
    override fun cancel() = Unit
}
