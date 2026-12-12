package com.tasbihpro.app.core.di

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val Context.store by preferencesDataStore("tasbih")
@Module @InstallIn(SingletonComponent::class)
object DataStoreModule {
    @Provides @Singleton fun store(@ApplicationContext context: Context) = context.store
}
