package com.example.pokecrysample.media

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

class SoundPlayerManager(
    context: Context,
    private val onBgmStateChanged: (Boolean) -> Unit
) {
    private val bgmPlayer: ExoPlayer = ExoPlayer.Builder(context).build().apply {
        repeatMode = Player.REPEAT_MODE_ONE
    }

    private val cryPlayer: ExoPlayer = ExoPlayer.Builder(context).build()

    fun playBgm(uriString: String) {
        bgmPlayer.setMediaItem(MediaItem.fromUri(uriString))
        bgmPlayer.prepare()
        bgmPlayer.play()
        onBgmStateChanged(true)
    }

    fun stopBgm() {
        bgmPlayer.stop()
        onBgmStateChanged(false)
    }

    fun playCry(cryUrl: String) {
        cryPlayer.setMediaItem(MediaItem.fromUri(cryUrl))
        cryPlayer.prepare()
        cryPlayer.play()
    }

    fun releaseAll() {
        bgmPlayer.release()
        cryPlayer.release()
    }
}
