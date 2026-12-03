package com.yariration

import android.app.Application
import com.yariration.data.local.AppDatabase

/**
 * Application class برای مقداردهی اولیه دیتابیس
 */
class YariRationApp : Application() {
    
    companion object {
        lateinit var database: AppDatabase
            private set
    }
    
    override fun onCreate() {
        super.onCreate()
        
        // مقداردهی اولیه دیتابیس
        database = AppDatabase.getInstance(this)
    }
}
