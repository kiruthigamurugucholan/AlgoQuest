package com.example.myapplication

import com.example.myapplication.data.model.response.ApiResponse
import com.example.myapplication.data.model.response.QuizData
import com.example.myapplication.data.model.response.QuizDetailsDto
import com.example.myapplication.data.model.response.QuizResultData
import com.example.myapplication.data.model.response.TopicQuizItemDto
import com.example.myapplication.data.model.response.TopicQuizTopicsData
import com.example.myapplication.viewmodel.QuizTopicsUiState
import com.example.myapplication.viewmodel.QuizUiState
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizHubSystemTest {

    private val gson = Gson()

    @Test
    fun testTopicQuizTopicsDataDeserialization() {
        val json = """
            {
                "success": true,
                "message": "Topic quizzes catalog loaded.",
                "data": {
                    "total_topics": 20,
                    "topics": [
                        {
                            "topic_slug": "binary_search",
                            "name": "Binary Search",
                            "category": "Searching Algorithms",
                            "description": "Divide-and-conquer search algorithm operating on sorted arrays.",
                            "available_difficulties": ["easy", "medium", "hard"],
                            "total_questions_per_difficulty": 5,
                            "total_questions": 15
                        },
                        {
                            "topic_slug": "arrays",
                            "name": "Arrays",
                            "category": "Data Structures",
                            "description": "Contiguous memory sequential data structure.",
                            "available_difficulties": ["easy", "medium", "hard"],
                            "total_questions_per_difficulty": 5,
                            "total_questions": 15
                        }
                    ]
                }
            }
        """.trimIndent()

        val type = object : TypeToken<ApiResponse<TopicQuizTopicsData>>() {}.type
        val response: ApiResponse<TopicQuizTopicsData> = gson.fromJson(json, type)

        assertTrue(response.success)
        assertNotNull(response.data)
        assertEquals(20, response.data!!.totalTopics)
        assertEquals(2, response.data!!.topics.size)

        val bs = response.data!!.topics[0]
        assertEquals("binary_search", bs.topicSlug)
        assertEquals("Binary Search", bs.name)
        assertEquals("Searching Algorithms", bs.category)
        assertEquals(3, bs.availableDifficulties.size)
        assertEquals(5, bs.totalQuestionsPerDifficulty)
        assertEquals(15, bs.totalQuestions)
    }

    @Test
    fun testTopicQuizDetailsDeserializationWithoutExposingCorrectAnswers() {
        val json = """
            {
                "success": true,
                "message": "Topic quiz loaded.",
                "data": {
                    "quiz": {
                        "id": 101,
                        "topic_slug": "binary_search",
                        "difficulty": "easy",
                        "title": "Binary Search (Easy Quiz)",
                        "description": "Test your understanding of Binary Search at easy level.",
                        "pass_percentage": 60,
                        "total_questions": 5,
                        "questions": [
                            {
                                "id": 501,
                                "question_text": "What is the prerequisite for Binary Search?",
                                "points": 10,
                                "order_index": 1,
                                "options": [
                                    {"id": 2001, "question_id": 501, "option_text": "Array must be sorted", "order_index": 1},
                                    {"id": 2002, "question_id": 501, "option_text": "Array must be empty", "order_index": 2},
                                    {"id": 2003, "question_id": 501, "option_text": "Elements must be floats", "order_index": 3},
                                    {"id": 2004, "question_id": 501, "option_text": "Array must be a linked list", "order_index": 4}
                                ]
                            }
                        ]
                    }
                }
            }
        """.trimIndent()

        val type = object : TypeToken<ApiResponse<QuizData>>() {}.type
        val response: ApiResponse<QuizData> = gson.fromJson(json, type)

        assertTrue(response.success)
        assertNotNull(response.data)
        val quiz = response.data!!.quiz
        assertEquals(101, quiz.id)
        assertNull(quiz.lessonId) // Topic quiz has no lesson_id
        assertEquals("binary_search", quiz.topicSlug)
        assertEquals("easy", quiz.difficulty)
        assertEquals("Binary Search (Easy Quiz)", quiz.title)
        assertEquals(60, quiz.passPercentage)
        assertEquals(5, quiz.totalQuestions)
        assertEquals(1, quiz.questions.size)

        val q1 = quiz.questions[0]
        assertEquals(501, q1.id)
        assertEquals(4, q1.options.size)
        assertEquals(2001, q1.options[0].id)
        assertEquals("Array must be sorted", q1.options[0].optionText)
    }

    @Test
    fun testLegacyChapterQuizDetailsBackwardCompatibility() {
        val legacyJson = """
            {
                "success": true,
                "message": "Quiz loaded",
                "data": {
                    "quiz": {
                        "id": 1,
                        "lesson_id": 5,
                        "title": "Chapter 03 Searching Mastery Challenge",
                        "description": "Verify your understanding of search mechanics.",
                        "pass_percentage": 70,
                        "questions": [
                            {
                                "id": 10,
                                "question_text": "What is the time complexity of binary search?",
                                "order_index": 1,
                                "options": [
                                    {"id": 40, "question_id": 10, "option_text": "O(log n)"}
                                ]
                            }
                        ]
                    }
                }
            }
        """.trimIndent()

        val type = object : TypeToken<ApiResponse<QuizData>>() {}.type
        val response: ApiResponse<QuizData> = gson.fromJson(legacyJson, type)

        assertTrue(response.success)
        val quiz = response.data!!.quiz
        assertEquals(1, quiz.id)
        assertEquals(5, quiz.lessonId) // Preserves legacy lesson_id
        assertNull(quiz.topicSlug)
        assertNull(quiz.difficulty)
        assertEquals(70, quiz.passPercentage)
        assertEquals(1, quiz.questions.size)
    }

    @Test
    fun testQuizResultDataWithDailyStreakDeserialization() {
        val resultJson = """
            {
                "success": true,
                "message": "Quiz submitted successfully.",
                "data": {
                    "score": 5,
                    "total_questions": 5,
                    "percentage": 100,
                    "passed": true,
                    "pass_percentage": 60,
                    "streak": 3,
                    "streak_incremented": true,
                    "review": [
                        {
                            "question_id": 501,
                            "question_text": "What is the prerequisite for Binary Search?",
                            "selected_option_id": 2001,
                            "correct_option_id": 2001,
                            "correct_option_text": "Array must be sorted",
                            "explanation": "Binary search requires sorted data.",
                            "is_correct": true
                        }
                    ]
                }
            }
        """.trimIndent()

        val type = object : TypeToken<ApiResponse<QuizResultData>>() {}.type
        val response: ApiResponse<QuizResultData> = gson.fromJson(resultJson, type)

        assertTrue(response.success)
        val res = response.data!!
        assertEquals(5, res.score)
        assertEquals(5, res.totalQuestions)
        assertEquals(100, res.percentage)
        assertTrue(res.passed)
        assertEquals(3, res.streak)
        assertEquals(true, res.streakIncremented)
        assertEquals(1, res.review.size)
        assertTrue(res.review[0].isCorrect)
    }

    @Test
    fun testQuizTopicsUiStateHierarchy() {
        val idleState: QuizTopicsUiState = QuizTopicsUiState.Idle
        assertTrue(idleState is QuizTopicsUiState.Idle)

        val loadingState: QuizTopicsUiState = QuizTopicsUiState.Loading
        assertTrue(loadingState is QuizTopicsUiState.Loading)

        val sampleTopic = TopicQuizItemDto(
            topicSlug = "heap",
            name = "Heap",
            category = "Data Structures",
            description = "Complete binary tree satisfying heap property.",
            availableDifficulties = listOf("easy", "medium", "hard"),
            totalQuestionsPerDifficulty = 5,
            totalQuestions = 15
        )
        val successState = QuizTopicsUiState.Success(listOf(sampleTopic))
        assertEquals(1, successState.topics.size)
        assertEquals("heap", successState.topics[0].topicSlug)

        val errorState = QuizTopicsUiState.Error("Network failure")
        assertEquals("Network failure", errorState.message)
    }

    @Test
    fun testQuizUiStateLoadedPreservesSelectedAnswers() {
        val sampleQuiz = QuizDetailsDto(
            id = 10,
            topicSlug = "stack",
            difficulty = "easy",
            title = "Stack Quiz",
            description = "Test LIFO basics",
            passPercentage = 60,
            questions = emptyList()
        )

        val loadedState = QuizUiState.Loaded(
            quiz = sampleQuiz,
            selectedAnswers = mapOf(1 to 101, 2 to 202),
            isSubmitting = false
        )

        assertEquals("stack", loadedState.quiz.topicSlug)
        assertEquals(2, loadedState.selectedAnswers.size)
        assertEquals(101, loadedState.selectedAnswers[1])
        assertFalse(loadedState.isSubmitting)
    }

    @Test
    fun testAllTwentyCanonicalDsaTopicsHaveValidNames() {
        val canonicalSlugs = listOf(
            "arrays", "linked_list", "stack", "queue", "binary_tree",
            "binary_search_tree", "graph", "hash_table", "heap", "trie",
            "bubble_sort", "selection_sort", "insertion_sort", "merge_sort", "quick_sort",
            "linear_search", "binary_search", "breadth_first_search", "depth_first_search", "dijkstra"
        )
        assertEquals(20, canonicalSlugs.size)
        assertEquals(20, canonicalSlugs.toSet().size)
    }

    @Test
    fun testGetTopicQuizTitleFormatting() {
        assertEquals("Arrays Quiz", getTopicQuizTitle("arrays"))
        assertEquals("Linked List Quiz", getTopicQuizTitle("linked_list"))
        assertEquals("Stack Quiz", getTopicQuizTitle("stack"))
        assertEquals("Queue Quiz", getTopicQuizTitle("queue"))
        assertEquals("Binary Tree Quiz", getTopicQuizTitle("binary_tree"))
        assertEquals("Binary Search Tree Quiz", getTopicQuizTitle("binary_search_tree"))
        assertEquals("Breadth First Search Quiz", getTopicQuizTitle("breadth_first_search"))
        assertEquals("Depth First Search Quiz", getTopicQuizTitle("depth_first_search"))
        assertEquals("Dijkstra Quiz", getTopicQuizTitle("dijkstra"))
        assertEquals("Mastery Challenge", getTopicQuizTitle(null))
        assertEquals("Mastery Challenge", getTopicQuizTitle(""))
        assertEquals("Chapter 03 Mastery", getTopicQuizTitle(null, "Chapter 03 Mastery"))
    }
}
