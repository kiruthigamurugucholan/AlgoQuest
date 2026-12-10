package com.example.myapplication

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.viewmodel.PuzzleFeedback
import com.example.myapplication.viewmodel.PuzzleViewModel

private val Bg = Color(0xFF0F1220)
private val CardBg = Color(0xFF1A1F36)
private val Purple = Color(0xFF6C5CE7)
private val PurpleLight = Color(0xFFA29BFE)
private val Cyan = Color(0xFF00D2FF)
private val Green = Color(0xFF2ECC71)
private val Pink = Color(0xFFFF5C8A)
private val Gold = Color(0xFFFFB84D)
private val TextPrimary = Color(0xFFF4F6FF)
private val TextSecondary = Color(0xFFC3CBE2)
private val TextMuted = Color(0xFF98A2C0)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PuzzleScreen(
    viewModel: PuzzleViewModel,
    onBack: () -> Unit = {},
    onSelectTab: (Int) -> Unit = {}
) {
    val selectedAlgId by viewModel.selectedAlgId.collectAsState()
    val arrayInput by viewModel.arrayInput.collectAsState()
    val inputError by viewModel.inputError.collectAsState()
    val cards by viewModel.cards.collectAsState()
    val currentIndex by viewModel.currentIndex.collectAsState()
    val workingArray by viewModel.workingArray.collectAsState()
    val feedback by viewModel.feedback.collectAsState()
    val showHint by viewModel.showHint.collectAsState()
    val attempts by viewModel.attempts.collectAsState()
    val score by viewModel.score.collectAsState()
    val isCompleted by viewModel.isCompleted.collectAsState()
    val stepUnlocked by viewModel.stepUnlocked.collectAsState()

    val learnSteps by viewModel.learnSteps.collectAsState()
    val learnIdx by viewModel.learnIdx.collectAsState()
    val learnPlaying by viewModel.learnPlaying.collectAsState()
    val learnSpeedIdx by viewModel.learnSpeedIdx.collectAsState()

    val challengeArray by viewModel.challengeArray.collectAsState()
    val challengeCards by viewModel.challengeCards.collectAsState()
    val challengeIndex by viewModel.challengeIndex.collectAsState()
    val challengeWorkingArray by viewModel.challengeWorkingArray.collectAsState()
    val challengeFeedback by viewModel.challengeFeedback.collectAsState()
    val challengeAttempts by viewModel.challengeAttempts.collectAsState()
    val challengeScore by viewModel.challengeScore.collectAsState()
    val challengeMistakes by viewModel.challengeMistakes.collectAsState()
    val challengeUnlocked by viewModel.challengeUnlocked.collectAsState()
    val challengeCompleted by viewModel.challengeCompleted.collectAsState()

    var stage by remember { mutableIntStateOf(1) } // 1: Learn, 2: Puzzles, 3: Challenge
    var selectedDragIdx by remember { mutableIntStateOf(-1) }
    var selectedChallengeDragIdx by remember { mutableIntStateOf(-1) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "← Back",
                    color = PurpleLight,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable(onClick = onBack)
                )
                Text(
                    text = "Algorithm Puzzles",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Score: $score",
                    color = Gold,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Algorithm Selector: Insertion Sort | Bubble Sort | Selection Sort
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                viewModel.availableAlgorithms.forEach { (id, label) ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selectedAlgId == id) Cyan.copy(alpha = 0.2f) else CardBg)
                            .border(1.dp, if (selectedAlgId == id) Cyan else Color(0xFF303853), RoundedCornerShape(10.dp))
                            .clickable { viewModel.selectAlgorithm(id) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(label, color = if (selectedAlgId == id) Cyan else TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Stage Switcher: 1. Learn | 2. Puzzles | 3. Challenge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(1 to "1. Learn", 2 to "2. Puzzles", 3 to "3. Challenge").forEach { (id, label) ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (stage == id) Purple else CardBg)
                            .border(1.dp, if (stage == id) PurpleLight else Color(0xFF303853), RoundedCornerShape(10.dp))
                            .clickable {
                                if (id != 1) viewModel.pauseLearn()
                                stage = id
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(label, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            if (stage == 1) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CardBg)
                        .border(1.dp, Color(0xFF303853), RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val (learnHeading, learnDesc) = when (selectedAlgId) {
                            "bubble-sort" -> "What is Bubble Sort?" to "Bubble Sort repeatedly compares adjacent elements and swaps them if they are in the wrong order. After each pass, the largest unsorted element bubbles to the end."
                            "selection-sort" -> "What is Selection Sort?" to "Selection Sort scans the unsorted portion to find the minimum element and places it at the beginning of the unsorted portion on each pass."
                            "merge-sort" -> "What is Merge Sort?" to "Merge Sort uses divide-and-conquer: it splits the array in half recursively down to single elements, then merges sorted halves by picking the smaller element. Time: O(n log n), Space: O(n)."
                            "quick-sort" -> "What is Quick Sort?" to "Quick Sort picks a pivot (last element), partitions elements <= pivot to the left and > pivot to the right, places the pivot, and recurses. Avg Time: O(n log n), Space: O(log n)."
                            "heap-sort" -> "What is Heap Sort?" to "Heap Sort builds a Max Heap, swaps the root max with the last unsorted element, reduces heap size, and heapifies. Time: O(n log n), Auxiliary Space: O(1)."
                            "counting-sort" -> "What is Counting Sort?" to "Counting Sort finds min and max, counts occurrences in a min-offset frequency array (handling negatives & duplicates), and reconstructs the sorted array. Time: O(n + k), Space: O(n + k)."
                            "search_linear" -> "What is Linear Search?" to "Linear Search checks each element from index 0 to n - 1 until the target is found or the array ends. Best: O(1), Average/Worst: O(n)."
                            "search_binary" -> "What is Binary Search?" to "Binary Search requires a sorted array. It compares the middle element with the target and halves the search range each step. Best: O(1), Average/Worst: O(log n)."
                            "search_jump" -> "What is Jump Search?" to "Jump Search requires a sorted array. It jumps ahead by √n blocks until it passes the target, then linearly scans the block. Time: O(√n), Space: O(1)."
                            "search_interpolation" -> "What is Interpolation Search?" to "Interpolation Search estimates the probe position using low and high values in a sorted array. Avg (uniform): O(log log n), Worst: O(n)."
                            else -> "What is Insertion Sort?" to "Insertion Sort builds a sorted portion one element at a time by picking a key, comparing leftward, shifting larger elements right, and inserting the key."
                        }
                        Text(learnHeading, color = Cyan, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = learnDesc,
                            color = TextSecondary,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                }

                val step = learnSteps.getOrNull(learnIdx)
                if (step != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(CardBg)
                            .border(1.dp, Purple.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(step.title, color = PurpleLight, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("Step ${learnIdx + 1} of ${learnSteps.size}", color = Cyan, fontSize = 12.sp)
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                step.expectedArray.forEachIndexed { idx, value ->
                                    val isKey = idx == step.targetIndex
                                    Box(
                                        modifier = Modifier
                                            .size(width = 50.dp, height = 52.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (isKey) Color(0xFF2B2552) else Bg)
                                            .border(1.5.dp, if (isKey) PurpleLight else Color(0xFF303853), RoundedCornerShape(10.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = value.toString(),
                                            color = TextPrimary,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        )
                                    }
                                }
                            }
                            Text(step.explanation, color = TextSecondary, fontSize = 13.sp, lineHeight = 19.sp)

                            // Playback controls
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Bg)
                                        .border(1.dp, Color(0xFF303853), RoundedCornerShape(8.dp))
                                        .clickable(enabled = learnIdx > 0) { viewModel.learnPreviousStep() }
                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Text("Prev", color = if (learnIdx > 0) TextPrimary else TextMuted, fontSize = 12.sp)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Purple)
                                        .clickable(enabled = learnIdx < learnSteps.size - 1) { viewModel.toggleLearnPlayPause() }
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text(if (learnPlaying) "Pause" else "Play", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Bg)
                                        .border(1.dp, Color(0xFF303853), RoundedCornerShape(8.dp))
                                        .clickable(enabled = learnIdx < learnSteps.size - 1) { viewModel.learnNextStep() }
                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Text("Next", color = if (learnIdx < learnSteps.size - 1) TextPrimary else TextMuted, fontSize = 12.sp)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Bg)
                                        .border(1.dp, Color(0xFF303853), RoundedCornerShape(8.dp))
                                        .clickable { viewModel.learnReplayStep() }
                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Text("Replay", color = Gold, fontSize = 12.sp)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Bg)
                                        .border(1.dp, Color(0xFF303853), RoundedCornerShape(8.dp))
                                        .clickable { viewModel.learnReset() }
                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Text("Reset", color = TextSecondary, fontSize = 12.sp)
                                }
                            }

                            // Speed selector: 0.25x, 0.5x, 1x, 1.5x, 2x
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("Speed:", color = TextMuted, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                                viewModel.learnSpeedOptions.forEachIndexed { idx, (label, _) ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (learnSpeedIdx == idx) Purple else Bg)
                                            .border(1.dp, if (learnSpeedIdx == idx) PurpleLight else Color(0xFF303853), RoundedCornerShape(8.dp))
                                            .clickable { viewModel.setLearnSpeed(idx) }
                                            .padding(horizontal = 9.dp, vertical = 6.dp)
                                    ) {
                                        Text(label, color = TextPrimary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (stage == 3) {
                // Stage 3: Final Challenge
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CardBg)
                        .border(1.dp, Color(0xFF303853), RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Final Challenge", color = Cyan, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = "Array: [${challengeArray.joinToString(", ")}] • Score: $challengeScore • Attempts: $challengeAttempts",
                                color = TextMuted,
                                fontSize = 11.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Purple)
                                .clickable {
                                    selectedChallengeDragIdx = -1
                                    viewModel.startNewChallenge()
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Text("New Challenge", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                if (challengeCompleted && challengeCards.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF1B2E28))
                            .border(1.dp, Green, RoundedCornerShape(16.dp))
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Challenge Complete!", color = Green, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = "Final Sorted Array: [${challengeWorkingArray.joinToString(", ")}]",
                                color = TextPrimary,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Operations: ${challengeCards.size} • Attempts: $challengeAttempts • Final Score: $challengeScore",
                                color = TextSecondary,
                                fontSize = 13.sp
                            )
                            if (challengeMistakes.isNotEmpty()) {
                                Text("Mistakes Review:", color = Pink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                challengeMistakes.forEach { m ->
                                    Text("• $m", color = TextSecondary, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                } else if (challengeCards.isNotEmpty()) {
                    val cCard = challengeCards[challengeIndex]
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(CardBg)
                            .border(1.dp, Purple.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Step ${challengeIndex + 1} of ${challengeCards.size}", color = PurpleLight, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text(cCard.type.label, color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Text(cCard.title, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(cCard.prompt, color = TextSecondary, fontSize = 13.sp)

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                challengeWorkingArray.forEachIndexed { idx, value ->
                                    var dragAccum by remember(idx, challengeIndex, challengeWorkingArray) { mutableFloatStateOf(0f) }
                                    val isEmpty = value == null
                                    val isKey = idx == cCard.keyIndex
                                    val isCompare = idx == cCard.compareIndex
                                    val isShiftTarget = !challengeUnlocked &&
                                        cCard.type == com.example.myapplication.data.algorithm.PuzzleOperationType.SHIFT &&
                                        idx == cCard.toIndex
                                    val isShiftSource = !challengeUnlocked &&
                                        cCard.type == com.example.myapplication.data.algorithm.PuzzleOperationType.SHIFT &&
                                        idx == cCard.fromIndex
                                    val isSelected = selectedChallengeDragIdx == idx

                                    Box(
                                        modifier = Modifier
                                            .size(width = 54.dp, height = 58.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                when {
                                                    isSelected -> Purple
                                                    isEmpty -> Color(0xFF2E2616)
                                                    isShiftTarget -> Color(0xFF132D3B)
                                                    isKey -> Color(0xFF2B2552)
                                                    isCompare -> Color(0xFF132D3B)
                                                    else -> Bg
                                                }
                                            )
                                            .border(
                                                1.5.dp,
                                                when {
                                                    isSelected -> Cyan
                                                    isEmpty -> Gold
                                                    isShiftTarget -> Cyan
                                                    isKey -> PurpleLight
                                                    isCompare -> Cyan
                                                    else -> Color(0xFF303853)
                                                },
                                                RoundedCornerShape(12.dp)
                                            )
                                            .pointerInput(idx, challengeIndex, challengeUnlocked) {
                                                if (!challengeUnlocked && isShiftSource) {
                                                    detectDragGestures(
                                                        onDragEnd = { dragAccum = 0f },
                                                        onDrag = { change, dragAmount ->
                                                            change.consume()
                                                            dragAccum += dragAmount.x
                                                            if (cCard.type == com.example.myapplication.data.algorithm.PuzzleOperationType.PLACE_MIN) {
                                                                if (dragAccum < -42f && cCard.toIndex != null) {
                                                                    dragAccum = 0f
                                                                    selectedChallengeDragIdx = -1
                                                                    viewModel.submitChallengeShift(idx, cCard.toIndex)
                                                                }
                                                            } else if (dragAccum > 42f) {
                                                                dragAccum = 0f
                                                                selectedChallengeDragIdx = -1
                                                                viewModel.submitChallengeShift(idx, idx + 1)
                                                            }
                                                        }
                                                    )
                                                }
                                            }
                                            .clickable(enabled = !challengeUnlocked) {
                                                when (cCard.type) {
                                                    com.example.myapplication.data.algorithm.PuzzleOperationType.SELECT_KEY,
                                                    com.example.myapplication.data.algorithm.PuzzleOperationType.SELECT_MIN,
                                                    com.example.myapplication.data.algorithm.PuzzleOperationType.DIVIDE,
                                                    com.example.myapplication.data.algorithm.PuzzleOperationType.MERGE_PICK,
                                                    com.example.myapplication.data.algorithm.PuzzleOperationType.SELECT_PIVOT ->
                                                        viewModel.submitChallengeSelectKey(idx)
                                                    com.example.myapplication.data.algorithm.PuzzleOperationType.SHIFT,
                                                    com.example.myapplication.data.algorithm.PuzzleOperationType.SWAP,
                                                    com.example.myapplication.data.algorithm.PuzzleOperationType.PLACE_MIN,
                                                    com.example.myapplication.data.algorithm.PuzzleOperationType.PLACE_PIVOT -> {
                                                        if (selectedChallengeDragIdx == -1 && isShiftSource) {
                                                            selectedChallengeDragIdx = idx
                                                        } else if (selectedChallengeDragIdx != -1) {
                                                            val from = selectedChallengeDragIdx
                                                            selectedChallengeDragIdx = -1
                                                            viewModel.submitChallengeShift(from, idx)
                                                        }
                                                    }
                                                    com.example.myapplication.data.algorithm.PuzzleOperationType.INSERT -> {
                                                        if (isEmpty) {
                                                            selectedChallengeDragIdx = -1
                                                            viewModel.submitChallengeInsert(idx)
                                                        }
                                                    }
                                                    else -> Unit
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = if (isEmpty) "EMPTY" else value.toString(),
                                                color = if (isEmpty) Gold else TextPrimary,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = if (isEmpty) 11.sp else 15.sp
                                            )
                                            Text(
                                                text = if (isShiftTarget) "→ [$idx]" else "[$idx]",
                                                color = if (isShiftTarget) Cyan else TextMuted,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                }
                            }

                            if ((cCard.type == com.example.myapplication.data.algorithm.PuzzleOperationType.SHIFT ||
                                        cCard.type == com.example.myapplication.data.algorithm.PuzzleOperationType.INSERT) && !challengeUnlocked
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = if (cCard.type == com.example.myapplication.data.algorithm.PuzzleOperationType.SHIFT) "Held Key:" else "Key to insert:",
                                        color = TextMuted,
                                        fontSize = 12.sp
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Purple)
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(cCard.keyValue.toString(), color = Color.White, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            if (cCard.type == com.example.myapplication.data.algorithm.PuzzleOperationType.COMPARE_BINARY && !challengeUnlocked) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("LEFT" to "Left", "FOUND" to "Found", "RIGHT" to "Right").forEach { (dec, lbl) ->
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (dec == "FOUND") Purple else Bg)
                                                .border(1.dp, Color(0xFF303853), RoundedCornerShape(10.dp))
                                                .clickable { viewModel.submitChallengeBinaryDecision(dec) }
                                                .padding(vertical = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(lbl, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                            if ((cCard.type == com.example.myapplication.data.algorithm.PuzzleOperationType.COMPARE ||
                                        cCard.type == com.example.myapplication.data.algorithm.PuzzleOperationType.COMPARE_ADJACENT ||
                                        cCard.type == com.example.myapplication.data.algorithm.PuzzleOperationType.COMPARE_PIVOT ||
                                        cCard.type == com.example.myapplication.data.algorithm.PuzzleOperationType.COMPARE_SEARCH) && !challengeUnlocked
                            ) {
                                val isBubble = cCard.type == com.example.myapplication.data.algorithm.PuzzleOperationType.COMPARE_ADJACENT
                                val isQuick = cCard.type == com.example.myapplication.data.algorithm.PuzzleOperationType.COMPARE_PIVOT
                                val isSearch = cCard.type == com.example.myapplication.data.algorithm.PuzzleOperationType.COMPARE_SEARCH
                                val yesLabel = when {
                                    isSearch -> "Match Found"
                                    isQuick -> "Move Left"
                                    isBubble -> "Swap Required"
                                    else -> "Shift Required"
                                }
                                val noLabel = when {
                                    isSearch -> "Not a Match"
                                    isQuick -> "Keep Right"
                                    isBubble -> "No Swap"
                                    else -> "No Shift"
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Purple)
                                            .clickable { viewModel.submitChallengeCompare(true) }
                                            .padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(yesLabel, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Bg)
                                            .border(1.dp, Color(0xFF303853), RoundedCornerShape(10.dp))
                                            .clickable { viewModel.submitChallengeCompare(false) }
                                            .padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(noLabel, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }

                            when (val fb = challengeFeedback) {
                                is PuzzleFeedback.Correct -> Text(fb.message, color = Green, fontSize = 13.sp)
                                is PuzzleFeedback.Incorrect -> Text(fb.message, color = Pink, fontSize = 13.sp)
                                PuzzleFeedback.None -> Unit
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (challengeFeedback is PuzzleFeedback.Incorrect) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Bg)
                                            .border(1.dp, Color(0xFF303853), RoundedCornerShape(10.dp))
                                            .clickable {
                                                selectedChallengeDragIdx = -1
                                                viewModel.retryChallengeStep()
                                            }
                                            .padding(horizontal = 12.dp, vertical = 10.dp)
                                    ) {
                                        Text("Retry", color = TextSecondary, fontSize = 13.sp)
                                    }
                                }
                                if (challengeUnlocked) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Green)
                                            .clickable { viewModel.nextChallengeStep() }
                                            .padding(horizontal = 14.dp, vertical = 10.dp)
                                    ) {
                                        Text("Next →", color = Bg, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            } else {

            // Algorithm badge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardBg)
                    .border(1.dp, Color(0xFF303853), RoundedCornerShape(14.dp))
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Insertion Sort • Interactive Puzzle",
                        color = Cyan,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Enter comma-separated integers:",
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Bg)
                                .border(
                                    1.dp,
                                    if (inputError != null) Pink else Color(0xFF303853),
                                    RoundedCornerShape(10.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            BasicTextField(
                                value = arrayInput,
                                onValueChange = { viewModel.onArrayInputChanged(it) },
                                textStyle = TextStyle(
                                    color = TextPrimary,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 14.sp
                                ),
                                cursorBrush = SolidColor(PurpleLight),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (inputError == null) Purple else Purple.copy(alpha = 0.4f))
                                .clickable(enabled = inputError == null) { viewModel.generatePuzzles() }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text("Generate", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    if (inputError != null) {
                        Text(text = inputError!!, color = Pink, fontSize = 12.sp)
                    }
                }
            }

            if (isCompleted && cards.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF1B2E28))
                        .border(1.dp, Green, RoundedCornerShape(16.dp))
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Puzzle Complete!", color = Green, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Final Sorted Array: ${workingArray.joinToString(", ")}",
                            color = TextPrimary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Attempts: $attempts • Final Score: $score",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                }
            } else if (cards.isNotEmpty()) {
                cards.forEachIndexed { opIdx, card ->
                    val isCompletedBox = isCompleted || opIdx < currentIndex
                    val isActiveBox = !isCompleted && opIdx == currentIndex
                    val isLockedBox = !isCompleted && opIdx > currentIndex
                    val isIncorrectBox = isActiveBox && feedback is PuzzleFeedback.Incorrect

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isCompletedBox) Color(0xFF142620) else CardBg)
                            .border(
                                1.5.dp,
                                when {
                                    isCompletedBox -> Green
                                    isIncorrectBox -> Pink
                                    isActiveBox -> PurpleLight
                                    else -> Color(0xFF303853).copy(alpha = 0.5f)
                                },
                                RoundedCornerShape(16.dp)
                            )
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Step ${opIdx + 1} of ${cards.size} • ${card.type.label}",
                                    color = if (isCompletedBox) Green else if (isActiveBox) PurpleLight else TextMuted,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = when {
                                        isCompletedBox -> "✓ Completed"
                                        isActiveBox -> "Active"
                                        else -> "Locked"
                                    },
                                    color = if (isCompletedBox) Green else if (isActiveBox) Cyan else TextMuted,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = card.title,
                                color = if (isLockedBox) TextMuted else TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = card.prompt,
                                color = if (isLockedBox) TextMuted else TextSecondary,
                                fontSize = 12.sp
                            )

                            if (isCompletedBox) {
                                val doneArr = card.expectedArray ?: card.array
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    doneArr.forEachIndexed { idx, v ->
                                        Box(
                                            modifier = Modifier
                                                .size(width = 44.dp, height = 46.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Bg)
                                                .border(1.dp, Green.copy(alpha = 0.5f), RoundedCornerShape(8.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = v?.toString() ?: "EMPTY",
                                                color = if (v == null) Gold else TextPrimary,
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = if (v == null) 9.sp else 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                                Text(card.explanation, color = Green, fontSize = 12.sp)
                            } else if (isActiveBox) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    workingArray.forEachIndexed { idx, value ->
                                        var dragAccum by remember(idx, currentIndex, workingArray) { mutableFloatStateOf(0f) }
                                        val isEmpty = value == null
                                        val isKey = idx == card.keyIndex
                                        val isCompare = idx == card.compareIndex
                                        val isShiftTarget = card.type == com.example.myapplication.data.algorithm.PuzzleOperationType.SHIFT && idx == card.toIndex
                                        val isShiftSource = card.type == com.example.myapplication.data.algorithm.PuzzleOperationType.SHIFT && idx == card.fromIndex
                                        val isSelected = selectedDragIdx == idx

                                        Box(
                                            modifier = Modifier
                                                .size(width = 52.dp, height = 56.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(
                                                    when {
                                                        isSelected -> Purple
                                                        isEmpty -> Color(0xFF2E2616)
                                                        isShiftTarget -> Color(0xFF132D3B)
                                                        isKey -> Color(0xFF2B2552)
                                                        isCompare -> Color(0xFF132D3B)
                                                        else -> Bg
                                                    }
                                                )
                                                .border(
                                                    1.5.dp,
                                                    when {
                                                        isSelected -> Cyan
                                                        isEmpty -> Gold
                                                        isShiftTarget -> Cyan
                                                        isKey -> PurpleLight
                                                        isCompare -> Cyan
                                                        else -> Color(0xFF303853)
                                                    },
                                                    RoundedCornerShape(12.dp)
                                                )
                                                .pointerInput(idx, currentIndex) {
                                                    if (isShiftSource) {
                                                        detectDragGestures(
                                                            onDragEnd = { dragAccum = 0f },
                                                            onDrag = { change, dragAmount ->
                                                                change.consume()
                                                                dragAccum += dragAmount.x
                                                                if (card.type == com.example.myapplication.data.algorithm.PuzzleOperationType.PLACE_MIN) {
                                                                    if (dragAccum < -42f && card.toIndex != null) {
                                                                        dragAccum = 0f
                                                                        selectedDragIdx = -1
                                                                        viewModel.submitPuzzleShift(idx, card.toIndex)
                                                                    }
                                                                } else if (dragAccum > 42f) {
                                                                    dragAccum = 0f
                                                                    selectedDragIdx = -1
                                                                    viewModel.submitPuzzleShift(idx, idx + 1)
                                                                }
                                                            }
                                                        )
                                                    }
                                                }
                                                .clickable {
                                                    when (card.type) {
                                                        com.example.myapplication.data.algorithm.PuzzleOperationType.SELECT_KEY,
                                                        com.example.myapplication.data.algorithm.PuzzleOperationType.SELECT_MIN,
                                                        com.example.myapplication.data.algorithm.PuzzleOperationType.DIVIDE,
                                                        com.example.myapplication.data.algorithm.PuzzleOperationType.MERGE_PICK,
                                                        com.example.myapplication.data.algorithm.PuzzleOperationType.SELECT_PIVOT ->
                                                            viewModel.submitPuzzleSelectKey(idx)
                                                        com.example.myapplication.data.algorithm.PuzzleOperationType.SHIFT,
                                                        com.example.myapplication.data.algorithm.PuzzleOperationType.SWAP,
                                                        com.example.myapplication.data.algorithm.PuzzleOperationType.PLACE_MIN,
                                                        com.example.myapplication.data.algorithm.PuzzleOperationType.PLACE_PIVOT -> {
                                                            if (selectedDragIdx == -1 && isShiftSource) {
                                                                selectedDragIdx = idx
                                                            } else if (selectedDragIdx != -1) {
                                                                val from = selectedDragIdx
                                                                selectedDragIdx = -1
                                                                viewModel.submitPuzzleShift(from, idx)
                                                            }
                                                        }
                                                        com.example.myapplication.data.algorithm.PuzzleOperationType.INSERT -> {
                                                            if (isEmpty) {
                                                                selectedDragIdx = -1
                                                                viewModel.submitPuzzleInsert(idx)
                                                            }
                                                        }
                                                        else -> Unit
                                                    }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = if (isEmpty) "EMPTY" else value.toString(),
                                                    color = if (isEmpty) Gold else TextPrimary,
                                                    fontFamily = FontFamily.Monospace,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = if (isEmpty) 11.sp else 15.sp
                                                )
                                                Text(
                                                    text = if (isShiftTarget) "→ [$idx]" else "[$idx]",
                                                    color = if (isShiftTarget) Cyan else TextMuted,
                                                    fontSize = 10.sp
                                                )
                                            }
                                        }
                                    }
                                }

                                if (card.type == com.example.myapplication.data.algorithm.PuzzleOperationType.SHIFT ||
                                    card.type == com.example.myapplication.data.algorithm.PuzzleOperationType.INSERT
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = if (card.type == com.example.myapplication.data.algorithm.PuzzleOperationType.SHIFT) "Held Key:" else "Key to insert:",
                                            color = TextMuted,
                                            fontSize = 12.sp
                                        )
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Purple)
                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text(card.keyValue.toString(), color = Color.White, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                if (card.type == com.example.myapplication.data.algorithm.PuzzleOperationType.COMPARE_BINARY) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("LEFT" to "Left", "FOUND" to "Found", "RIGHT" to "Right").forEach { (dec, lbl) ->
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(if (dec == "FOUND") Purple else Bg)
                                                    .border(1.dp, Color(0xFF303853), RoundedCornerShape(10.dp))
                                                    .clickable { viewModel.submitPuzzleBinaryDecision(dec) }
                                                    .padding(vertical = 10.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(lbl, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                    }
                                }
                                if (card.type == com.example.myapplication.data.algorithm.PuzzleOperationType.COMPARE ||
                                    card.type == com.example.myapplication.data.algorithm.PuzzleOperationType.COMPARE_ADJACENT ||
                                    card.type == com.example.myapplication.data.algorithm.PuzzleOperationType.COMPARE_PIVOT ||
                                    card.type == com.example.myapplication.data.algorithm.PuzzleOperationType.COMPARE_SEARCH
                                ) {
                                    val isBubble = card.type == com.example.myapplication.data.algorithm.PuzzleOperationType.COMPARE_ADJACENT
                                    val isQuick = card.type == com.example.myapplication.data.algorithm.PuzzleOperationType.COMPARE_PIVOT
                                    val isSearch = card.type == com.example.myapplication.data.algorithm.PuzzleOperationType.COMPARE_SEARCH
                                    val yesLabel = when {
                                        isSearch -> "Match Found"
                                        isQuick -> "Move Left"
                                        isBubble -> "Swap Required"
                                        else -> "Shift Required"
                                    }
                                    val noLabel = when {
                                        isSearch -> "Not a Match"
                                        isQuick -> "Keep Right"
                                        isBubble -> "No Swap"
                                        else -> "No Shift"
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(Purple)
                                                .clickable { viewModel.submitPuzzleCompare(true) }
                                                .padding(vertical = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(yesLabel, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(Bg)
                                                .border(1.dp, Color(0xFF303853), RoundedCornerShape(10.dp))
                                                .clickable { viewModel.submitPuzzleCompare(false) }
                                                .padding(vertical = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(noLabel, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }

                                if (showHint) {
                                    Text(text = "Hint: ${card.explanation}", color = Gold, fontSize = 12.sp)
                                }

                                if (feedback is PuzzleFeedback.Incorrect) {
                                    Text((feedback as PuzzleFeedback.Incorrect).message, color = Pink, fontSize = 13.sp)
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Bg)
                                            .border(1.dp, Color(0xFF303853), RoundedCornerShape(10.dp))
                                            .clickable { viewModel.toggleHint() }
                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Text("Hint", color = Gold, fontSize = 12.sp)
                                    }
                                    if (isIncorrectBox) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(Bg)
                                                .border(1.dp, Color(0xFF303853), RoundedCornerShape(10.dp))
                                                .clickable {
                                                    selectedDragIdx = -1
                                                    viewModel.retryStep()
                                                }
                                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                        ) {
                                            Text("Retry", color = TextSecondary, fontSize = 12.sp)
                                        }
                                    }
                                }
                            } else {
                                Text(
                                    text = "Complete the previous step to unlock this operation.",
                                    color = TextMuted,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
            }
        }

        AlgoQuestBottomBar(selectedTab = 0, onSelectTab = onSelectTab)
    }
}
