package app.qurancorewords.audio

import kotlinx.cinterop.ExperimentalForeignApi
import okio.FileSystem
import okio.Path.Companion.toPath
import platform.AVFAudio.AVAudioPlayer
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL

actual fun createWordAudioPlayer(): WordAudioPlayer = IosWordAudioPlayer()

@OptIn(ExperimentalForeignApi::class)
private class IosWordAudioPlayer : WordAudioPlayer {
    private var player: AVAudioPlayer? = null
    private val fileSystem = FileSystem.SYSTEM
    private val tempPath = (NSTemporaryDirectory() + "qcw_word.wav").toPath()

    override fun play(bytes: ByteArray, onError: () -> Unit) {
        stop()
        try {
            fileSystem.write(tempPath) { write(bytes) }
            val url = NSURL.fileURLWithPath(tempPath.toString())
            val audioPlayer = AVAudioPlayer(contentsOfURL = url, error = null)
            if (audioPlayer == null) {
                onError()
            } else {
                player = audioPlayer
                audioPlayer.play()
            }
        } catch (e: Throwable) {
            onError()
        }
    }

    override fun stop() {
        player?.stop()
        player = null
    }
}
