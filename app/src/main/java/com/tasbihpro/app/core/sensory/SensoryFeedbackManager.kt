package com.tasbihpro.app.core.sensory

import android.content.Context
import android.media.*
import android.os.*
import com.tasbihpro.app.R
import com.tasbihpro.app.data.model.UserPreferences
import com.tasbihpro.app.data.repository.Feedback
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton class SensoryFeedbackManager @Inject constructor(@ApplicationContext context: Context) {
    private val pool = SoundPool.Builder().setMaxStreams(4).setAudioAttributes(AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build()
    private val samples = listOf(R.raw.bead_wood, R.raw.soft_click, R.raw.water_drop, R.raw.bell_chime).map { pool.load(context, it, 1) }
    private val streams = ArrayDeque<Int>()
    @Suppress("DEPRECATION")
    private val vibrator = if (Build.VERSION.SDK_INT >= 31) context.getSystemService(VibratorManager::class.java).defaultVibrator
        else context.getSystemService(Vibrator::class.java)
    fun mute() { streams.forEach(pool::stop); streams.clear() }
    fun play(tier: Feedback, prefs: UserPreferences) {
        if (!prefs.silent && tier in prefs.sounds) {
            val sample = when (tier) {
                Feedback.Tap -> prefs.tapTone.coerceIn(0, 2)
                Feedback.Milestone -> 2
                Feedback.Target -> 3
            }
            if (streams.size == 4) streams.removeFirst()
            streams.addLast(pool.play(samples[sample], .65f, .65f, 1, 0, 1f))
        }
        if (tier !in prefs.pulses || (prefs.silent && !prefs.subtle)) return
        val effect = when {
            prefs.silent -> VibrationEffect.createOneShot(12, 35)
            tier == Feedback.Target -> VibrationEffect.createWaveform(longArrayOf(0, 45, 65, 60), intArrayOf(0, 120, 0, 160), -1)
            tier == Feedback.Milestone -> VibrationEffect.createOneShot(40, 110)
            else -> VibrationEffect.createOneShot(15, 60)
        }
        vibrator.vibrate(effect)
    }
}
