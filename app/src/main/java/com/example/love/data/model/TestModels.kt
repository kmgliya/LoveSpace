package com.example.love.data.model

data class Question(
    val id: Int,
    val text: String,
    val category: QuestionCategory
)

enum class QuestionCategory {
    TRUST,
    COMMUNICATION,
    CONFLICT,
    INTIMACY
}

data class TestAnswerOption(
    val text: String,
    val scores: Map<RelationshipStage, Int>
)

data class TestQuestion(
    val id: Int,
    val text: String,
    val options: List<TestAnswerOption>
)