package app.qurancorewords.audio

interface WordAudioPlayer {
    /** Останавливает предыдущее воспроизведение и начинает новое. */
    fun play(bytes: ByteArray, onError: () -> Unit)

    fun stop()
}

expect fun createWordAudioPlayer(): WordAudioPlayer
