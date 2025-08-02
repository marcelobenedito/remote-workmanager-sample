package com.github.marcelobenedito.downloader

import android.app.ActivityManager
import android.app.Application
import android.app.Application.ACTIVITY_SERVICE
import android.content.ComponentName
import android.content.Context
import android.os.Process
import android.util.Log
import androidx.work.Configuration
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.multiprocess.RemoteListenableWorker.ARGUMENT_CLASS_NAME
import androidx.work.multiprocess.RemoteListenableWorker.ARGUMENT_PACKAGE_NAME
import androidx.work.multiprocess.RemoteWorkManager
import androidx.work.multiprocess.RemoteWorkerService

class DownloaderApplication {

    companion object {
        private const val TAG = "DownloaderApplication"

        fun onCreate(context: Context) {
            Log.i(TAG, "onCreate")
            val packageName = "com.github.marcelobenedito.remoteworkersample"
            val componentName = ComponentName(packageName, DownloadRemoteWorkerService::class.java.name)
            val data: Data
            val workRequest: OneTimeWorkRequest
            val processName: String? = getCurrentProcessName(context)
            Log.d(TAG, "processName: $processName")

            if (processName == "com.github.marcelobenedito.remoteworkersample") {
                Log.d(TAG, "Main process")

                data = Data.Builder()
                    .putString(ARGUMENT_PACKAGE_NAME, componentName.packageName)
                    .putString(ARGUMENT_CLASS_NAME, componentName.className)
                    .build()

                workRequest = OneTimeWorkRequestBuilder<DownloadWorker>()
                    .setInputData(data)
                    .build()
                RemoteWorkManager.getInstance(context)
                    .enqueueUniqueWork(
                        componentName.className,
                        ExistingWorkPolicy.REPLACE,
                        workRequest
                    )
            } else if (processName == "com.github.marcelobenedito.remoteworkersample:downloader") {
                Log.d(TAG, "[$processName] Downloader process triggered")

                data = Data.Builder()
                    .putString(ARGUMENT_PACKAGE_NAME, componentName.packageName)
                    .putString(ARGUMENT_CLASS_NAME, componentName.className)
                    .build()

                workRequest = OneTimeWorkRequestBuilder<DownloadSyncWorker>()
                    .setInputData(data)
                    .build()

                RemoteWorkManager.getInstance(context)
                    .enqueueUniqueWork(
                        DownloadSyncWorker::class.java.name,
                        ExistingWorkPolicy.KEEP,
                        workRequest
                    )
            }
        }

        fun getCurrentProcessName(context: Context): String? {
            val am = context.getSystemService(ACTIVITY_SERVICE) as ActivityManager
            for (processInfo in am.runningAppProcesses) {
                if (processInfo.pid == Process.myPid()) {
                    return processInfo.processName
                }
            }
            return null
        }
    }
}