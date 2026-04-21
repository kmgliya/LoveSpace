package com.example.love.data.model

/**
 * Пара: двое пользователей, связанных инвайт-кодом.
 * partner1Id — тот, кто создал пару и сгенерировал код.
 * partner2Id — тот, кто присоединился по коду (может быть null, пока второй не принял).
 */
data class Couple(
    val id: String,
    val inviteCode: String,
    val partner1Id: String,
    val partner2Id: String? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    /** Пара полная, когда оба партнёра присоединились. */
    fun isComplete(): Boolean = partner2Id != null
}
