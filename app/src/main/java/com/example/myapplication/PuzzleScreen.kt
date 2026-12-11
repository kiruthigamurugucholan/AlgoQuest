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
import androidx.compose.runtime.mutableStateOf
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
    var isCatalogueOpen by remember { mutableStateOf(false) }
    var expandedCatId by remember { mutableStateOf("sorting") }
    var selectedDragIdx by remember { mutableIntStateOf(-1) }
    var selectedChallengeDragIdx by remember { mutableIntStateOf(-1) }

    val availableMap = remember { viewModel.availableAlgorithms.toMap() }
    val idMap = remember {
        mapOf(
            "sort_insertion" to "insertion-sort",
            "sort_bubble" to "bubble-sort",
            "sort_selection" to "selection-sort",
            "sort_merge" to "merge-sort",
            "sort_quick" to "quick-sort",
            "sort_heap" to "heap-sort",
            "sort_counting" to "counting-sort"
        )
    }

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

            // Collapsible Category-Based Puzzle Catalogue (12 DSA Categories)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardBg)
                    .border(1.dp, Color(0xFF303853), RoundedCornerShape(14.dp))
                    .padding(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isCatalogueOpen = !isCatalogueOpen },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Puzzle Catalogue", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = availableMap[selectedAlgId] ?: selectedAlgId,
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = if (isCatalogueOpen) "Hide ▲" else "Browse 12 Categories ▼",
                            color = PurpleLight,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (isCatalogueOpen) {
                        com.example.myapplication.data.repository.DsaTopicCatalogueRepository.categories.forEach { cat ->
                            val subs = com.example.myapplication.data.repository.DsaTopicCatalogueRepository.subtopics
                                .filter { it.categoryId == cat.id }
                            val isCatOpen = expandedCatId == cat.id
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Bg)
                                    .border(1.dp, Color(0xFF303853), RoundedCornerShape(10.dp))
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { expandedCatId = if (isCatOpen) "" else cat.id },
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${cat.name} (${subs.size})",
                                        color = if (isCatOpen) Cyan else TextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = if (isCatOpen) "−" else "+",
                                        color = PurpleLight,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (isCatOpen) {
                                    subs.forEach { sub ->
                                        val genId = idMap[sub.id] ?: sub.id
                                        val isAvailable = availableMap.containsKey(genId)
                                        val isSelected = selectedAlgId == genId
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSelected) Purple else Color.Transparent)
                                                .clickable(enabled = isAvailable) {
                                                    viewModel.selectAlgorithm(genId)
                                                    isCatalogueOpen = false
                                                }
                                                .padding(horizontal = 10.dp, vertical = 7.dp)
                                        ) {
                                            Text(
                                                text = sub.title,
                                                color = when {
                                                    isSelected -> Color.White
                                                    isAvailable -> TextSecondary
                                                    else -> TextMuted.copy(alpha = 0.5f)
                                                },
                                                fontSize = 12.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                            )
                                        }
                                    }
                                }
                            }
                        }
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
                            "string_traversal" -> "What is String Traversal?" to "String Traversal visits each character sequentially from index 0 to n - 1. Time: O(n), Auxiliary Space: O(1)."
                            "string_reversal" -> "What is String Reversal?" to "String Reversal uses two pointers (left at 0, right at n - 1) and swaps characters inward until they meet. Time: O(n), Space: O(1) in-place."
                            "string_palindrome" -> "What is String Palindrome?" to "A palindrome reads the same forward and backward. Two pointers compare characters inward from 0 and n - 1. Time: O(n), Auxiliary Space: O(1)."
                            "string_anagram" -> "What is String Anagram?" to "Two strings are anagrams if they have identical character frequencies regardless of order. Count and compare frequencies (case-sensitive). Time: O(n), Space: O(k)."
                            "string_pattern_matching" -> "What is String Pattern Matching?" to "Naive Pattern Matching aligns a pattern of length m at each index 0..n-m in text of length n, comparing characters left to right. Time: O(n × m), Auxiliary Space: O(1)."
                            "ll_singly" -> "What is a Singly Linked List?" to "A Singly Linked List stores nodes with data and a next pointer. Traversal starts at head and follows next until NULL. Time: O(n), Space: O(1)."
                            "ll_doubly" -> "What is a Doubly Linked List?" to "A Doubly Linked List stores data, prev, and next pointers, supporting forward (head → tail) and backward (tail → head) traversal. Time: O(n), Space: O(1)."
                            "ll_circular" -> "What is a Circular Linked List?" to "A Circular Linked List links the last node back to head. Traversal starts at head and stops when returning to head. Time: O(n), Space: O(1)."
                            "ll_insertion_deletion" -> "What is LL Insertion & Deletion?" to "Linked List Insertion and Deletion rewire next pointers without shifting elements. Head: O(1), Middle/Tail: O(n)."
                            "ll_reversal" -> "What is Iterative LL Reversal?" to "Iterative Reversal uses prev (NULL), current (head), and next pointers to reverse each link in-place. Time: O(n), Auxiliary Space: O(1)."
                            "stack_operations" -> "What are Stack Operations?" to "A Stack is LIFO (Last In, First Out). PUSH adds to TOP, POP removes TOP, and PEEK reads TOP in O(1) time."
                            "stack_push_pop" -> "What is Push & Pop Pointer Mechanics?" to "TOP tracks the top index (-1 when empty). PUSH increments TOP; POP decrements TOP."
                            "stack_infix_postfix" -> "What is Infix to Postfix?" to "Converts infix expressions (e.g. A+B*C) to postfix using an operator stack based on precedence in O(n) time."
                            "stack_balanced_parentheses" -> "What is Balanced Parentheses?" to "Pushes opening brackets (, {, [ and pops matching ), }, ]. Balanced if all match and stack ends empty. Time: O(n), Space: O(n)."
                            "stack_applications" -> "What is Next Greater Element?" to "Uses a monotonic decreasing stack to find the first greater element to the right for each element (or -1). Time: O(n), Space: O(n)."
                            "queue_simple" -> "What is a Simple Queue?" to "A Simple Queue is FIFO: ENQUEUE adds at REAR, DEQUEUE removes from FRONT, and PEEK reads FRONT in O(1) time."
                            "queue_circular" -> "What is a Circular Queue?" to "A Circular Queue wraps around using (ptr + 1) % capacity to reuse freed slots. Empty: size == 0, Full: size == capacity."
                            "queue_priority" -> "What is a Priority Queue?" to "Removes elements by priority (smaller number = higher priority, FIFO tie-breaking). Array-based extraction/peek takes O(n) time."
                            "queue_deque" -> "What is a Deque?" to "A Double-Ended Queue supports insert/delete at both FRONT and REAR using (REAR + 1) % capacity and (FRONT - 1 + capacity) % capacity."
                            "rec_intro" -> "What is Recursion?" to "Recursion solves a problem by calling itself on smaller inputs until reaching a Base Case, pushing and popping stack frames."
                            "rec_factorial" -> "What is Factorial Recursion?" to "Computes n! = n × (n - 1)! down to base case 0! = 1, then unwinds the stack."
                            "rec_fibonacci" -> "What is Fibonacci Recursion?" to "Computes F(n) = F(n - 1) + F(n - 2) with F(0) = 0, F(1) = 1 in a branching call tree."
                            "rec_binary_search" -> "What is Recursive Binary Search?" to "Passes updated low and high bounds on the call stack, halving the sorted range each frame."
                            "rec_tower_of_hanoi" -> "What is Tower of Hanoi?" to "Moves 3 disks from Peg A to Peg C using Peg B in 7 moves without placing a larger disk on a smaller one."
                            "tree_binary" -> "What is a Binary Tree?" to "A Binary Tree has a root, internal nodes, leaves, and at most 2 children per node. Height (in nodes) is the longest root-to-leaf path."
                            "tree_bst" -> "What is BST Search?" to "A Binary Search Tree keeps smaller values left and larger values right, enabling O(h) search."
                            "tree_traversal" -> "What is Level-Order BFS?" to "Uses a queue to visit tree nodes level by level from left to right in O(n) time."
                            "tree_inorder" -> "What is Inorder Traversal?" to "Visits Left → Node → Right (LNR). On a BST, it produces sorted output."
                            "tree_preorder" -> "What is Preorder Traversal?" to "Visits Node → Left → Right (NLR) in top-down order."
                            "tree_postorder" -> "What is Postorder Traversal?" to "Visits Left → Right → Node (LRN) in bottom-up order."
                            "tree_avl" -> "What is AVL Right Rotation?" to "Fixes a Left-Left imbalance (BF = +2) by rotating right to restore balance."
                            "graph_representation" -> "What is an Adjacency List?" to "Stores each vertex with its list of neighbors. Undirected edges appear in both lists. Space: O(V + E)."
                            "graph_bfs" -> "What is Graph BFS?" to "Uses a queue and visited set to explore vertices level by level. Time: O(V + E), Space: O(V)."
                            "graph_dfs" -> "What is Graph DFS?" to "Explores as deep as possible along each branch before backtracking. Time: O(V + E), Space: O(V)."
                            "graph_shortest_path" -> "What is Unweighted Shortest Path?" to "Uses BFS with parent pointers to reconstruct the minimum-edge path from source to destination."
                            "graph_dijkstra" -> "What is Dijkstra's Algorithm?" to "Finds shortest paths with non-negative weights using greedy min-distance selection and edge relaxation."
                            "graph_mst" -> "What is Kruskal's MST?" to "Sorts edges by weight and uses Union-Find to add edges without cycles until V - 1 edges are chosen."
                            "adv_greedy" -> "What is Fractional Knapsack?" to "Sorts items by descending value/weight ratio, taking whole items and a fraction of the next item."
                            "adv_dp" -> "What is Dynamic Programming?" to "Stores overlapping subproblem results in a bottom-up table (Fibonacci & 0/1 Knapsack) to avoid recomputation."
                            "adv_backtracking" -> "What is 4-Queens Backtracking?" to "Places 4 queens on a 4×4 board, pruning column/diagonal conflicts and backtracking."
                            "adv_divide_conquer" -> "What is Divide & Conquer?" to "Splits an array recursively into halves and merges sorted subarrays in O(n log n) time."
                            "adv_hashing" -> "What is Hashing & Chaining?" to "Maps keys via key % tableSize and resolves collisions with linked-list chaining."
                            "adv_heap_pq" -> "What is a Binary Heap Array?" to "Stores a heap in a flat array with parent=(i-1)/2, left=2i+1, right=2i+2."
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
