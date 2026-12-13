package com.example.buckshotandcrosses.ui.audio

import android.media.MediaPlayer
import androidx.annotation.RawRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.example.buckshotandcrosses.GameAudioEvent
import com.example.buckshotandcrosses.GameSoundEffect
import com.example.buckshotandcrosses.R

@Composable
fun BackgroundMusicPlayer(@RawRes rawResId: Int, volume: Float = 0.35f) {
    val context = LocalContext.current

    DisposableEffect(context, rawResId, volume) {
        val mediaPlayer = MediaPlayer.create(context, rawResId)
        mediaPlayer?.apply {
            isLooping = true
            setVolume(volume, volume)
            start()
        }

        onDispose {
            mediaPlayer?.release()
        }
    }
}

@Composable
fun GameSoundEffectPlayer(
    audioEvents: List<GameAudioEvent>,
    onEventConsumed: (Long) -> Unit,
) {
    val context = LocalContext.current
    val itemPickupSoundIds = remember {
        listOf(R.raw.item_1, R.raw.item_2, R.raw.item_3, R.raw.item_4)
    }
    val nextEvent = audioEvents.firstOrNull()

    LaunchedEffect(nextEvent?.id) {
        val event = nextEvent ?: return@LaunchedEffect
        val rawResId = when (event.effect) {
            GameSoundEffect.BLANK_SHOT -> R.raw.blank
            GameSoundEffect.LIVE_SHOT -> R.raw.live
            GameSoundEffect.CIGARETTE -> R.raw.cigarette
            GameSoundEffect.DEALER_TALK -> R.raw.dealer_talk
            GameSoundEffect.FLASHLIGHT -> R.raw.flashlight
            GameSoundEffect.ITEM_PICKUP -> itemPickupSoundIds.random()
            GameSoundEffect.JAMMER -> R.raw.jammer
            GameSoundEffect.LOAD_SHELL -> R.raw.load_shell
            GameSoundEffect.LOSE_HEALTH -> R.raw.lose_health
            GameSoundEffect.PUMP_SHOTGUN -> R.raw.pump_shotgun
            GameSoundEffect.ROUND_LIGHT -> R.raw.round_light
            GameSoundEffect.VODKA -> R.raw.vodka
        }

        MediaPlayer.create(context, rawResId)?.apply {
            setOnCompletionListener { player -> player.release() }
            start()
        }
        onEventConsumed(event.id)
    }
}


