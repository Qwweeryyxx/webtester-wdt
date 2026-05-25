package com.AkiQwer.postgetmen.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.AkiQwer.postgetmen.data.AppDatabase
import com.AkiQwer.postgetmen.network.HttpClient
import com.AkiQwer.postgetmen.util.NotificationHelper

class PingWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val targetId = inputData.getLong(KEY_TARGET_ID, -1L)
        if (targetId == -1L) return Result.success()

        val db = AppDatabase.get(applicationContext)
        val dao = db.pingTargetDao()
        val target = dao.getById(targetId) ?: return Result.success()
        if (!target.enabled) return Result.success()

        val result = HttpClient.execute(
            method = "GET",
            url = target.url,
            body = null,
            isJson = false
        )

        val now = System.currentTimeMillis()
        val statusText = if (result.success) {
            "OK ${result.statusCode}"
        } else {
            "FAIL ${result.statusCode ?: ""} ${result.errorMessage ?: ""}".trim()
        }

        dao.update(
            target.copy(
                lastStatus = statusText,
                lastCheckedAt = now,
                lastFailureAt = if (result.success) target.lastFailureAt else now
            )
        )

        if (!result.success) {
            NotificationHelper.showPingFailure(
                applicationContext,
                target.url,
                statusText
            )
        }

        return Result.success()
    }

    companion object {
        const val KEY_TARGET_ID = "target_id"
        fun workName(targetId: Long) = "ping_target_$targetId"
    }
}
