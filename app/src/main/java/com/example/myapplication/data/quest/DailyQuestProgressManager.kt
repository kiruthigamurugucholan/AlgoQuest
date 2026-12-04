package com.example.myapplication.data.quest

import android.content.Context
import android.content.SharedPreferences

/**
 * Represents the user's progress through a 4-step Daily Quest.
 */
data class DailyQuestProgress(
    val introViewed: Boolean = false,
    val learnCompleted: Boolean = false,
    val visualizeCompleted: Boolean = false,
    val questCompleted: Boolean = false
) {
    val completedCount: Int
        get() = listOf(introViewed, learnCompleted, visualizeCompleted, questCompleted).count { it }

    val totalSteps: Int
        get() = 4

    val progressFraction: Float
        get() = completedCount.toFloat() / totalSteps.toFloat()
}

/**
 * Represents a completed Daily Quest entry in history.
 */
data class DailyQuestHistoryEntry(
    val dateKey: String,
    val questId: String,
    val isCompleted: Boolean
)

/**
 * Persists Daily Quest guided learning progress per (dateKey, questId) and maintains
 * completed quest history in SharedPreferences.
 */
class DailyQuestProgressManager(
    context: Context,
    private val dateProvider: () -> String = { DailyQuestCatalog.currentLocalDateKey() }
) {

    private val prefs: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    init {
        migrateExistingProgressIfNeeded()
    }

    private fun migrateExistingProgressIfNeeded() {
        val today = dateProvider()
        val editor = prefs.edit()
        var changed = false

        // 1. Migrate legacy global keys (v1) to quest_binary_search under today's date if not already migrated
        if (!prefs.getBoolean(KEY_LEGACY_MIGRATED, false)) {
            val bsId = DailyQuestCatalog.binarySearch.questId
            val hasLegacy = prefs.contains(LEGACY_KEY_INTRO_VIEWED) ||
                prefs.contains(LEGACY_KEY_LEARN_COMPLETED) ||
                prefs.contains(LEGACY_KEY_VISUALIZE_COMPLETED) ||
                prefs.contains(LEGACY_KEY_QUEST_COMPLETED)
            if (hasLegacy) {
                val intro = prefs.getBoolean(LEGACY_KEY_INTRO_VIEWED, false)
                val learn = prefs.getBoolean(LEGACY_KEY_LEARN_COMPLETED, false)
                val vis = prefs.getBoolean(LEGACY_KEY_VISUALIZE_COMPLETED, false)
                val done = prefs.getBoolean(LEGACY_KEY_QUEST_COMPLETED, false)
                editor.putBoolean(keyFor(today, bsId, SUFFIX_INTRO_VIEWED), intro)
                editor.putBoolean(keyFor(today, bsId, SUFFIX_LEARN_COMPLETED), learn)
                editor.putBoolean(keyFor(today, bsId, SUFFIX_VISUALIZE_COMPLETED), vis)
                editor.putBoolean(keyFor(today, bsId, SUFFIX_QUEST_COMPLETED), done)
                if (done) {
                    addHistoryEntryToEditor(editor, today, bsId)
                }
            }
            editor.putBoolean(KEY_LEGACY_MIGRATED, true)
            changed = true
        }

        // 2. Migrate v2 per-quest keys (without date) to date-keyed storage
        if (!prefs.getBoolean(KEY_DATE_MIGRATED, false)) {
            DailyQuestCatalog.allQuests.forEach { quest ->
                val qId = quest.questId
                val oldIntroKey = "${qId}_$SUFFIX_INTRO_VIEWED"
                val oldLearnKey = "${qId}_$SUFFIX_LEARN_COMPLETED"
                val oldVisKey = "${qId}_$SUFFIX_VISUALIZE_COMPLETED"
                val oldDoneKey = "${qId}_$SUFFIX_QUEST_COMPLETED"
                val hasOld = prefs.contains(oldIntroKey) || prefs.contains(oldLearnKey) ||
                    prefs.contains(oldVisKey) || prefs.contains(oldDoneKey)
                if (hasOld) {
                    val intro = prefs.getBoolean(oldIntroKey, false)
                    val learn = prefs.getBoolean(oldLearnKey, false)
                    val vis = prefs.getBoolean(oldVisKey, false)
                    val done = prefs.getBoolean(oldDoneKey, false)
                    if (!prefs.contains(keyFor(today, qId, SUFFIX_INTRO_VIEWED))) {
                        editor.putBoolean(keyFor(today, qId, SUFFIX_INTRO_VIEWED), intro)
                    }
                    if (!prefs.contains(keyFor(today, qId, SUFFIX_LEARN_COMPLETED))) {
                        editor.putBoolean(keyFor(today, qId, SUFFIX_LEARN_COMPLETED), learn)
                    }
                    if (!prefs.contains(keyFor(today, qId, SUFFIX_VISUALIZE_COMPLETED))) {
                        editor.putBoolean(keyFor(today, qId, SUFFIX_VISUALIZE_COMPLETED), vis)
                    }
                    if (!prefs.contains(keyFor(today, qId, SUFFIX_QUEST_COMPLETED))) {
                        editor.putBoolean(keyFor(today, qId, SUFFIX_QUEST_COMPLETED), done)
                    }
                    if (done) {
                        addHistoryEntryToEditor(editor, today, qId)
                    }
                }
            }
            editor.putBoolean(KEY_DATE_MIGRATED, true)
            changed = true
        }

        if (changed) {
            editor.apply()
        }
    }

    fun getTodaysQuest(): DailyQuestConfig {
        return DailyQuestCatalog.getQuestForDate(dateProvider())
    }

    fun getProgress(
        questId: String = getTodaysQuest().questId,
        dateKey: String = dateProvider()
    ): DailyQuestProgress {
        return DailyQuestProgress(
            introViewed = prefs.getBoolean(keyFor(dateKey, questId, SUFFIX_INTRO_VIEWED), false),
            learnCompleted = prefs.getBoolean(keyFor(dateKey, questId, SUFFIX_LEARN_COMPLETED), false),
            visualizeCompleted = prefs.getBoolean(keyFor(dateKey, questId, SUFFIX_VISUALIZE_COMPLETED), false),
            questCompleted = prefs.getBoolean(keyFor(dateKey, questId, SUFFIX_QUEST_COMPLETED), false)
        )
    }

    fun markIntroViewed(
        questId: String = getTodaysQuest().questId,
        dateKey: String = dateProvider()
    ): DailyQuestProgress {
        prefs.edit().putBoolean(keyFor(dateKey, questId, SUFFIX_INTRO_VIEWED), true).apply()
        return getProgress(questId, dateKey)
    }

    fun markLearnCompleted(
        questId: String = getTodaysQuest().questId,
        dateKey: String = dateProvider()
    ): DailyQuestProgress {
        prefs.edit()
            .putBoolean(keyFor(dateKey, questId, SUFFIX_INTRO_VIEWED), true)
            .putBoolean(keyFor(dateKey, questId, SUFFIX_LEARN_COMPLETED), true)
            .apply()
        return getProgress(questId, dateKey)
    }

    fun markVisualizeCompleted(
        questId: String = getTodaysQuest().questId,
        dateKey: String = dateProvider()
    ): DailyQuestProgress {
        val current = getProgress(questId, dateKey)
        val allDone = current.learnCompleted
        val editor = prefs.edit()
            .putBoolean(keyFor(dateKey, questId, SUFFIX_INTRO_VIEWED), true)
            .putBoolean(keyFor(dateKey, questId, SUFFIX_VISUALIZE_COMPLETED), true)
            .putBoolean(keyFor(dateKey, questId, SUFFIX_QUEST_COMPLETED), allDone)

        if (allDone) {
            addHistoryEntryToEditor(editor, dateKey, questId)
        }
        editor.apply()
        return getProgress(questId, dateKey)
    }

    fun getHistory(): List<DailyQuestHistoryEntry> {
        val rawSet = prefs.getStringSet(KEY_QUEST_HISTORY, emptySet()) ?: emptySet()
        return rawSet.mapNotNull { entry ->
            val parts = entry.split("|")
            if (parts.size >= 3) {
                val dateKey = parts[0]
                val questId = parts[1]
                // Ensure history only displays the quest actually assigned to that date
                if (DailyQuestCatalog.getQuestForDate(dateKey).questId == questId) {
                    DailyQuestHistoryEntry(
                        dateKey = dateKey,
                        questId = questId,
                        isCompleted = parts[2].toBooleanStrictOrNull() ?: true
                    )
                } else null
            } else null
        }.sortedByDescending { it.dateKey }
    }

    private fun addHistoryEntryToEditor(
        editor: SharedPreferences.Editor,
        dateKey: String,
        questId: String
    ) {
        val existing = prefs.getStringSet(KEY_QUEST_HISTORY, emptySet())?.toMutableSet() ?: mutableSetOf()
        existing.add("$dateKey|$questId|true")
        editor.putStringSet(KEY_QUEST_HISTORY, existing)
    }

    companion object {
        private const val PREFS_NAME = "algoquest_daily_quest_prefs"
        private const val KEY_LEGACY_MIGRATED = "legacy_binary_search_migrated"
        private const val KEY_DATE_MIGRATED = "date_based_quest_migrated"
        private const val KEY_QUEST_HISTORY = "daily_quest_history"

        private const val LEGACY_KEY_INTRO_VIEWED = "intro_viewed"
        private const val LEGACY_KEY_LEARN_COMPLETED = "learn_completed"
        private const val LEGACY_KEY_VISUALIZE_COMPLETED = "visualize_completed"
        private const val LEGACY_KEY_QUEST_COMPLETED = "quest_completed"

        private const val SUFFIX_INTRO_VIEWED = "intro_viewed"
        private const val SUFFIX_LEARN_COMPLETED = "learn_completed"
        private const val SUFFIX_VISUALIZE_COMPLETED = "visualize_completed"
        private const val SUFFIX_QUEST_COMPLETED = "quest_completed"

        internal fun keyFor(dateKey: String, questId: String, suffix: String): String =
            "${dateKey}_${questId}_$suffix"
    }
}
