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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.model.response.TopicQuizItemDto
import com.example.myapplication.ui.components.ErrorRetryCard
import com.example.myapplication.ui.components.LoadingIndicator
import com.example.myapplication.ui.theme.AlgoTheme
import com.example.myapplication.viewmodel.QuizTopicsUiState
import com.example.myapplication.viewmodel.QuizViewModel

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizHubScreen(
    quizViewModel: QuizViewModel,
    onBack: () -> Unit = {},
    onStartQuiz: (topicSlug: String, difficulty: String) -> Unit = { _, _ -> },
    onSelectTab: (Int) -> Unit = {}
) {
    val topicsState by quizViewModel.topicsState.collectAsState()

    var selectedTopicForDifficulty by remember { mutableStateOf<TopicQuizItemDto?>(null) }
    var selectedCategoryFilter by remember { mutableStateOf("All") }

    LaunchedEffect(Unit) {
        quizViewModel.loadTopics()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AlgoBg)
            .statusBarsPadding()
    ) {
        // 1. Top Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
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
                        text = "Quiz Hub",
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = AlgoTextPrimary
                        )
                    )
                    Text(
                        text = "Topic-Wise DSA Challenges",
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 11.5.sp,
                            color = AlgoTextSecondary
                        )
                    )
                }
            }

            // Streak/Challenge Badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(AlgoPurple.copy(alpha = 0.15f))
                    .border(1.dp, AlgoPurple.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🔥 DAILY STREAK",
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.5.sp,
                        color = AlgoGold
                    )
                )
            }
        }

        // 2. Hub Stats Banner
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            AlgoPurple.copy(alpha = 0.2f),
                            AlgoCyan.copy(alpha = 0.12f)
                        )
                    )
                )
                .border(1.dp, AlgoPurple.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "DSA Mastery Catalogue",
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = AlgoTextPrimary
                    )
                )
                Text(
                    text = "Server Evaluated",
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.5.sp,
                        color = AlgoCyan
                    )
                )
            }
            Text(
                text = "Complete at least one quiz each day to maintain your learning streak. Quizzes span Easy, Medium, and Hard across all 20 DSA topics.",
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 12.sp,
                    color = AlgoTextSecondary,
                    lineHeight = 16.sp
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HubMetricChip("20", "Topics", AlgoCyan)
                HubMetricChip("3", "Tiers (E/M/H)", AlgoPurpleSoft)
                HubMetricChip("300", "Questions", AlgoGold)
            }
        }

        // 3. Category Filter Chips
        val categories = listOf("All", "Data Structures", "Sorting Algorithms", "Searching Algorithms", "Graph Algorithms")
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { cat ->
                val isSelected = (selectedCategoryFilter == cat)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isSelected) AlgoPurple else AlgoCardBg)
                        .border(1.dp, if (isSelected) AlgoPurple else AlgoBorder, RoundedCornerShape(20.dp))
                        .clickable { selectedCategoryFilter = cat }
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = cat,
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            fontSize = 11.5.sp,
                            color = if (isSelected) Color.White else AlgoTextSecondary
                        )
                    )
                }
            }
        }

        // 4. Content Area: Loading, Error, or Topics List
        when (val state = topicsState) {
            is QuizTopicsUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    LoadingIndicator(text = "Loading DSA Quiz catalogue...")
                }
            }
            is QuizTopicsUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    ErrorRetryCard(
                        message = state.message,
                        onRetry = { quizViewModel.loadTopics() }
                    )
                }
            }
            is QuizTopicsUiState.Success -> {
                val filteredTopics = state.topics.filter { topic ->
                    if (selectedCategoryFilter == "All") true
                    else topic.category.contains(selectedCategoryFilter, ignoreCase = true) ||
                         (selectedCategoryFilter == "Data Structures" && topic.category.contains("Data Structure", ignoreCase = true)) ||
                         (selectedCategoryFilter == "Sorting Algorithms" && topic.category.contains("Sorting", ignoreCase = true)) ||
                         (selectedCategoryFilter == "Searching Algorithms" && topic.category.contains("Searching", ignoreCase = true)) ||
                         (selectedCategoryFilter == "Graph Algorithms" && topic.category.contains("Graph", ignoreCase = true))
                }

                if (filteredTopics.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No topics available in this category.",
                            style = TextStyle(fontSize = 13.sp, color = AlgoTextSecondary)
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredTopics, key = { it.topicSlug }) { topic ->
                            TopicQuizCard(
                                topic = topic,
                                onClick = { selectedTopicForDifficulty = topic }
                            )
                        }
                    }
                }
            }
            QuizTopicsUiState.Idle -> {
                // Wait for load
            }
        }
    }

    // 5. Difficulty Selection Bottom Sheet
    selectedTopicForDifficulty?.let { topic ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selectedTopicForDifficulty = null },
            sheetState = sheetState,
            containerColor = AlgoCardBg,
            contentColor = AlgoTextPrimary,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            DifficultySelectionSheet(
                topic = topic,
                onSelectDifficulty = { diff ->
                    selectedTopicForDifficulty = null
                    onStartQuiz(topic.topicSlug, diff)
                },
                onDismiss = { selectedTopicForDifficulty = null }
            )
        }
    }
}

@Composable
private fun HubMetricChip(value: String, label: String, accentColor: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(accentColor.copy(alpha = 0.12f))
            .border(1.dp, accentColor.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = value,
            style = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp,
                color = accentColor
            )
        )
        Text(
            text = label,
            style = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontSize = 10.5.sp,
                color = AlgoTextSecondary
            )
        )
    }
}

@Composable
private fun TopicQuizCard(
    topic: TopicQuizItemDto,
    onClick: () -> Unit
) {
    val cardShape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(AlgoCardBg)
            .border(1.dp, AlgoBorder, cardShape)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Topic Icon Box
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AlgoPurple.copy(alpha = 0.14f))
                        .border(1.dp, AlgoPurple.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = getTopicGlyph(topic.topicSlug),
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = AlgoCyan
                        )
                    )
                }

                Column {
                    Text(
                        text = topic.name,
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.5.sp,
                            color = AlgoTextPrimary
                        )
                    )
                    Text(
                        text = topic.category,
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 11.sp,
                            color = AlgoTextMuted
                        )
                    )
                }
            }

            // Arrow action
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(AlgoActiveCardBg)
                    .border(1.dp, AlgoBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "→",
                    style = TextStyle(fontSize = 14.sp, color = AlgoCyan)
                )
            }
        }

        // Description
        Text(
            text = topic.description,
            style = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontSize = 12.sp,
                color = AlgoTextSecondary,
                lineHeight = 16.sp
            ),
            maxLines = 2
        )

        // Difficulty Pills Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                topic.availableDifficulties.forEach { diff ->
                    DifficultyPill(difficulty = diff)
                }
            }
            Text(
                text = "${topic.totalQuestions} questions",
                style = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.5.sp,
                    color = AlgoTextMuted
                )
            )
        }
    }
}

@Composable
private fun DifficultyPill(difficulty: String) {
    val color = when (difficulty.lowercase()) {
        "easy" -> Color(0xFF10B981)
        "medium" -> Color(0xFF06B6D4)
        "hard" -> Color(0xFFEC4899)
        else -> AlgoCyan
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = difficulty.replaceFirstChar { it.uppercase() },
            style = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                color = color
            )
        )
    }
}

@Composable
private fun DifficultySelectionSheet(
    topic: TopicQuizItemDto,
    onSelectDifficulty: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Sheet Title
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Select Difficulty",
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = AlgoTextPrimary
                )
            )
            Text(
                text = "Choose a challenge level for ${topic.name}",
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 12.5.sp,
                    color = AlgoTextSecondary
                )
            )
        }

        // Difficulty Option 1: Easy
        DifficultyTierCard(
            tier = "easy",
            title = "Easy Level",
            description = "Fundamental definitions, syntax, and basic algorithmic concepts",
            questionCount = "${topic.totalQuestionsPerDifficulty} Questions",
            accentColor = Color(0xFF10B981),
            isAvailable = topic.availableDifficulties.contains("easy"),
            onClick = { onSelectDifficulty("easy") }
        )

        // Difficulty Option 2: Medium
        DifficultyTierCard(
            tier = "medium",
            title = "Medium Level",
            description = "Trade-offs, inner workings, edge cases, and time/space analysis",
            questionCount = "${topic.totalQuestionsPerDifficulty} Questions",
            accentColor = Color(0xFF06B6D4),
            isAvailable = topic.availableDifficulties.contains("medium"),
            onClick = { onSelectDifficulty("medium") }
        )

        // Difficulty Option 3: Hard
        DifficultyTierCard(
            tier = "hard",
            title = "Hard Level",
            description = "Complex invariants, theoretical bounds, and advanced optimizations",
            questionCount = "${topic.totalQuestionsPerDifficulty} Questions",
            accentColor = Color(0xFFEC4899),
            isAvailable = topic.availableDifficulties.contains("hard"),
            onClick = { onSelectDifficulty("hard") }
        )

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun DifficultyTierCard(
    tier: String,
    title: String,
    description: String,
    questionCount: String,
    accentColor: Color,
    isAvailable: Boolean,
    onClick: () -> Unit
) {
    val cardShape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(if (isAvailable) AlgoActiveCardBg else AlgoCardBg.copy(alpha = 0.5f))
            .border(
                1.dp,
                if (isAvailable) accentColor.copy(alpha = 0.35f) else AlgoBorder.copy(alpha = 0.3f),
                cardShape
            )
            .clickable(enabled = isAvailable, onClick = onClick)
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                        color = if (isAvailable) accentColor else AlgoTextMuted
                    )
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(accentColor.copy(alpha = 0.12f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = questionCount,
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = accentColor
                        )
                    )
                }
            }

            Text(
                text = description,
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 11.5.sp,
                    color = AlgoTextSecondary
                )
            )
        }

        Spacer(Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(if (isAvailable) accentColor.copy(alpha = 0.15f) else AlgoCardBg),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (isAvailable) "▶" else "🔒",
                style = TextStyle(fontSize = 12.sp, color = if (isAvailable) accentColor else AlgoTextMuted)
            )
        }
    }
}

private fun getTopicGlyph(slug: String): String {
    return when (slug) {
        "arrays" -> "[ ]"
        "linked_list" -> "•→•"
        "stack" -> "|=| "
        "queue" -> "⇄"
        "binary_tree" -> "☡"
        "binary_search_tree" -> "⟨ ⟩"
        "graph" -> "☍"
        "hash_table" -> "#"
        "heap" -> "▲"
        "trie" -> "🔤"
        "bubble_sort" -> "○"
        "selection_sort" -> "▼"
        "insertion_sort" -> "⇥"
        "merge_sort" -> "⋈"
        "quick_sort" -> "⚡"
        "linear_search" -> "→"
        "binary_search" -> "✂"
        "breadth_first_search" -> "◎"
        "depth_first_search" -> "⤓"
        "dijkstra" -> "⚑"
        else -> "◆"
    }
}
