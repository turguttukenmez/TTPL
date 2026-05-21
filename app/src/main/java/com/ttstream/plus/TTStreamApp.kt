package com.ttstream.plus

import android.app.Application
import com.ttstream.plus.data.repository.VodRepositoryImpl
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class TTStreamApp : Application() {

    @Inject
    lateinit var vodRepository: VodRepositoryImpl

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()

        applicationScope.launch {
            vodRepository.loadAllContent()
        }
    }
}
