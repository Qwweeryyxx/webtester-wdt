package com.AkiQwer.postgetmen

import android.app.Application
import com.AkiQwer.postgetmen.util.NotificationHelper

class PostGetMenApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannels(this)
    }
}
