package com.example.love.data.repository

import com.example.love.data.model.RelationshipStage
import org.junit.Assert.assertEquals
import org.junit.Test

class TestRepositoryTest {

    @Test
    fun calculateStage_majorityOfA_isSpark() {
        val answers = mapOf(
            1 to 0, // SPARK
            2 to 0, // SPARK
            3 to 1  // LANDING
        )
        assertEquals(
            RelationshipStage.SPARK,
            TestRepository.calculateStage(answers)
        )
    }

    @Test
    fun calculateStage_majorityOfB_isLanding() {
        val answers = mapOf(
            1 to 1, // LANDING
            2 to 1, // LANDING
            3 to 0  // SPARK
        )
        assertEquals(
            RelationshipStage.LANDING,
            TestRepository.calculateStage(answers)
        )
    }

    @Test
    fun calculateStage_majorityOfC_isTurbulence() {
        val answers = mapOf(
            1 to 2, // TURBULENCE
            2 to 2, // TURBULENCE
            3 to 1  // LANDING
        )
        assertEquals(
            RelationshipStage.TURBULENCE,
            TestRepository.calculateStage(answers)
        )
    }

    @Test
    fun calculateStageFromBothPartners_combinedMajorityRespected() {
        // У первого большинство SPARK, у второго большинство HARMONY.
        // В сумме смотрим кто победит по очкам.
        val p1 = mapOf(
            1 to 0, // SPARK
            2 to 0, // SPARK
            3 to 1  // LANDING
        )
        val p2 = mapOf(
            1 to 4, // HARMONY
            2 to 4, // HARMONY
            3 to 4  // HARMONY
        )
        assertEquals(
            RelationshipStage.HARMONY,
            TestRepository.calculateStageFromBothPartners(p1, p2)
        )
    }

    @Test
    fun getQuestions_returns15Questions() {
        assertEquals(15, TestRepository.getQuestions().size)
    }
}