package com.hardbasych.app

import android.app.Application
import com.hardbasych.app.domain.repository.ExerciseRepository
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class HardbasychApp : Application() {

    @Inject
    lateinit var exerciseRepository: ExerciseRepository

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            exerciseRepository.ensureSeeded()
        }
    }
}
