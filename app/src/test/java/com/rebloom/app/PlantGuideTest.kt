package com.rebloom.app

import com.rebloom.app.assistant.PlantGuide
import org.junit.Assert.*
import org.junit.Test

class PlantGuideTest {
    @Test
    fun cactusAdvice() {
        assertTrue(PlantGuide.answer("Как поливать КАКТУС?").contains("просохнуть"))
    }

    @Test
    fun leafSymptoms() {
        assertTrue(PlantGuide.answer("Почему желтеют листья?").contains("влажность"))
    }

    @Test
    fun pestsAdvice() {
        assertTrue(PlantGuide.answer("Паутинный клещ").contains("отделите"))
    }

    @Test
    fun lightingAdvice() {
        assertTrue(PlantGuide.answer("Как выбрать свет?").contains("освещением"))
    }

    @Test
    fun unknownQuestionIsNotInvented() {
        assertTrue(PlantGuide.answer("Как писать на Kotlin?").contains("нет точного ответа"))
    }
}
