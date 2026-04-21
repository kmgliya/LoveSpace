package com.example.love.data.repository

import com.example.love.data.di.AppLogger
import com.example.love.data.model.Couple
import com.example.love.data.model.RelationshipStage
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import kotlinx.coroutines.tasks.await

private const val COUPLES_COLLECTION = "couples"
private const val INVITE_CODE_LENGTH = 6
private const val INVITE_CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

class CoupleRepository(private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()) {

    /** Генерирует уникальный инвайт-код (6 символов, без похожих букв/цифр). */
    private fun generateInviteCode(): String {
        return (1..INVITE_CODE_LENGTH).map { INVITE_CODE_CHARS.random() }.joinToString("")
    }

    /**
     * Создаёт пару от имени текущего пользователя и возвращает инвайт-код.
     * Ключ документа = inviteCode, чтобы второй пользователь мог быстро найти пару по коду.
     */
    suspend fun createCouple(partner1Uid: String): Result<Couple> {
        val result = runCatching {
            val inviteCode = generateInviteCode()
            val couple = Couple(
                id = inviteCode,
                inviteCode = inviteCode,
                partner1Id = partner1Uid,
                partner2Id = null
            )
            firestore.collection(COUPLES_COLLECTION)
                .document(inviteCode)
                .set(
                    mapOf(
                        "inviteCode" to couple.inviteCode,
                        "partner1Id" to couple.partner1Id,
                        "partner2Id" to couple.partner2Id,
                        "createdAt" to couple.createdAt
                    )
                )
                .await()
            couple
        }
        result.onSuccess { AppLogger.logCreateCoupleSuccess() }
        result.onFailure { AppLogger.logCreateCoupleError(it.message) }
        return result
    }

    /** Получить пару по инвайт-коду. */
    suspend fun getCoupleByInviteCode(inviteCode: String): Result<Couple?> = runCatching {
        val doc = firestore.collection(COUPLES_COLLECTION)
            .document(inviteCode.uppercase())
            .get()
            .await()
        doc.toObject(CoupleDocument::class.java)?.toCouple(doc.id)
    }

    /** Привязать второго пользователя к паре по инвайт-коду. */
    suspend fun joinCouple(inviteCode: String, partner2Uid: String): Result<Couple> {
        val result = runCatching {
            val code = inviteCode.uppercase().trim()
            val ref = firestore.collection(COUPLES_COLLECTION).document(code)
            firestore.runTransaction { transaction ->
                val snap = transaction.get(ref)
                if (!snap.exists()) throw IllegalStateException("Invite code not found")
                val partner2 = snap.getString("partner2Id")
                if (!partner2.isNullOrEmpty()) throw IllegalStateException("Couple already has two partners")
                transaction.update(ref, "partner2Id", partner2Uid)
            }.await()
            getCoupleByInviteCode(code).getOrThrow()!!
        }
        result.onSuccess { AppLogger.logJoinCoupleSuccess() }
        result.onFailure { AppLogger.logJoinCoupleError(it.message) }
        return result
    }

    /** Получить пару, в которой участвует пользователь (по его UID). */
    suspend fun getCoupleByUserId(uid: String): Result<Couple?> = runCatching {
        val snapshot = firestore.collection(COUPLES_COLLECTION)
            .whereEqualTo("partner1Id", uid)
            .get()
            .await()
        val doc = snapshot.documents.firstOrNull()
        if (doc != null) return@runCatching doc.toObject(CoupleDocument::class.java)?.toCouple(doc.id)

        val snapshot2 = firestore.collection(COUPLES_COLLECTION)
            .whereEqualTo("partner2Id", uid)
            .get()
            .await()
        val doc2 = snapshot2.documents.firstOrNull()
        doc2?.toObject(CoupleDocument::class.java)?.toCouple(doc2.id)
    }

    /** Сохранить стадию отношений пары в Firestore (couples/{id}). */
    suspend fun saveCoupleStage(coupleId: String, stage: RelationshipStage): Result<Unit> = runCatching {
        firestore.collection(COUPLES_COLLECTION)
            .document(coupleId)
            .update(
                mapOf(
                    "stage" to stage.name,
                    "stageUpdatedAt" to System.currentTimeMillis()
                )
            )
            .await()
    }

    /** Отметить активность пары (для пульса), серверным временем. */
    suspend fun touchCoupleActivity(coupleId: String): Result<Unit> = runCatching {
        firestore.collection(COUPLES_COLLECTION)
            .document(coupleId)
            .update(
                mapOf(
                    "lastActivityDate" to FieldValue.serverTimestamp()
                )
            )
            .await()
    }

    private data class CoupleDocument(
        val inviteCode: String = "",
        val partner1Id: String = "",
        val partner2Id: String? = null,
        val createdAt: Long = 0L,
        // поля ниже нужны, чтобы Firestore CustomClassMapper не ругался
        val stage: String? = null,
        val stageUpdatedAt: Long? = null,
        val lastActivityDate: Any? = null
    ) {
        fun toCouple(id: String) = Couple(
            id = id,
            inviteCode = inviteCode,
            partner1Id = partner1Id,
            partner2Id = partner2Id,
            createdAt = createdAt
        )
    }
}
