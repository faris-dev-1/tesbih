package com.tasbihpro.app.core.sync

import android.content.Context
import androidx.work.*
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CancellationException

@EntryPoint @InstallIn(SingletonComponent::class)
interface SyncEntry { fun sync(): CloudSyncManager }
class SyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val cloud = EntryPointAccessors.fromApplication(applicationContext, SyncEntry::class.java).sync()
        return try {
            if (cloud.connected) cloud.sync()
            Result.success()
        } catch (e: CancellationException) { throw e }
        catch (e: Exception) { if (runAttemptCount < 5) Result.retry() else Result.failure() }
    }
}
