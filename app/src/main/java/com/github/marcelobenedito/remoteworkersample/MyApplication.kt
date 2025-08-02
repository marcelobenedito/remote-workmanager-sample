package com.github.marcelobenedito.remoteworkersample

import android.app.ActivityManager
import android.app.Application
import android.os.Process
import android.util.Log
import androidx.work.Configuration
import androidx.work.WorkManager
import com.github.marcelobenedito.downloader.DownloaderApplication


class MyApplication : Application(), Configuration.Provider {
    companion object {
        private const val TAG = "MyApplication"
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setMinimumLoggingLevel(Log.VERBOSE)
            .setDefaultProcessName("com.github.marcelobenedito.remoteworkersample:app")
            .build()

    override fun onCreate() {
        super.onCreate()

        Log.i(TAG, "onCreate")

        val processName: String? = getCurrentProcessName()
        Log.d(TAG, "processName: $processName")

        if (processName == packageName) {
            // Main process - initialize WorkManager normally
            WorkManager.initialize(this, workManagerConfiguration)
        }

        DownloaderApplication.onCreate(this)
    }

    private fun getCurrentProcessName(): String? {
        val am = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        for (processInfo in am.runningAppProcesses) {
            if (processInfo.pid == Process.myPid()) {
                return processInfo.processName
            }
        }
        return null
    }
}