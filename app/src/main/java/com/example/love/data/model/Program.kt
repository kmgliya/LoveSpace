package com.example.love.data.model

/** Одно упражнение в программе развития. */
data class ProgramExercise(
    val title: String,
    val description: String
)

/** Программа перехода с одной стадии на следующую. */
data class DevelopmentProgram(
    val fromStage: RelationshipStage,
    val toStage: RelationshipStage,
    val exercises: List<ProgramExercise>
)
