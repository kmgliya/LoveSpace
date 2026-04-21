package com.example.love.data.repository

import com.example.love.data.model.ChatMessage
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await

private const val CHATS_COLLECTION = "chats"

/**
 * Репозиторий для простого общего чата пары.
 *
 * Сообщения хранятся в коллекции:
 * chats/{coupleId}/messages/{messageId}
 */
class ChatRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
    ) {

    suspend fun sendMessage(message: ChatMessage): Result<Unit> = runCatching {
        require(message.coupleId.isNotBlank()) { "coupleId is required" }
        require(message.senderId.isNotBlank()) { "senderId is required" }
        require(message.text.isNotBlank()) { "text is required" }

        val now = if (message.createdAt == 0L) System.currentTimeMillis() else message.createdAt

        val docRef = firestore.collection(CHATS_COLLECTION)
            .document(message.coupleId)
            .collection("messages")
            .document()

        docRef.set(
            mapOf(
                "id" to docRef.id,
                "coupleId" to message.coupleId,
                "senderId" to message.senderId,
                "text" to message.text,
                "createdAt" to now
            )
        ).await()
    }

    /**
     * Простой «пуллинг» сообщений раз в несколько секунд.
     * Этого достаточно для MVP чата.
     */
    fun messagesFlow(coupleId: String): Flow<List<ChatMessage>> = flow {
        if (coupleId.isBlank()) {
            emit(emptyList())
            return@flow
        }

        var lastEmitted: List<ChatMessage>? = null

        while (true) {
            val snapshot = firestore.collection(CHATS_COLLECTION)
                .document(coupleId)
                .collection("messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .limit(200)
                .get()
                .await()

            val messages = snapshot.documents.mapNotNull { doc ->
                val text = doc.getString("text") ?: return@mapNotNull null
                val senderId = doc.getString("senderId") ?: ""
                val createdAt = doc.getLong("createdAt") ?: 0L
                ChatMessage(
                    id = doc.getString("id") ?: doc.id,
                    coupleId = coupleId,
                    senderId = senderId,
                    text = text,
                    createdAt = createdAt
                )
            }

            if (messages != lastEmitted) {
                lastEmitted = messages
                emit(messages)
            }

            delay(3000)
        }
    }
}

