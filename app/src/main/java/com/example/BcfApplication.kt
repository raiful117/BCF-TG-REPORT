package com.example

import android.app.Application
import com.example.data.local.AppDatabase
import com.example.data.remote.DefaultTelegramGateway
import com.example.data.repository.BcfRepository

class BcfApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val repository: BcfRepository by lazy {
        BcfRepository(
            sessionDao = database.sessionDao(),
            reportRunDao = database.reportRunDao(),
            gateway = DefaultTelegramGateway()
        )
    }
}
