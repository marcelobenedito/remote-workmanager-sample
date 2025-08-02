package com.github.marcelobenedito.downloader

import android.content.Context
import android.util.Log
import androidx.work.WorkerParameters
import androidx.work.multiprocess.RemoteCoroutineWorker

class DownloadSyncWorker(context: Context, workerParams: WorkerParameters) : RemoteCoroutineWorker(context,
    workerParams
) {
    companion object {
        const val TAG = "DownloadSyncWorker"
    }

    override suspend fun doRemoteWork(): Result {
        val processName = DownloaderApplication.getCurrentProcessName(applicationContext) ?: "UnknownProcess"

        try {
            Log.d(TAG, "[${processName}] Synchronizing downloads...")
            Log.i(TAG, "[${processName}] Synchronization finished in process: $processName.")
            return Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "[${processName}] Error during download synchronization in process: $processName", e)
            return Result.failure()
        }
    }
}