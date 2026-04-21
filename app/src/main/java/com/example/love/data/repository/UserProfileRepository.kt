package com.example.love.data.repository

import com.example.love.data.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

private const val USERS_COLLECTION = "users"

class UserProfileRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    /**
     * Гарантирует, что документ пользователя существует.
     * Если профиля нет — создаст базовый (displayName берём из email до '@').
     */
    suspend fun ensureUserProfile(userId: String, email: String?): Result<UserProfile> = runCatching {
        val ref = firestore.collection(USERS_COLLECTION).document(userId)
        val snap = ref.get().await()
        if (snap.exists()) {
            return@runCatching snapToProfile(userId, snap.data, email)
        }

        val baseName = email?.substringBefore("@")?.takeIf { it.isNotBlank() } ?: ""
        val profile = UserProfile(
            userId = userId,
            email = email,
            displayName = baseName
        )
        ref.set(profileToMap(profile)).await()
        profile
    }

    suspend fun getUserProfile(userId: String, fallbackEmail: String?): Result<UserProfile?> = runCatching {
        val snap = firestore.collection(USERS_COLLECTION).document(userId).get().await()
        if (!snap.exists()) return@runCatching null
        snapToProfile(userId, snap.data, fallbackEmail)
    }

    suspend fun setUserProfile(profile: UserProfile): Result<Unit> = runCatching {
        val ref = firestore.collection(USERS_COLLECTION).document(profile.userId)
        ref.set(profileToMap(profile), com.google.firebase.firestore.SetOptions.merge()).await()
    }

    private fun snapToProfile(userId: String, data: Map<String, Any?>?, fallbackEmail: String?): UserProfile {
        val safe = data.orEmpty()
        val now = System.currentTimeMillis()
        return UserProfile(
            userId = userId,
            email = (safe["email"] as? String) ?: fallbackEmail,
            displayName = (safe["displayName"] as? String).orEmpty(),
            about = (safe["about"] as? String).orEmpty(),
            funFact = (safe["funFact"] as? String).orEmpty(),
            avatarEmoji = (safe["avatarEmoji"] as? String).orEmpty(),
            createdAt = (safe["createdAt"] as? Number)?.toLong() ?: now,
            updatedAt = (safe["updatedAt"] as? Number)?.toLong() ?: now
        )
    }

    private fun profileToMap(profile: UserProfile): Map<String, Any?> {
        val now = System.currentTimeMillis()
        return mapOf(
            "userId" to profile.userId,
            "email" to profile.email,
            "displayName" to profile.displayName,
            "about" to profile.about,
            "funFact" to profile.funFact,
            "avatarEmoji" to profile.avatarEmoji,
            "createdAt" to profile.createdAt,
            "updatedAt" to now
        )
    }
}

