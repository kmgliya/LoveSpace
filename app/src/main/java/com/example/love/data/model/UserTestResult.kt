package com.example.love.data.model

data class UserTestResult(
    val userId: String,
    val coupleId: String,
    val answers: Map<Int, Int>,
    val completedAt: Long = System.currentTimeMillis()
)

sealed class TestStatus {
    data object NotStarted : TestStatus()
    data class WaitingPartner(val myCompleted: Boolean) : TestStatus()
    data class BothCompleted(
        val myAnswers: Map<Int, Int>,
        val partnerAnswers: Map<Int, Int>,
        val stage: RelationshipStage
    ) : TestStatus()
}