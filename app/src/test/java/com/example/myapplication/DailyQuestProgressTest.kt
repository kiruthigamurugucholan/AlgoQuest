package com.example.myapplication

import com.example.myapplication.data.quest.DailyQuestCatalog
import com.example.myapplication.data.quest.DailyQuestProgress
import com.example.myapplication.data.quest.DailyQuestProgressManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyQuestProgressTest {

    @Test
    fun initialProgress_hasZeroCompletedSteps() {
        val progress = DailyQuestProgress()
        assertEquals(0, progress.completedCount)
        assertEquals(4, progress.totalSteps)
        assertEquals(0f, progress.progressFraction, 0.001f)
        assertFalse(progress.questCompleted)
    }

    @Test
    fun partialProgress_countsCompletedStepsAccurately() {
        val afterIntro = DailyQuestProgress(introViewed = true)
        assertEquals(1, afterIntro.completedCount)
        assertEquals(0.25f, afterIntro.progressFraction, 0.001f)

        val afterLearn = afterIntro.copy(learnCompleted = true)
        assertEquals(2, afterLearn.completedCount)
        assertEquals(0.50f, afterLearn.progressFraction, 0.001f)
        assertFalse(afterLearn.questCompleted)
    }

    @Test
    fun fullCompletion_requiresAllFourSteps() {
        val completed = DailyQuestProgress(
            introViewed = true,
            learnCompleted = true,
            visualizeCompleted = true,
            questCompleted = true
        )
        assertEquals(4, completed.completedCount)
        assertEquals(1.0f, completed.progressFraction, 0.001f)
        assertTrue(completed.questCompleted)
    }

    @Test
    fun visualizeWithoutLearn_doesNotCompleteQuest() {
        val onlyVisualize = DailyQuestProgress(
            introViewed = true,
            learnCompleted = false,
            visualizeCompleted = true,
            questCompleted = false
        )
        assertEquals(2, onlyVisualize.completedCount)
        assertFalse(onlyVisualize.questCompleted)
    }

    @Test
    fun catalog_containsBinarySearchAndBubbleSort() {
        val bs = DailyQuestCatalog.getById("quest_binary_search")
        assertEquals("Binary Search", bs.learningTopicId)
        assertEquals("binary-search", bs.visualizerSubtopicId)

        val bubble = DailyQuestCatalog.getById("quest_bubble_sort")
        assertEquals("Bubble Sort", bubble.learningTopicId)
        assertEquals("bubble-sort", bubble.visualizerSubtopicId)
    }

    @Test
    fun perQuestKeys_areIsolatedBetweenQuestsAndDates() {
        val bsDay1 = DailyQuestProgressManager.keyFor("2026-12-03", "quest_binary_search", "quest_completed")
        val bsDay3 = DailyQuestProgressManager.keyFor("2026-12-05", "quest_binary_search", "quest_completed")
        val bubbleDay1 = DailyQuestProgressManager.keyFor("2026-12-03", "quest_bubble_sort", "quest_completed")
        assertTrue(bsDay1 != bsDay3)
        assertTrue(bsDay1 != bubbleDay1)
        assertEquals("2026-12-03_quest_binary_search_quest_completed", bsDay1)
        assertEquals("2026-12-05_quest_binary_search_quest_completed", bsDay3)
    }

    @Test
    fun sameDate_alwaysReturnsSameQuest() {
        val q1 = DailyQuestCatalog.getQuestForDate("2026-12-03")
        val q2 = DailyQuestCatalog.getQuestForDate("2026-12-03")
        assertEquals(q1.questId, q2.questId)
    }

    @Test
    fun nextDate_returnsNextScheduledQuest() {
        val day1 = DailyQuestCatalog.getQuestForDate("2026-12-03")
        val day2 = DailyQuestCatalog.getQuestForDate("2026-12-04")
        assertTrue(day1.questId != day2.questId)
    }

    @Test
    fun monthAndYearBoundaries_advanceDeterministically() {
        val dec31 = DailyQuestCatalog.parseDateKeyToEpochDay("2026-12-31")
        val jan01 = DailyQuestCatalog.parseDateKeyToEpochDay("2027-01-01")
        assertEquals(1L, jan01 - dec31)

        val feb28 = DailyQuestCatalog.parseDateKeyToEpochDay("2026-02-28")
        val mar01 = DailyQuestCatalog.parseDateKeyToEpochDay("2026-03-01")
        assertEquals(1L, mar01 - feb28)
    }
}

