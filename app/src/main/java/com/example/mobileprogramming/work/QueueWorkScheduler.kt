package com.example.mobileprogramming.work

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

class QueueWorkScheduler(context: Context) {

    private val workManager = WorkManager.getInstance(context)

    fun start() {
        val request = OneTimeWorkRequestBuilder<QueueProgressWorker>().build()
        workManager.enqueueUniqueWork(
            QueueProgressWorker.WORK_NAME,
            ExistingWorkPolicy.KEEP,
            request
        )
    }
}