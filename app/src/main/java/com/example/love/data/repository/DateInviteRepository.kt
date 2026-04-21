package com.example.love.data.repository

import com.example.love.data.model.DateInvite
import com.example.love.data.model.DateInviteStatus
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

private const val DATE_INVITES_COLLECTION = "dateInvites"

class DateInviteRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    suspend fun createInvite(invite: DateInvite): Result<String> = runCatching {
        val ref = firestore.collection(DATE_INVITES_COLLECTION).document()
        val now = System.currentTimeMillis()
        ref.set(
            mapOf(
                "id" to ref.id,
                "coupleId" to invite.coupleId,
                "createdByUserId" to invite.createdByUserId,
                "title" to invite.title,
                "dateText" to invite.dateText,
                "timeText" to invite.timeText,
                "moodText" to invite.moodText,
                "status" to invite.status.name,
                "createdAt" to invite.createdAt,
                "updatedAt" to now
            )
        ).await()
        ref.id
    }

    suspend fun getInvite(inviteId: String): Result<DateInvite?> = runCatching {
        val snap = firestore.collection(DATE_INVITES_COLLECTION).document(inviteId).get().await()
        if (!snap.exists()) return@runCatching null
        snapToInvite(snap.id, snap.data)
    }

    suspend fun getLatestInviteForCouple(coupleId: String): Result<DateInvite?> = runCatching {
        val q = firestore.collection(DATE_INVITES_COLLECTION)
            .whereEqualTo("coupleId", coupleId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(1)
            .get()
            .await()
        val doc = q.documents.firstOrNull() ?: return@runCatching null
        snapToInvite(doc.id, doc.data)
    }

    // НОВЫЙ МЕТОД — все свидания пары, отсортированные по дате создания (новые сверху)
    suspend fun getAllInvitesForCouple(coupleId: String): Result<List<DateInvite>> = runCatching {
        val q = firestore.collection(DATE_INVITES_COLLECTION)
            .whereEqualTo("coupleId", coupleId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .await()
        q.documents.mapNotNull { doc ->
            runCatching { snapToInvite(doc.id, doc.data) }.getOrNull()
        }
    }

    suspend fun setStatus(inviteId: String, status: DateInviteStatus): Result<Unit> = runCatching {
        firestore.collection(DATE_INVITES_COLLECTION)
            .document(inviteId)
            .set(
                mapOf(
                    "status" to status.name,
                    "updatedAt" to System.currentTimeMillis()
                ),
                com.google.firebase.firestore.SetOptions.merge()
            )
            .await()
    }

    private fun snapToInvite(id: String, data: Map<String, Any?>?): DateInvite {
        val safe = data.orEmpty()
        val status = runCatching {
            (safe["status"] as? String)?.let { DateInviteStatus.valueOf(it) }
        }.getOrNull() ?: DateInviteStatus.PENDING
        val now = System.currentTimeMillis()
        return DateInvite(
            id = id,
            coupleId = (safe["coupleId"] as? String).orEmpty(),
            createdByUserId = (safe["createdByUserId"] as? String).orEmpty(),
            title = (safe["title"] as? String).orEmpty(),
            dateText = (safe["dateText"] as? String).orEmpty(),
            timeText = (safe["timeText"] as? String).orEmpty(),
            moodText = (safe["moodText"] as? String).orEmpty(),
            status = status,
            createdAt = (safe["createdAt"] as? Number)?.toLong() ?: now,
            updatedAt = (safe["updatedAt"] as? Number)?.toLong() ?: now
        )
    }
}