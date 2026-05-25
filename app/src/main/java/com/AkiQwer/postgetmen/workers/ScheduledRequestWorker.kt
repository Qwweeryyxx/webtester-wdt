package com.AkiQwer.postgetmen.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.AkiQwer.postgetmen.data.AppDatabase
import com.AkiQwer.postgetmen.data.RequestEntity
import com.AkiQwer.postgetmen.network.HttpClient
import com.AkiQwer.postgetmen.util.NotificationHelper

class ScheduledRequestWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val sourceId = inputData.getLong(KEY_SOURCE_ID, -1L)
        if (sourceId == -1L) return Result.success()

        val db = AppDatabase.get(applicationContext)
        val dao = db.requestDao()
        val source = dao.getById(sourceId) ?: return Result.success()

        val result = HttpClient.execute(
            method = source.method,
            url = source.url,
            body = source.body,
            isJson = source.isJson
        )

        val preview = result.responseBody?.take(800)
        dao.insert(
            RequestEntity(
                method = source.method,
                url = source.url,
                body = source.body,
                isJson = source.isJson,
                statusCode = result.statusCode,
                responsePreview = preview,
                durationMs = result.durationMs,
                timestamp = System.currentTimeMillis(),
                scheduledIntervalSec = null
            )
        )

        NotificationHelper.showScheduledRequestResult(
            applicationContext,
            url = source.url,
            method = source.method,
            statusCode = result.statusCode,
            ok = result.success
        )

        return Result.success()
    }

    companion object {
        const val KEY_SOURCE_ID = "source_id"
        fun workName(sourceId: Long) = "scheduled_request_$sourceId"
    }
}
