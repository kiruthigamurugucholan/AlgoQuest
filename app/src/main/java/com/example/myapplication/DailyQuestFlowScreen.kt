package com.example.myapplication

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.quest.DailyQuestCatalog
import com.example.myapplication.data.quest.DailyQuestConfig
import com.example.myapplication.data.quest.DailyQuestHistoryEntry
import com.example.myapplication.data.quest.DailyQuestProgress
import com.example.myapplication.ui.theme.AlgoTheme

private val QuestInter = FontFamily.SansSerif
private val QuestPoppins = FontFamily.SansSerif

@Composable
fun DailyQuestIntroScreen(
    quest: DailyQuestConfig,
    progress: DailyQuestProgress,
    onOpenHistory: () -> Unit = {},
    onBack: () -> Unit,
    onStartLearning: () -> Unit
) {
    val colors = AlgoTheme.colors
    val bg = colors.bg
    val cardBg = colors.cardBg
    val border = colors.border
    val textPrimary = colors.textPrimary
    val textSecondary = colors.textSecondary
    val purple = Color(0xFF6C5CE7)
    val cyan = Color(0xFF00D2FF)
    val green = Color(0xFF10B981)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Top bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(cardBg)
                    .border(1.dp, border, CircleShape)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                BackArrowIcon(color = textPrimary)
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = "Daily Quest",
                style = TextStyle(
                    fontFamily = QuestPoppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = textPrimary
                ),
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(cardBg)
                    .border(1.dp, border, RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenHistory)
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Text(
                    text = "History",
                    style = TextStyle(
                        fontFamily = QuestInter,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = cyan
                    )
                )
            }
        }

        // Quest Hero Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(cardBg)
                .border(1.dp, border, RoundedCornerShape(20.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(purple.copy(alpha = 0.16f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = quest.algorithmName.uppercase(),
                    style = TextStyle(
                        fontFamily = QuestInter,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 0.8.sp,
                        color = cyan
                    )
                )
            }

            Text(
                text = quest.title,
                style = TextStyle(
                    fontFamily = QuestPoppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = textPrimary
                )
            )

            Text(
                text = quest.description,
                style = TextStyle(
                    fontFamily = QuestInter,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = textSecondary
                )
            )

            // Progress bar
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Quest Progress",
                        style = TextStyle(fontFamily = QuestInter, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = textSecondary)
                    )
                    Text(
                        text = "${progress.completedCount} of ${progress.totalSteps} steps",
                        style = TextStyle(fontFamily = QuestInter, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = if (progress.questCompleted) green else cyan)
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(border.copy(alpha = 0.4f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress.progressFraction.coerceIn(0.08f, 1f))
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Brush.horizontalGradient(listOf(purple, cyan)))
                    )
                }
            }
        }

        // 4-Step Learning Journey
        Text(
            text = "4-Step Learning Journey",
            style = TextStyle(
                fontFamily = QuestPoppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                color = textPrimary
            )
        )

        QuestStepItem(
            stepNumber = 1,
            title = "Quest Introduction",
            subtitle = "Understand the ${quest.algorithmName} objective",
            isDone = progress.introViewed,
            isCurrent = !progress.introViewed
        )
        QuestStepItem(
            stepNumber = 2,
            title = "Learn ${quest.algorithmName}",
            subtitle = "Read concept, working steps & time complexity",
            isDone = progress.learnCompleted,
            isCurrent = progress.introViewed && !progress.learnCompleted
        )
        QuestStepItem(
            stepNumber = 3,
            title = "Visualize ${quest.algorithmName}",
            subtitle = "Step through the algorithm in Visualizer Lab",
            isDone = progress.visualizeCompleted,
            isCurrent = progress.learnCompleted && !progress.visualizeCompleted
        )
        QuestStepItem(
            stepNumber = 4,
            title = "Quest Completion",
            subtitle = "Review completed steps and finish the quest",
            isDone = progress.questCompleted,
            isCurrent = progress.learnCompleted && progress.visualizeCompleted && !progress.questCompleted
        )

        Spacer(Modifier.height(8.dp))

        // Start Learning CTA
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.horizontalGradient(listOf(purple, Color(0xFF7C6BF0))))
                .clickable(onClick = onStartLearning),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (progress.learnCompleted) "Review Learning" else "Start Learning",
                style = TextStyle(
                    fontFamily = QuestInter,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = Color.White
                )
            )
        }
    }
}

@Composable
fun DailyQuestCompletionScreen(
    quest: DailyQuestConfig,
    progress: DailyQuestProgress,
    onReturnHome: () -> Unit
) {
    val colors = AlgoTheme.colors
    val bg = colors.bg
    val cardBg = colors.cardBg
    val border = colors.border
    val textPrimary = colors.textPrimary
    val textSecondary = colors.textSecondary
    val green = Color(0xFF10B981)
    val cyan = Color(0xFF00D2FF)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(green.copy(alpha = 0.16f))
                .border(2.dp, green, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            CheckmarkIcon(color = green, size = 32.dp, strokeWidth = 3.5.dp)
        }

        Text(
            text = "Quest Completed!",
            style = TextStyle(
                fontFamily = QuestPoppins,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = textPrimary
            )
        )

        Text(
            text = "You completed \"${quest.title}\" by learning ${quest.algorithmName} and stepping through the full visualization.",
            style = TextStyle(
                fontFamily = QuestInter,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = textSecondary
            )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(cardBg)
                .border(1.dp, border, RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Quest Progress",
                    style = TextStyle(fontFamily = QuestInter, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = textPrimary)
                )
                Text(
                    text = "${progress.completedCount} of ${progress.totalSteps} steps complete",
                    style = TextStyle(fontFamily = QuestInter, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = green)
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(border.copy(alpha = 0.4f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(1f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Brush.horizontalGradient(listOf(cyan, green)))
                )
            }
        }

        QuestStepItem(1, "Quest Introduction", "Objective reviewed", isDone = progress.introViewed, isCurrent = false)
        QuestStepItem(2, "Learn ${quest.algorithmName}", "Concept & complexity reviewed", isDone = progress.learnCompleted, isCurrent = false)
        QuestStepItem(3, "Visualize ${quest.algorithmName}", "Algorithm stepped through", isDone = progress.visualizeCompleted, isCurrent = false)
        QuestStepItem(4, "Quest Completion", "Daily Quest finished", isDone = progress.questCompleted, isCurrent = false)

        Spacer(Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xFF059669), green)))
                .clickable(onClick = onReturnHome),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Return to Home",
                style = TextStyle(
                    fontFamily = QuestInter,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = Color.White
                )
            )
        }
    }
}

@Composable
private fun QuestStepItem(
    stepNumber: Int,
    title: String,
    subtitle: String,
    isDone: Boolean,
    isCurrent: Boolean
) {
    val colors = AlgoTheme.colors
    val cardBg = colors.cardBg
    val border = colors.border
    val textPrimary = colors.textPrimary
    val textSecondary = colors.textSecondary
    val green = Color(0xFF10B981)
    val purple = Color(0xFF6C5CE7)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(cardBg)
            .border(
                width = 1.dp,
                color = when {
                    isDone -> green.copy(alpha = 0.5f)
                    isCurrent -> purple.copy(alpha = 0.7f)
                    else -> border
                },
                shape = RoundedCornerShape(14.dp)
            )
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(
                    when {
                        isDone -> green.copy(alpha = 0.18f)
                        isCurrent -> purple.copy(alpha = 0.18f)
                        else -> border.copy(alpha = 0.3f)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isDone) {
                CheckmarkIcon(color = green, size = 14.dp, strokeWidth = 2.dp)
            } else {
                Text(
                    text = "$stepNumber",
                    style = TextStyle(
                        fontFamily = QuestInter,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (isCurrent) purple else textSecondary
                    )
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = TextStyle(
                    fontFamily = QuestInter,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = textPrimary
                )
            )
            Text(
                text = subtitle,
                style = TextStyle(
                    fontFamily = QuestInter,
                    fontSize = 12.sp,
                    color = textSecondary
                )
            )
        }
    }
}

@Composable
fun DailyQuestHistoryScreen(
    history: List<DailyQuestHistoryEntry>,
    onBack: () -> Unit
) {
    val colors = AlgoTheme.colors
    val bg = colors.bg
    val cardBg = colors.cardBg
    val border = colors.border
    val textPrimary = colors.textPrimary
    val textSecondary = colors.textSecondary
    val green = Color(0xFF10B981)
    val cyan = Color(0xFF00D2FF)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(cardBg)
                    .border(1.dp, border, CircleShape)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "\u2190",
                    style = TextStyle(fontSize = 18.sp, color = textPrimary, fontWeight = FontWeight.Bold)
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = "Quest History",
                style = TextStyle(
                    fontFamily = QuestPoppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = textPrimary
                )
            )
        }

        if (history.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(cardBg)
                    .border(1.dp, border, RoundedCornerShape(16.dp))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "No completed quests yet",
                    style = TextStyle(
                        fontFamily = QuestPoppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = textPrimary
                    )
                )
                Text(
                    text = "Complete today's Daily Quest to start building your history.",
                    style = TextStyle(
                        fontFamily = QuestInter,
                        fontSize = 13.sp,
                        color = textSecondary
                    )
                )
            }
        } else {
            history.forEach { entry ->
                val quest = DailyQuestCatalog.getById(entry.questId)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(cardBg)
                        .border(1.dp, green.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(green.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "\u2713",
                            style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = green)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = quest.title,
                            style = TextStyle(
                                fontFamily = QuestInter,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = textPrimary
                            )
                        )
                        Text(
                            text = "${quest.algorithmName} \u2022 ${entry.dateKey}",
                            style = TextStyle(
                                fontFamily = QuestInter,
                                fontSize = 12.sp,
                                color = cyan
                            )
                        )
                    }
                    Text(
                        text = "Completed",
                        style = TextStyle(
                            fontFamily = QuestInter,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp,
                            color = green
                        )
                    )
                }
            }
        }
    }
}


@Composable
private fun BackArrowIcon(
    color: Color,
    size: androidx.compose.ui.unit.Dp = 18.dp
) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = 2.dp.toPx()
        drawLine(
            color = color,
            start = Offset(w * 0.8f, h * 0.5f),
            end = Offset(w * 0.2f, h * 0.5f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(w * 0.2f, h * 0.5f),
            end = Offset(w * 0.5f, h * 0.2f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(w * 0.2f, h * 0.5f),
            end = Offset(w * 0.5f, h * 0.8f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun CheckmarkIcon(
    color: Color,
    size: androidx.compose.ui.unit.Dp,
    strokeWidth: androidx.compose.ui.unit.Dp
) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = strokeWidth.toPx()
        drawLine(
            color = color,
            start = Offset(w * 0.18f, h * 0.52f),
            end = Offset(w * 0.42f, h * 0.76f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(w * 0.42f, h * 0.76f),
            end = Offset(w * 0.84f, h * 0.26f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}