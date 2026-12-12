package com.tasbihpro.app.core.di

import android.content.Context
import com.android.billingclient.api.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent

@Module @InstallIn(SingletonComponent::class)
object BillingModule {
    @Provides fun builder(@ApplicationContext context: Context): BillingClient.Builder =
        BillingClient.newBuilder(context).enableAutoServiceReconnection().enablePendingPurchases(
            PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
}
