package com.github.marcelobenedito.downloader

import android.content.Context
import android.util.Log
import androidx.work.WorkerParameters
import androidx.work.multiprocess.RemoteCoroutineWorker
import kotlinx.coroutines.delay

class DownloadWorker(context: Context,
                     parameters: WorkerParameters
) : RemoteCoroutineWorker(context, parameters) {
    companion object {
        const val TAG = "DownloadWorker"
    }

    override suspend fun doRemoteWork(): Result {
        val processName = DownloaderApplication.getCurrentProcessName(applicationContext) ?: "UnknownProcess"

        try {
            Log.d(TAG, "[${processName}] downloading...")
            delay(5000)
            Log.i(TAG, "[${processName}] Download finished in process: $processName.")
            return Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "[${processName}] Error during download in process: $processName", e)
            return Result.failure()
        }
    }
}