package com.attendance.qr

import android.app.Application
import com.attendance.qr.data.AppContainer

class AttendanceApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
