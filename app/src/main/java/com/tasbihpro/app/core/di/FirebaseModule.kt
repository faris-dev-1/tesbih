package com.tasbihpro.app.core.di

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

class Cloud(val auth: FirebaseAuth, val store: FirebaseFirestore)
@Module @InstallIn(SingletonComponent::class)
object FirebaseModule {
    @Provides @Singleton fun cloud(@ApplicationContext context: Context): Lazy<Cloud?> = lazy {
        FirebaseApp.initializeApp(context)?.let { app ->
            val store = FirebaseFirestore.getInstance(app)
            store.firestoreSettings = FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build()).build()
            Cloud(FirebaseAuth.getInstance(app), store)
        }
    }
}
