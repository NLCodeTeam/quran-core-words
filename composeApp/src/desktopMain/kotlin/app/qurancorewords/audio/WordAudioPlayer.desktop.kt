package app.qurancorewords.audio

import java.io.ByteArrayInputStream
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip

actual fun createWordAudioPlayer(): WordAudioPlayer = DesktopWordAudioPlayer()

private class DesktopWordAudioPlayer : WordAudioPlayer {
    private var clip: Clip? = null

    override fun play(bytes: ByteArray, onError: () -> Unit) {
        stop()
        try {
            val stream = AudioSystem.getAudioInputStream(ByteArrayInputStream(bytes))
            clip = AudioSystem.getClip().apply {
                open(stream)
                start()
            }
        } catch (e: Exception) {
            onError()
        }
    }

    override fun stop() {
        clip?.let {
            runCatching {
                it.stop()
                it.close()
            }
        }
        clip = null
    }
}
