package com.example.myapplication.data.quest

/**
 * Configuration for a reusable Daily Quest guided learning flow.
 */
data class DailyQuestConfig(
    val questId: String,
    val title: String,
    val description: String,
    val algorithmName: String,
    val topicId: String,
    val learningTopicId: String,
    val visualizerSubtopicId: String
)

/**
 * Catalog of supported Daily Quests.
 */
object DailyQuestCatalog {
    val binarySearch = DailyQuestConfig(
        questId = "quest_binary_search",
        title = "Find it. Faster.",
        description = "Master how Binary Search halves the search space on every comparison to locate targets in O(log n) time. Complete the lesson and step through the interactive visualization to finish today's quest.",
        algorithmName = "Binary Search",
        topicId = "binary_search",
        learningTopicId = "Binary Search",
        visualizerSubtopicId = "binary-search"
    )

    val bubbleSort = DailyQuestConfig(
        questId = "quest_bubble_sort",
        title = "Bubble to the Top.",
        description = "Understand how Bubble Sort repeatedly compares and swaps adjacent elements until the array is sorted. Complete the lesson and step through the interactive visualization to finish today's quest.",
        algorithmName = "Bubble Sort",
        topicId = "bubble_sort",
        learningTopicId = "Bubble Sort",
        visualizerSubtopicId = "bubble-sort"
    )

    val allQuests: List<DailyQuestConfig> = listOf(binarySearch, bubbleSort)

    fun getById(questId: String): DailyQuestConfig {
        return allQuests.firstOrNull { it.questId == questId } ?: binarySearch
    }

    /**
     * Returns the current local calendar date as "YYYY-MM-DD" using the device's default timezone.
     */
    fun currentLocalDateKey(timeZone: java.util.TimeZone = java.util.TimeZone.getDefault()): String {
        val cal = java.util.Calendar.getInstance(timeZone)
        val year = cal.get(java.util.Calendar.YEAR)
        val month = cal.get(java.util.Calendar.MONTH) + 1
        val day = cal.get(java.util.Calendar.DAY_OF_MONTH)
        return String.format(java.util.Locale.US, "%04d-%02d-%02d", year, month, day)
    }

    /**
     * Deterministically assigns one quest per local calendar date ("YYYY-MM-DD").
     * Same date always produces the same quest; consecutive dates rotate through allQuests.
     */
    fun getQuestForDate(
        dateKey: String,
        quests: List<DailyQuestConfig> = allQuests
    ): DailyQuestConfig {
        if (quests.isEmpty()) return binarySearch
        val epochDay = parseDateKeyToEpochDay(dateKey)
        val index = ((epochDay % quests.size) + quests.size) % quests.size
        return quests[index.toInt()]
    }

    /**
     * Converts "YYYY-MM-DD" to a timezone-independent Gregorian day number.
     */
    internal fun parseDateKeyToEpochDay(dateKey: String): Long {
        val parts = dateKey.split("-")
        if (parts.size != 3) return 0L
        val y = parts[0].toLongOrNull() ?: return 0L
        val m = parts[1].toLongOrNull() ?: return 0L
        val d = parts[2].toLongOrNull() ?: return 0L
        val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
        cal.clear()
        cal.set(y.toInt(), (m - 1).toInt(), d.toInt(), 0, 0, 0)
        return cal.timeInMillis / 86_400_000L
    }
}

