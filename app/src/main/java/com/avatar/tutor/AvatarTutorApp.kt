package com.avatar.tutor

import android.app.Application
import app.rive.RiveLog

class AvatarTutorApp : Application() {
    override fun onCreate() {
        super.onCreate()
        RiveLog.logger = RiveLog.LogcatLogger()
    }
}
