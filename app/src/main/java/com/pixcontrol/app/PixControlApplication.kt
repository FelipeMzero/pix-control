package com.pixcontrol.app

import android.app.Application
import com.pixcontrol.app.data.local.AppDatabase

class PixControlApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
}
