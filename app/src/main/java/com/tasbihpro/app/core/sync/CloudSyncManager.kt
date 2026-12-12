package com.tasbihpro.app.core.sync

import android.app.Activity
import androidx.credentials.*
import androidx.room.withTransaction
import com.google.android.libraries.identity.googleid.*
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.Source
import com.tasbihpro.app.core.di.Cloud
import com.tasbihpro.app.data.local.*
import com.tasbihpro.app.data.model.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

// Firestore uses bean conventions for boolean getters. Explicit field names keep the wire schema stable.
private fun DhikrEntity.dto(): Map<String, Any?> = mapOf("title" to title, "arabicText" to arabicText,
    "transliteration" to transliteration, "notes" to notes, "currentCount" to currentCount,
    "targetCount" to targetCount, "reminderInterval" to reminderInterval, "lapsCompleted" to lapsCompleted,
    "archived" to isArchived, "preset" to isPreset, "sortOrder" to sortOrder, "createdAt" to createdAt,
    "updatedAt" to updatedAt, "deleted" to isDeleted, "completedBoundary" to completedBoundary)
private fun com.google.firebase.firestore.DocumentSnapshot.item() = DhikrEntity(id, getString("title").orEmpty(),
    getString("arabicText"), getString("transliteration"), getString("notes"), getLong("currentCount")?.toInt() ?: 0,
    getLong("targetCount")?.toInt() ?: 0, getLong("reminderInterval")?.toInt() ?: 0, getLong("lapsCompleted")?.toInt() ?: 0,
    getBoolean("archived") == true, getBoolean("preset") == true, getLong("sortOrder")?.toInt() ?: 0,
    getLong("createdAt") ?: 0, getLong("updatedAt") ?: 0, getBoolean("deleted") == true, getBoolean("completedBoundary") == true)

@Singleton class CloudSyncManager @Inject constructor(private val service: Lazy<Cloud?>, private val db: AppDatabase,
    private val prefs: PreferencesRepository) {
    private val mutex = Mutex()
    val email get() = service.value?.auth?.currentUser?.email
    val connected get() = service.value?.auth?.currentUser != null
    suspend fun signIn(activity: Activity) {
        val cloud = requireNotNull(service.value) { "Add Firebase configuration to enable cloud sync." }
        val id = activity.resources.getIdentifier("default_web_client_id", "string", activity.packageName)
        require(id != 0) { "Configure the Google web client in Firebase." }
        val option = GetSignInWithGoogleOption.Builder(activity.getString(id)).build()
        val credential = CredentialManager.create(activity).getCredential(activity,
            GetCredentialRequest.Builder().addCredentialOption(option).build()).credential
        require(credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL)
        val token = GoogleIdTokenCredential.createFrom(credential.data).idToken
        cloud.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
    }
    suspend fun sync() = mutex.withLock {
        val cloud = requireNotNull(service.value)
        val user = requireNotNull(cloud.auth.currentUser)
        val root = cloud.store.collection("users").document(user.uid)
        val items = root.collection("dhikrs")
        val events = root.collection("logs")
        val remote = items.get(Source.SERVER).await().documents.associate { it.id to it.item() }
        val local = db.withTransaction {
            for (r in remote.values) {
                val d = db.dhikrs().get(r.id)
                // Prefer the server on timestamp ties so equal-millisecond edits converge.
                if (d == null || (r.updatedAt >= d.updatedAt && r != d)) db.dhikrs().put(r)
            }
            db.dhikrs().all()
        }
        for (d in local) {
            if (remote[d.id]?.updatedAt == d.updatedAt) continue
            val ref = items.document(d.id)
            val newer = cloud.store.runTransaction { tx ->
                val doc = tx.get(ref)
                if (doc.exists() && (doc.getLong("updatedAt") ?: 0) >= d.updatedAt) doc.item()
                else { tx.set(ref, d.dto()); null }
            }.await()
            if (newer != null) db.withTransaction {
                if ((db.dhikrs().get(d.id)?.updatedAt ?: -1) <= newer.updatedAt) db.dhikrs().put(newer)
            }
        }
        val docs = events.get(Source.SERVER).await().documents
        val ids = docs.mapTo(HashSet()) { it.id }
        db.withTransaction {
            for (doc in docs) {
                val log = doc.toObject(DhikrLogEntity::class.java)?.copy(id = doc.id) ?: continue
                if (db.dhikrs().get(log.dhikrId) != null) db.logs().insert(log)
            }
        }
        val uploadedParents = local.mapTo(HashSet()) { it.id }
        db.logs().all().filter { it.id !in ids && it.dhikrId in uploadedParents }.chunked(400).forEach { chunk ->
            val batch = cloud.store.batch()
            chunk.forEach { batch.set(events.document(it.id), it) }
            batch.commit().await()
        }
        prefs.set(Keys.synced, System.currentTimeMillis())
    }
}
