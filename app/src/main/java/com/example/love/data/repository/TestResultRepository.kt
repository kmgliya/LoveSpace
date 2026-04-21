package com.example.love.data.repository

import com.example.love.data.model.UserTestResult
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await

private const val TEST_RESULTS_COLLECTION = "testResults"

class TestResultRepository(private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()) {

    suspend fun saveTestResult(result: UserTestResult): Result<Unit> = runCatching {
        firestore.collection(TEST_RESULTS_COLLECTION)
            .document(result.userId)
            .set(
                mapOf(
                    "userId" to result.userId,
                    "coupleId" to result.coupleId,
                    "answers" to result.answers.mapKeys { it.key.toString() },
                    "completedAt" to result.completedAt
                )
            )
            .await()
    }

    suspend fun getTestResult(userId: String): Result<UserTestResult?> = runCatching {
        val doc = firestore.collection(TEST_RESULTS_COLLECTION).document(userId).get().await()
        if (!doc.exists()) return@runCatching null

        @Suppress("UNCHECKED_CAST")
        val rawAnswers = doc.get("answers") as? Map<String, Any> ?: emptyMap()

        val answersMap = rawAnswers
            .mapKeys { it.key.toIntOrNull() ?: 0 }
            .mapValues { (_, value) -> (value as? Number)?.toInt() ?: 0 }

        UserTestResult(
            userId = doc.getString("userId") ?: "",
            coupleId = doc.getString("coupleId") ?: "",
            answers = answersMap,
            completedAt = (doc.get("completedAt") as? Number)?.toLong() ?: 0L
        )
    }

    suspend fun getPartnerTestResult(coupleId: String, partner1Id: String, partner2Id: String?, currentUserId: String): Result<UserTestResult?> = runCatching {
        val partnerId = if (currentUserId == partner1Id) partner2Id else partner1Id
        if (partnerId == null) return@runCatching null
        getTestResult(partnerId).getOrNull()
    }

    fun partnerResultFlow(coupleId: String, partnerId: String): Flow<UserTestResult?> = flow {
        var last: UserTestResult? = null
        while (true) {
            val result = getTestResult(partnerId).getOrNull()
            if (result != last) {
                last = result
                emit(result)
            }
            kotlinx.coroutines.delay(3000)
        }
    }
}