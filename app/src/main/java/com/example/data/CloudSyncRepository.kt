package com.example.data

import android.content.Context
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CloudSyncRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireSignedInUid(expectedUserId: String): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("Kamu harus masuk dengan Google terlebih dahulu.")
        check(uid == expectedUserId) { "Sesi akun berubah, silakan muat ulang." }
        return uid
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> {
        val path = "users/$userId"
        return db.collection("users").document(userId)
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) null
                else snapshot.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(firestoreError ?: error, OperationType.GET, path)
                }
                throw error
            }
    }

    suspend fun ensureUserProfileInitialized(
        userId: String,
        displayName: String,
        email: String,
        defaultTheme: AppScreenTheme,
        seedProfile: UserProfile? = null
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            requireSignedInUid(userId)
            val docRef = db.collection("users").document(userId)
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val safeName = displayName.trim().ifBlank { "Ketua Shakilla" }.take(80)
                val safeEmail = email.trim().take(120)
                val seed = seedProfile ?: UserProfile()
                val payload = mapOf(
                    "userId" to userId,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "bioNickname" to seed.bioNickname.trim().ifBlank { safeName }.take(80),
                    "bioSchool" to seed.bioSchool.trim().take(120),
                    "bioHobbies" to seed.bioHobbies.trim().take(240),
                    "bioFavoriteColors" to seed.bioFavoriteColors.trim().take(120),
                    "bioDevice" to seed.bioDevice.trim().take(120),
                    "bioFoodDrink" to seed.bioFoodDrink.trim().take(200),
                    "bioMotto" to seed.bioMotto.trim().take(240),
                    "screenTheme" to defaultTheme.name,
                    "brioRgbIndex" to seed.brioRgbIndex.coerceIn(0L, 10L),
                    "droneModeIndex" to seed.droneModeIndex.coerceIn(0L, 10L),
                    "loveCounter" to seed.loveCounter.coerceIn(0L, 1_000_000L),
                    "masteredSurahs" to seed.masteredSurahs.distinct().sorted().take(30),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateBiodata(
        userId: String,
        bioNickname: String,
        bioSchool: String,
        bioHobbies: String,
        bioFavoriteColors: String,
        bioDevice: String,
        bioFoodDrink: String,
        bioMotto: String
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            requireSignedInUid(userId)
            val payload = mapOf(
                "bioNickname" to bioNickname.trim().ifBlank { "Ketua Shakilla" }.take(80),
                "bioSchool" to bioSchool.trim().take(120),
                "bioHobbies" to bioHobbies.trim().take(240),
                "bioFavoriteColors" to bioFavoriteColors.trim().take(120),
                "bioDevice" to bioDevice.trim().take(120),
                "bioFoodDrink" to bioFoodDrink.trim().take(200),
                "bioMotto" to bioMotto.trim().take(240),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(userId).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateScreenTheme(userId: String, theme: AppScreenTheme): Result<Unit> {
        val path = "users/$userId"
        return try {
            requireSignedInUid(userId)
            db.collection("users").document(userId).update(
                mapOf(
                    "screenTheme" to theme.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateBrioRgb(userId: String, index: Int): Result<Unit> {
        val path = "users/$userId"
        return try {
            requireSignedInUid(userId)
            val clamped = index.coerceIn(0, 10).toLong()
            db.collection("users").document(userId).update(
                mapOf(
                    "brioRgbIndex" to clamped,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateDroneMode(userId: String, index: Int): Result<Unit> {
        val path = "users/$userId"
        return try {
            requireSignedInUid(userId)
            val clamped = index.coerceIn(0, 10).toLong()
            db.collection("users").document(userId).update(
                mapOf(
                    "droneModeIndex" to clamped,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun incrementLoveCounter(userId: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            requireSignedInUid(userId)
            db.collection("users").document(userId).update(
                mapOf(
                    "loveCounter" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateMasteredSurahs(userId: String, surahs: List<Long>): Result<Unit> {
        val path = "users/$userId"
        return try {
            requireSignedInUid(userId)
            val cleaned = surahs.distinct().sorted().take(30)
            db.collection("users").document(userId).update(
                mapOf(
                    "masteredSurahs" to cleaned,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeFriends(userId: String): Flow<List<CloudFriend>> {
        val path = "users/$userId/friends"
        return db.collection("users").document(userId)
            .collection("friends")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    CloudFriend::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                }
                throw error
            }
    }

    suspend fun addFriend(
        userId: String,
        name: String,
        emoji: String,
        roleTag: String,
        note: String
    ): Result<Unit> {
        var docPath = "users/$userId/friends"
        return try {
            requireSignedInUid(userId)
            val safeName = name.trim()
            require(safeName.isNotEmpty()) { "Nama teman wajib diisi ya!" }
            val safeEmoji = emoji.trim().ifBlank { "🌸" }.take(24)
            val docRef = db.collection("users").document(userId).collection("friends").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to userId,
                "name" to safeName.take(60),
                "emoji" to safeEmoji,
                "roleTag" to roleTag.trim().take(60),
                "note" to note.trim().take(200),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateFriend(
        userId: String,
        friendId: String,
        name: String,
        emoji: String,
        roleTag: String,
        note: String
    ): Result<Unit> {
        val docPath = "users/$userId/friends/$friendId"
        return try {
            requireSignedInUid(userId)
            require(friendId.isNotBlank()) { "ID teman tidak valid." }
            val safeName = name.trim()
            require(safeName.isNotEmpty()) { "Nama teman wajib diisi ya!" }
            val safeEmoji = emoji.trim().ifBlank { "🌸" }.take(24)
            db.collection("users").document(userId)
                .collection("friends").document(friendId)
                .update(
                    mapOf(
                        "name" to safeName.take(60),
                        "emoji" to safeEmoji,
                        "roleTag" to roleTag.trim().take(60),
                        "note" to note.trim().take(200),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteFriend(userId: String, friendId: String): Result<Unit> {
        val docPath = "users/$userId/friends/$friendId"
        return try {
            requireSignedInUid(userId)
            require(friendId.isNotBlank()) { "ID teman tidak valid." }
            db.collection("users").document(userId)
                .collection("friends").document(friendId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeDroneChats(userId: String): Flow<List<DroneChatMessage>> {
        val path = "users/$userId/droneChats"
        return db.collection("users").document(userId)
            .collection("droneChats")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    DroneChatMessage::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                }
                throw error
            }
    }

    suspend fun saveDroneChatMessage(
        userId: String,
        sender: String,
        text: String,
        droneMode: String
    ): Result<Unit> {
        var docPath = "users/$userId/droneChats"
        return try {
            requireSignedInUid(userId)
            val safeSender = if (sender == "drone") "drone" else "user"
            val safeText = text.trim().take(4000)
            require(safeText.isNotEmpty()) { "Pesan tidak boleh kosong." }
            val docRef = db.collection("users").document(userId).collection("droneChats").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to userId,
                "sender" to safeSender,
                "text" to safeText,
                "droneMode" to droneMode.trim().take(60),
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun clearDroneChats(userId: String): Result<Unit> {
        val path = "users/$userId/droneChats"
        return try {
            requireSignedInUid(userId)
            val snap = db.collection("users").document(userId).collection("droneChats").get().await()
            if (!snap.isEmpty) {
                val batch = db.batch()
                snap.documents.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveProfileToCloud(
        userId: String,
        profile: UserProfile,
        theme: AppScreenTheme
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            requireSignedInUid(userId)
            val docRef = db.collection("users").document(userId)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                return ensureUserProfileInitialized(
                    userId = userId,
                    displayName = profile.displayName,
                    email = profile.email,
                    defaultTheme = theme,
                    seedProfile = profile
                )
            }
            val payload = mapOf(
                "displayName" to profile.displayName.trim().ifBlank { "Ketua Shakilla" }.take(80),
                "email" to profile.email.trim().take(120),
                "bioNickname" to profile.bioNickname.trim().ifBlank { "Ketua Shakilla" }.take(80),
                "bioSchool" to profile.bioSchool.trim().take(120),
                "bioHobbies" to profile.bioHobbies.trim().take(240),
                "bioFavoriteColors" to profile.bioFavoriteColors.trim().take(120),
                "bioDevice" to profile.bioDevice.trim().take(120),
                "bioFoodDrink" to profile.bioFoodDrink.trim().take(200),
                "bioMotto" to profile.bioMotto.trim().take(240),
                "screenTheme" to theme.name,
                "brioRgbIndex" to profile.brioRgbIndex.coerceIn(0L, 10L),
                "droneModeIndex" to profile.droneModeIndex.coerceIn(0L, 10L),
                "loveCounter" to profile.loveCounter.coerceIn(0L, 1_000_000L),
                "masteredSurahs" to profile.masteredSurahs.distinct().sorted().take(30),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun fetchProfileFromCloud(userId: String): Result<UserProfile?> {
        val path = "users/$userId"
        return try {
            requireSignedInUid(userId)
            val snap = db.collection("users").document(userId).get().await()
            val profile = if (snap.exists()) {
                snap.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            } else {
                null
            }
            Result.success(profile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }
}
