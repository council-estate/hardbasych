package com.hardbasych.app.feature.workout

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.hardbasych.app.ui.haptics.HapticFeedbackHelper
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.ceil

data class RestTimerState(
    val isRunning: Boolean = false,
    val remainingSec: Int = 0,
    val totalSec: Int = 90,
    val defaultRestSec: Int = 90
)

/**
 * Глобальный менеджер таймера отдыха:
 * - опирается на реальное системное время (endTimeMillis), поэтому не «замирает» при сворачивании/блокировке;
 * - живёт как Singleton, не сбрасывается при выходе с экрана тренировки;
 * - дублирует окончание через AlarmManager (setAndAllowWhileIdle) -> RestTimerReceiver,
 *   чтобы двойная вибрация срабатывала даже в фоне или с выключенным экраном.
 */
@Singleton
class RestTimerManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val haptics: HapticFeedbackHelper
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _state = MutableStateFlow(RestTimerState())
    val state: StateFlow<RestTimerState> = _state.asStateFlow()

    private var tickerJob: Job? = null
    @Volatile
    private var endTimeMillis: Long = 0L
    private val finishedNotified = AtomicBoolean(false)

    fun start(seconds: Int = _state.value.defaultRestSec) {
        val targetSec = seconds.coerceIn(15, 600)
        val now = System.currentTimeMillis()
        endTimeMillis = now + targetSec * 1000L
        finishedNotified.set(false)

        _state.update {
            it.copy(
                isRunning = true,
                remainingSec = targetSec,
                totalSec = targetSec
            )
        }

        scheduleBackgroundAlarm(endTimeMillis)
        startTickerLoop()
    }

    fun adjust(deltaSec: Int) {
        if (!_state.value.isRunning) return
        val now = System.currentTimeMillis()
        val currentRemaining = computeRemainingSec(now)
        val newRemaining = (currentRemaining + deltaSec).coerceIn(5, 600)
        endTimeMillis = now + newRemaining * 1000L
        finishedNotified.set(false)

        _state.update { current ->
            val newTotal = maxOf(current.totalSec, newRemaining)
            val newDefault = (current.defaultRestSec + deltaSec).coerceIn(15, 600)
            current.copy(
                remainingSec = newRemaining,
                totalSec = newTotal,
                defaultRestSec = newDefault
            )
        }

        scheduleBackgroundAlarm(endTimeMillis)
    }

    fun skip() {
        tickerJob?.cancel()
        tickerJob = null
        endTimeMillis = 0L
        finishedNotified.set(true)
        cancelBackgroundAlarm()
        _state.update { it.copy(isRunning = false, remainingSec = 0) }
    }

    fun onAlarmFired() {
        if (finishedNotified.compareAndSet(false, true)) {
            tickerJob?.cancel()
            tickerJob = null
            endTimeMillis = 0L
            _state.update { it.copy(isRunning = false, remainingSec = 0) }
            haptics.timerFinished()
        }
    }

    private fun startTickerLoop() {
        tickerJob?.cancel()
        tickerJob = scope.launch {
            while (_state.value.isRunning) {
                val remaining = computeRemainingSec(System.currentTimeMillis())
                if (remaining <= 0) {
                    if (finishedNotified.compareAndSet(false, true)) {
                        cancelBackgroundAlarm()
                        endTimeMillis = 0L
                        _state.update { it.copy(isRunning = false, remainingSec = 0) }
                        haptics.timerFinished()
                    }
                    break
                } else {
                    _state.update { it.copy(remainingSec = remaining) }
                    delay(250L)
                }
            }
        }
    }

    private fun computeRemainingSec(nowMillis: Long): Int {
        val diffMs = endTimeMillis - nowMillis
        if (diffMs <= 0L) return 0
        return ceil(diffMs / 1000.0).toInt()
    }

    private fun createAlarmPendingIntent(): PendingIntent {
        val intent = Intent(context, RestTimerReceiver::class.java).apply {
            action = RestTimerReceiver.ACTION_REST_TIMER_FINISHED
        }
        return PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun scheduleBackgroundAlarm(triggerAtMillis: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        runCatching {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                createAlarmPendingIntent()
            )
        }
    }

    private fun cancelBackgroundAlarm() {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        runCatching {
            alarmManager.cancel(createAlarmPendingIntent())
        }
    }

    companion object {
        private const val ALARM_REQUEST_CODE = 7301
    }
}
