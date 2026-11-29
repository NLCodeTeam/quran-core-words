package app.qurancorewords.audio

import android.media.MediaPlayer
import app.qurancorewords.AndroidContextHolder
import java.io.File

actual fun createWordAudioPlayer(): WordAudioPlayer = AndroidWordAudioPlayer()

private class AndroidWordAudioPlayer : WordAudioPlayer {
    private var player: MediaPlayer? = null

    override fun play(bytes: ByteArray, onError: () -> Unit) {
        stop()
        try {
            val file = File(AndroidContextHolder.appContext.cacheDir, "qcw_word.wav")
            file.writeBytes(bytes)
            player = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                setOnErrorListener { _, _, _ ->
                    stop()
                    onError()
                    true
                }
                setOnCompletionListener { stop() }
                prepare()
                start()
            }
        } catch (e: Exception) {
            onError()
        }
    }

    override fun stop() {
        player?.let {
            runCatching { it.stop() }
            it.release()
        }
        player = null
    }
}
