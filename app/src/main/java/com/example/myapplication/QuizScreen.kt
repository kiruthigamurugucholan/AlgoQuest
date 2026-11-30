package com.example.myapplication

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.model.response.QuizQuestionDto
import com.example.myapplication.ui.components.ErrorRetryCard
import com.example.myapplication.ui.components.LoadingIndicator
import com.example.myapplication.ui.theme.AlgoTheme
import com.example.myapplication.viewmodel.QuizUiState
import com.example.myapplication.viewmodel.QuizViewModel
import kotlinx.coroutines.launch

private val AlgoBg: Color @Composable get() = AlgoTheme.colors.bg
private val AlgoCardBg: Color @Composable get() = AlgoTheme.colors.cardBg
private val AlgoActiveCardBg: Color @Composable get() = AlgoTheme.colors.activeCardBg
private val AlgoBorder: Color @Composable get() = AlgoTheme.colors.border
private val AlgoTextPrimary: Color @Composable get() = AlgoTheme.colors.textPrimary
private val AlgoTextSecondary: Color @Composable get() = AlgoTheme.colors.textSecondary
private val AlgoTextMuted: Color @Composable get() = AlgoTheme.colors.textMuted
private val AlgoCyan: Color @Composable get() = AlgoTheme.colors.cyan
private val AlgoPurple: Color @Composable get() = AlgoTheme.colors.purple
private val AlgoPurpleSoft: Color @Composable get() = AlgoTheme.colors.purpleSoft
private val AlgoGreen: Color @Composable get() = AlgoTheme.colors.green
private val AlgoGold: Color @Composable get() = AlgoTheme.colors.gold
private val AlgoPink: Color @Composable get() = AlgoTheme.colors.pink

/**
 * Maps a canonical topic slug to a human-readable Quiz title.
 * e.g. "arrays" -> "Arrays Quiz", "linked_list" -> "Linked List Quiz", "stack" -> "Stack Quiz".
 */
fun getTopicQuizTitle(topicSlug: String?, fallbackQuizTitle: String? = null): String {
    if (!topicSlug.isNullOrBlank()) {
        val topicName = when (topicSlug.lowercase()) {
            "arrays" -> "Arrays"
            "linked_list" -> "Linked List"
            "stack" -> "Stack"
            "queue" -> "Queue"
            "binary_tree" -> "Binary Tree"
            "binary_search_tree" -> "Binary Search Tree"
            "graph" -> "Graph"
            "hash_table" -> "Hash Table"
            "heap" -> "Heap"
            "trie" -> "Trie"
            "bubble_sort" -> "Bubble Sort"
            "selection_sort" -> "Selection Sort"
            "insertion_sort" -> "Insertion Sort"
            "merge_sort" -> "Merge Sort"
            "quick_sort" -> "Quick Sort"
            "linear_search" -> "Linear Search"
            "binary_search" -> "Binary Search"
            "breadth_first_search" -> "Breadth First Search"
            "depth_first_search" -> "Depth First Search"
            "dijkstra" -> "Dijkstra"
            else -> topicSlug.split("_", "-").joinToString(" ") { word ->
                word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
            }
        }
        return "$topicName Quiz"
    }
    if (!fallbackQuizTitle.isNullOrBlank()) {
        return fallbackQuizTitle
    }
    return "Mastery Challenge"
}

@Composable
fun QuizScreen(
    lessonId: Int = 5,
    topicSlug: String? = null,
    difficulty: String? = null,
    quizViewModel: QuizViewModel,
    onBack: () -> Unit = {},
    onQuizPassed: () -> Unit = {},
    onSelectTab: (Int) -> Unit = {}
) {
    val uiState by quizViewModel.uiState.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    // Dedicated list states for questions and results
    val quizListState = rememberLazyListState()
    val resultListState = rememberLazyListState()

    LaunchedEffect(lessonId, topicSlug, difficulty) {
        if (!topicSlug.isNullOrBlank() && !difficulty.isNullOrBlank()) {
            quizViewModel.loadTopicQuiz(topicSlug, difficulty)
        } else {
            quizViewModel.loadQuiz(lessonId)
        }
    }

    // Scroll to top ONLY when a brand new quiz loads (keyed on quiz.id, NOT on answers)
    val currentQuizId = (uiState as? QuizUiState.Loaded)?.quiz?.id
    LaunchedEffect(currentQuizId) {
        if (currentQuizId != null) {
            quizListState.scrollToItem(0)
        }
    }

    // Scroll to top ONLY when entering the result review screen
    val isResultState = uiState is QuizUiState.Result
    LaunchedEffect(isResultState) {
        if (isResultState) {
            resultListState.scrollToItem(0)
        }
    }

    val screenTitle = getTopicQuizTitle(topicSlug, (uiState as? QuizUiState.Loaded)?.quiz?.title)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AlgoBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Fixed Top Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f, fill = false)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(AlgoCardBg)
                        .border(1.dp, AlgoBorder, CircleShape)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "←",
                        style = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 16.sp, color = AlgoTextPrimary)
                    )
                }
                Column {
                    Text(
                        text = screenTitle,
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp,
                            color = AlgoTextPrimary
                        )
                    )
                    Text(
                        text = when {
                            uiState is QuizUiState.Result -> "Result & Performance Review"
                            !difficulty.isNullOrBlank() -> "${difficulty.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }} · 5 Questions"
                            else -> "Server-evaluated quiz"
                        },
                        style = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 11.sp, color = AlgoTextSecondary)
                    )
                }
            }

            // Difficulty Badge
            Box(
                modifier = Modifier
                    .height(26.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        when (difficulty?.lowercase()) {
                            "easy" -> AlgoGreen.copy(alpha = 0.15f)
                            "medium" -> AlgoGold.copy(alpha = 0.15f)
                            "hard" -> AlgoPink.copy(alpha = 0.15f)
                            else -> AlgoPurple.copy(alpha = 0.15f)
                        }
                    )
                    .border(
                        1.dp,
                        when (difficulty?.lowercase()) {
                            "easy" -> AlgoGreen.copy(alpha = 0.35f)
                            "medium" -> AlgoGold.copy(alpha = 0.35f)
                            "hard" -> AlgoPink.copy(alpha = 0.35f)
                            else -> AlgoPurple.copy(alpha = 0.35f)
                        },
                        RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                val badgeColor = when (difficulty?.lowercase()) {
                    "easy" -> AlgoGreen
                    "medium" -> AlgoGold
                    "hard" -> AlgoPink
                    else -> AlgoGold
                }
                val badgeText = if (!difficulty.isNullOrBlank()) {
                    difficulty.uppercase()
                } else {
                    "+300 XP"
                }
                Text(
                    text = badgeText,
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = badgeColor
                    )
                )
            }
        }

        when (val state = uiState) {
            is QuizUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    LoadingIndicator(text = "Retrieving challenge questions...")
                }
            }
            is QuizUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    ErrorRetryCard(
                        message = state.message,
                        onRetry = {
                            if (!topicSlug.isNullOrBlank() && !difficulty.isNullOrBlank()) {
                                quizViewModel.loadTopicQuiz(topicSlug, difficulty)
                            } else {
                                quizViewModel.loadQuiz(lessonId)
                            }
                        }
                    )
                }
            }
            is QuizUiState.Loaded -> {
                val quiz = state.quiz

                // Question Stepper Row at top
                val currentVisibleIndex by remember {
                    derivedStateOf {
                        quizListState.firstVisibleItemIndex.coerceIn(0, (quiz.questions.size - 1).coerceAtLeast(0))
                    }
                }

                QuestionStepperRow(
                    totalQuestions = quiz.questions.size,
                    selectedAnswers = state.selectedAnswers,
                    questions = quiz.questions,
                    currentVisibleIndex = currentVisibleIndex,
                    onSelectQuestion = { targetIndex ->
                        coroutineScope.launch {
                            quizListState.animateScrollToItem(targetIndex)
                        }
                    }
                )

                quiz.description?.let { desc ->
                    Text(
                        text = desc,
                        style = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 12.sp, color = AlgoTextSecondary),
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp)
                    )
                }

                // Smoothly scrollable questions list (stable scroll position, no jumping)
                LazyColumn(
                    state = quizListState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    itemsIndexed(quiz.questions, key = { _, question -> question.id }) { qIdx, question ->
                        val cardShape = RoundedCornerShape(16.dp)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(cardShape)
                                .background(AlgoCardBg)
                                .border(1.dp, AlgoBorder, cardShape)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Question ${qIdx + 1} of ${quiz.questions.size}",
                                    style = TextStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = AlgoCyan)
                                )
                                val isAnswered = state.selectedAnswers.containsKey(question.id)
                                if (isAnswered) {
                                    Text(
                                        text = "Answered ✓",
                                        style = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 11.sp, color = AlgoGreen)
                                    )
                                }
                            }

                            Text(
                                text = question.questionText,
                                style = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 14.5.sp, color = AlgoTextPrimary)
                            )

                            // 4 Options
                            question.options.forEach { opt ->
                                val isSelected = state.selectedAnswers[question.id] == opt.id
                                val optShape = RoundedCornerShape(12.dp)

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(optShape)
                                        .background(if (isSelected) AlgoPurple.copy(alpha = 0.25f) else AlgoActiveCardBg)
                                        .border(1.dp, if (isSelected) AlgoPurple else AlgoBorder, optShape)
                                        .clickable { quizViewModel.selectOption(question.id, opt.id) }
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) AlgoPurple else Color.Transparent)
                                            .border(1.5.dp, if (isSelected) AlgoPurple else AlgoBorder, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color.White))
                                        }
                                    }
                                    Text(
                                        text = opt.optionText,
                                        style = TextStyle(
                                            fontFamily = FontFamily.SansSerif,
                                            fontSize = 13.sp,
                                            color = if (isSelected) Color.White else AlgoTextSecondary
                                        )
                                    )
                                }
                            }

                            // In-Card Targeted Navigation Row: Previous, Next Question, and Submit
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (qIdx > 0) {
                                    Row(
                                        modifier = Modifier
                                            .height(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(AlgoActiveCardBg)
                                            .border(1.dp, AlgoBorder, RoundedCornerShape(10.dp))
                                            .clickable {
                                                coroutineScope.launch {
                                                    quizListState.animateScrollToItem(qIdx - 1)
                                                }
                                            }
                                            .padding(horizontal = 14.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "← Previous",
                                            style = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 12.5.sp, color = AlgoTextSecondary)
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.width(1.dp))
                                }

                                if (qIdx < quiz.questions.size - 1) {
                                    Row(
                                        modifier = Modifier
                                            .height(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(AlgoPurple)
                                            .clickable {
                                                coroutineScope.launch {
                                                    quizListState.animateScrollToItem(qIdx + 1)
                                                }
                                            }
                                            .padding(horizontal = 16.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Next Question →",
                                            style = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp, color = Color.White)
                                        )
                                    }
                                } else {
                                    val allAnswered = quiz.questions.all { state.selectedAnswers.containsKey(it.id) }
                                    Row(
                                        modifier = Modifier
                                            .height(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (allAnswered && !state.isSubmitting) AlgoGreen else AlgoPurple.copy(alpha = 0.5f))
                                            .clickable(enabled = allAnswered && !state.isSubmitting) {
                                                quizViewModel.submitQuiz(quiz.id)
                                            }
                                            .padding(horizontal = 16.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (state.isSubmitting) "Evaluating..." else "Submit Challenge",
                                            style = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp, color = Color.White)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Global Bottom Submit Challenge button
                    item(key = "bottom_submit_section") {
                        val allAnswered = quiz.questions.all { state.selectedAnswers.containsKey(it.id) }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (!allAnswered) {
                                Text(
                                    text = "Answer all ${quiz.questions.size} questions to complete challenge (${state.selectedAnswers.size}/${quiz.questions.size} answered)",
                                    style = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 11.5.sp, color = AlgoTextMuted, textAlign = TextAlign.Center),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (allAnswered && !state.isSubmitting) AlgoPurple else AlgoPurple.copy(alpha = 0.4f))
                                    .clickable(enabled = allAnswered && !state.isSubmitting) {
                                        quizViewModel.submitQuiz(quiz.id)
                                    },
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (state.isSubmitting) "Evaluating with Server..." else "Submit Challenge",
                                    style = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Color.White)
                                )
                            }
                            Spacer(modifier = Modifier.height(36.dp))
                        }
                    }
                }
            }
            is QuizUiState.Result -> {
                val res = state.result
                LazyColumn(
                    state = resultListState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item(key = "result_summary_card") {
                        val resultShape = RoundedCornerShape(20.dp)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(resultShape)
                                .background(AlgoActiveCardBg)
                                .border(1.dp, if (res.passed) AlgoGreen.copy(alpha = 0.4f) else AlgoPink.copy(alpha = 0.4f), resultShape)
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = if (res.passed) "🎉 Mastery Achieved!" else "Keep Practicing!",
                                style = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = if (res.passed) AlgoGreen else AlgoPink)
                            )
                            Text(
                                text = "Score: ${res.score} / ${res.totalQuestions} (${res.percentage}%)",
                                style = TextStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = AlgoTextPrimary)
                            )
                            if (res.passed) {
                                if (res.xpAwarded > 0) {
                                    Text(
                                        text = "+${res.xpAwarded} XP Awarded · Binary Searcher Badge Unlocked!",
                                        style = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 13.sp, color = AlgoGold)
                                    )
                                }
                                if (res.streak != null) {
                                    Text(
                                        text = "🔥 Daily Learning Streak: ${res.streak} Day${if (res.streak > 1) "s" else ""} Active!",
                                        style = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = AlgoGold)
                                    )
                                }
                            } else {
                                if (res.streak != null) {
                                    Text(
                                        text = "🔥 Daily Streak Recorded (${res.streak} Day${if (res.streak > 1) "s" else ""})",
                                        style = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = AlgoGold)
                                    )
                                }
                                Text(
                                    text = "Passing score is ${res.passPercentage}%. Review the explanations below and try again.",
                                    style = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 12.sp, color = AlgoTextSecondary, textAlign = TextAlign.Center)
                                )
                            }
                        }
                    }

                    item(key = "review_title") {
                        Text(
                            text = "Question Review & Explanations",
                            style = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = AlgoTextPrimary)
                        )
                    }

                    itemsIndexed(res.review, key = { idx, item -> item.questionId ?: idx }) { idx, item ->
                        val cardShape = RoundedCornerShape(14.dp)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(cardShape)
                                .background(AlgoCardBg)
                                .border(1.dp, if (item.isCorrect) AlgoGreen.copy(alpha = 0.3f) else AlgoPink.copy(alpha = 0.3f), cardShape)
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "Q${idx + 1}", style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = AlgoCyan))
                                Text(
                                    text = if (item.isCorrect) "CORRECT" else "INCORRECT",
                                    style = TextStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = if (item.isCorrect) AlgoGreen else AlgoPink)
                                )
                            }
                            Text(text = item.questionText, style = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 13.sp, color = AlgoTextPrimary))
                            Text(text = "Correct answer: ${item.correctOptionText}", style = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 12.sp, color = AlgoGreen))
                            item.explanation?.let {
                                Text(text = "Why: $it", style = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 11.sp, color = AlgoTextMuted))
                            }
                        }
                    }

                    item(key = "result_actions") {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (res.passed) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(AlgoPurple)
                                        .clickable { onQuizPassed() },
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (!topicSlug.isNullOrBlank()) "Back to Quiz Hub" else "Continue Journey",
                                        style = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 15.sp, color = Color.White)
                                    )
                                }

                                if (res.score < res.totalQuestions) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(44.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(AlgoCardBg)
                                            .border(1.dp, AlgoBorder, RoundedCornerShape(16.dp))
                                            .clickable {
                                                if (!topicSlug.isNullOrBlank() && !difficulty.isNullOrBlank()) {
                                                    quizViewModel.loadTopicQuiz(topicSlug, difficulty)
                                                } else {
                                                    quizViewModel.loadQuiz(lessonId)
                                                }
                                            },
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Try Again",
                                            style = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 14.sp, color = AlgoTextPrimary)
                                        )
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(AlgoPurple)
                                        .clickable {
                                            if (!topicSlug.isNullOrBlank() && !difficulty.isNullOrBlank()) {
                                                quizViewModel.loadTopicQuiz(topicSlug, difficulty)
                                            } else {
                                                quizViewModel.loadQuiz(lessonId)
                                            }
                                        },
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Try Again",
                                        style = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 15.sp, color = Color.White)
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(AlgoCardBg)
                                        .border(1.dp, AlgoBorder, RoundedCornerShape(16.dp))
                                        .clickable { onBack() },
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (!topicSlug.isNullOrBlank()) "Back to Quiz Hub" else "Return to Chapter",
                                        style = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 14.sp, color = AlgoTextSecondary)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(36.dp))
                    }
                }
            }
            else -> {}
        }
    }
}

/**
 * Question Stepper Row showing quick progress pills across all questions.
 */
@Composable
private fun QuestionStepperRow(
    totalQuestions: Int,
    selectedAnswers: Map<Int, Int>,
    questions: List<QuizQuestionDto>,
    currentVisibleIndex: Int,
    onSelectQuestion: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in 0 until totalQuestions) {
                val qId = questions.getOrNull(i)?.id
                val isAnswered = qId != null && selectedAnswers.containsKey(qId)
                val isCurrent = i == currentVisibleIndex

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isCurrent -> AlgoPurple
                                isAnswered -> AlgoPurple.copy(alpha = 0.25f)
                                else -> AlgoCardBg
                            }
                        )
                        .border(
                            1.dp,
                            when {
                                isCurrent -> AlgoPurple
                                isAnswered -> AlgoCyan.copy(alpha = 0.6f)
                                else -> AlgoBorder
                            },
                            CircleShape
                        )
                        .clickable { onSelectQuestion(i) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${i + 1}",
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = if (isCurrent || isAnswered) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 12.sp,
                            color = when {
                                isCurrent -> Color.White
                                isAnswered -> AlgoCyan
                                else -> AlgoTextSecondary
                            }
                        )
                    )
                }
            }
        }

        Text(
            text = "${selectedAnswers.size} / $totalQuestions answered",
            style = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontSize = 11.5.sp,
                color = if (selectedAnswers.size == totalQuestions) AlgoGreen else AlgoTextSecondary
            )
        )
    }
}
