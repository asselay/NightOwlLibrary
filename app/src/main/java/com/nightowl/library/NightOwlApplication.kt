package com.nightowl.library

import android.app.Application
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import com.nightowl.library.di.AppContainer
import com.nightowl.library.notifications.NotificationHelper

class NightOwlApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.createChannel(this)
    }
}

fun CreationExtras.nightOwlApplication(): NightOwlApplication =
    checkNotNull(this[APPLICATION_KEY]) as NightOwlApplication