package com.hardbasych.app.ui.haptics

import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Тактильный отклик API 33+ на базе VibrationEffect.Composition.
 */
@Singleton
class HapticFeedbackHelper @Inject constructor(
    @ApplicationContext context: Context
) {
    private val vibrator: Vibrator? = runCatching {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    }.getOrNull()

    fun click() {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        val effect = VibrationEffect.startComposition()
            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.55f)
            .compose()
        v.vibrate(effect)
    }

    fun tick() {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        val effect = VibrationEffect.startComposition()
            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.45f)
            .compose()
        v.vibrate(effect)
    }

    fun confirm() {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        val effect = VibrationEffect.startComposition()
            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_QUICK_RISE, 0.6f)
            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.85f, 35)
            .compose()
        v.vibrate(effect)
    }

    fun timerFinished() {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        val effect = VibrationEffect.startComposition()
            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_THUD, 0.9f)
            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_THUD, 1.0f, 140)
            .compose()
        v.vibrate(effect)
    }

    fun newPr() {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        val effect = VibrationEffect.startComposition()
            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_QUICK_RISE, 0.75f)
            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.95f, 45)
            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_THUD, 1.0f, 90)
            .compose()
        v.vibrate(effect)
    }
}
