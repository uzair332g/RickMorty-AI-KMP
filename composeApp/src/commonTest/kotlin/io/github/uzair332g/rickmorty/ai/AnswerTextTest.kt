package io.github.uzair332g.rickmorty.ai

import kotlin.test.Test
import kotlin.test.assertEquals

class AnswerTextTest {

    @Test
    fun removesBoldMarksAndIds() {
        assertEquals("Adjudicator Rick is dead.", "**Adjudicator Rick** (ID 8) is dead.".toAnswerText())
        assertEquals("Rick and Morty.", "Rick (id: 1) and Morty (character ID 2).".toAnswerText())
        assertEquals("Both Ricks are dead.", "Both Ricks (IDs 8, 12) are dead.".toAnswerText())
    }

    @Test
    fun keepsOtherBrackets() {
        for (text in listOf("Earth (C-137)", "Pilot (S01E01)", "Rick (dead)", "He appears twice (2 episodes).")) {
            assertEquals(text, text.toAnswerText())
        }
    }
}
