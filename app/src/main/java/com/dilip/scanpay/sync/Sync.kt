package com.dilip.scanpay.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.dilip.scanpay.data.TransactionDao
import com.dilip.scanpay.data.TransactionEntity
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import java.io.IOException
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

interface BackendApi {
    @Throws(IOException::class)
    suspend fun upload(transactions: List<TransactionEntity>)
}

/** Stand-in for a Retrofit service. */
class FakeBackendApi @Inject constructor() : BackendApi {
    override suspend fun upload(transactions: List<TransactionEntity>) {
        delay(300)
    }
}

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val dao: TransactionDao,
    private val api: BackendApi,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val pending = dao.pendingSync()
        if (pending.isEmpty()) return Result.success()
        return try {
            api.upload(pending)
            dao.markSynced(pending.map { it.id })
            Result.success()
        } catch (e: IOException) {
            Result.retry()
        }
    }
}

@Singleton
class SyncScheduler @Inject constructor(@ApplicationContext private val context: Context) {
    fun schedule() {
        val request = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(context)
            .enqueueUniqueWork("sync_transactions", ExistingWorkPolicy.APPEND_OR_REPLACE, request)
    }
}
