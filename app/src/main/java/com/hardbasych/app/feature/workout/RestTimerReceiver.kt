package com.hardbasych.app.feature.workout

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class RestTimerReceiver : BroadcastReceiver() {

    @Inject
    lateinit var restTimerManager: RestTimerManager

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_REST_TIMER_FINISHED) {
            restTimerManager.onAlarmFired()
        }
    }

    companion object {
        const val ACTION_REST_TIMER_FINISHED = "com.hardbasych.app.ACTION_REST_TIMER_FINISHED"
    }
}
