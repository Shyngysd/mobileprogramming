package com.example.mobileprogramming.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.mobileprogramming.AppContainer
import kotlinx.coroutines.delay

class QueueProgressWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        AppContainer.init(applicationContext)
        val repository = AppContainer.ticketRepository

        while (hasPeopleAhead(repository.getWaitingTickets())) {
            delay(STEP_MILLIS)
            val updated = moveQueueForward(repository.getWaitingTickets())
            updated.forEach { ticket ->
                repository.updateTicket(ticket)
                if (ticket.peopleAhead == 0) {
                    showYourTurnNotification(applicationContext, ticket)
                }
            }
        }
        return Result.success()
    }

    companion object {
        const val WORK_NAME = "queue_progress"
        private const val STEP_MILLIS = 20_000L
    }
}