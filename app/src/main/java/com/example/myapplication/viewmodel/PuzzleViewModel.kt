package com.example.myapplication.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.algorithm.AlgorithmType
import com.example.myapplication.data.algorithm.InputValidator
import com.example.myapplication.data.algorithm.InsertionSortPuzzleEngine
import com.example.myapplication.data.algorithm.PuzzleCard
import com.example.myapplication.data.algorithm.ValidationResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class PuzzleFeedback {
    object None : PuzzleFeedback()
    data class Correct(val message: String) : PuzzleFeedback()
    data class Incorrect(val message: String) : PuzzleFeedback()
}

class PuzzleViewModel(application: Application) : AndroidViewModel(application) {
    val availableAlgorithms = listOf(
        "insertion-sort" to "Insertion Sort",
        "bubble-sort" to "Bubble Sort",
        "selection-sort" to "Selection Sort",
        "merge-sort" to "Merge Sort",
        "quick-sort" to "Quick Sort",
        "heap-sort" to "Heap Sort",
        "counting-sort" to "Counting Sort",
        "search_linear" to "Linear Search",
        "search_binary" to "Binary Search",
        "search_jump" to "Jump Search",
        "search_interpolation" to "Interpolation Search",
        "string_traversal" to "String Traversal",
        "string_reversal" to "String Reversal",
        "string_palindrome" to "String Palindrome",
        "string_anagram" to "String Anagram",
        "string_pattern_matching" to "Pattern Matching",
        "ll_singly" to "Singly Linked List",
        "ll_doubly" to "Doubly Linked List",
        "ll_circular" to "Circular Linked List",
        "ll_insertion_deletion" to "LL Insert/Delete",
        "ll_reversal" to "LL Reversal",
        "stack_operations" to "Stack Ops",
        "stack_push_pop" to "Stack Pointer",
        "stack_infix_postfix" to "Infix → Postfix",
        "stack_balanced_parentheses" to "Balanced Brackets",
        "stack_applications" to "Next Greater",
        "queue_simple" to "Simple Queue",
        "queue_circular" to "Circular Queue",
        "queue_priority" to "Priority Queue",
        "queue_deque" to "Deque",
        "rec_intro" to "Recursion Intro",
        "rec_factorial" to "Factorial",
        "rec_fibonacci" to "Fibonacci",
        "rec_binary_search" to "Rec Binary Search",
        "rec_tower_of_hanoi" to "Tower of Hanoi",
        "tree_binary" to "Binary Tree",
        "tree_bst" to "BST Search",
        "tree_traversal" to "Tree BFS",
        "tree_inorder" to "Inorder (LNR)",
        "tree_preorder" to "Preorder (NLR)",
        "tree_postorder" to "Postorder (LRN)",
        "tree_avl" to "AVL Rotation",
        "graph_representation" to "Adjacency List",
        "graph_bfs" to "Graph BFS",
        "graph_dfs" to "Graph DFS",
        "graph_shortest_path" to "Shortest Path",
        "graph_dijkstra" to "Dijkstra",
        "graph_mst" to "Kruskal MST",
        "adv_greedy" to "Fractional Knapsack",
        "adv_dp" to "Dynamic Programming",
        "adv_backtracking" to "4-Queens",
        "adv_divide_conquer" to "D&C Merge",
        "adv_hashing" to "Hashing & Chaining",
        "adv_heap_pq" to "Binary Heap"
    )
    private val _selectedAlgId = MutableStateFlow("insertion-sort")
    val selectedAlgId: StateFlow<String> = _selectedAlgId.asStateFlow()

    private val _arrayInput = MutableStateFlow("5, 10, 7, 9")
    val arrayInput: StateFlow<String> = _arrayInput.asStateFlow()

    private val _inputError = MutableStateFlow<String?>(null)
    val inputError: StateFlow<String?> = _inputError.asStateFlow()

    private val _cards = MutableStateFlow<List<InsertionSortPuzzleEngine.InsertionSortOp>>(emptyList())
    val cards: StateFlow<List<InsertionSortPuzzleEngine.InsertionSortOp>> = _cards.asStateFlow()

    private val _currentIndex = MutableStateFlow(0)
    val currentIndex: StateFlow<Int> = _currentIndex.asStateFlow()

    private val _workingArray = MutableStateFlow<List<Int?>>(emptyList())
    val workingArray: StateFlow<List<Int?>> = _workingArray.asStateFlow()

    private val _feedback = MutableStateFlow<PuzzleFeedback>(PuzzleFeedback.None)
    val feedback: StateFlow<PuzzleFeedback> = _feedback.asStateFlow()

    private val _showHint = MutableStateFlow(false)
    val showHint: StateFlow<Boolean> = _showHint.asStateFlow()

    private val _attempts = MutableStateFlow(0)
    val attempts: StateFlow<Int> = _attempts.asStateFlow()

    private val _score = MutableStateFlow(0)
    val score: StateFlow<Int> = _score.asStateFlow()

    private val _isCompleted = MutableStateFlow(false)
    val isCompleted: StateFlow<Boolean> = _isCompleted.asStateFlow()

    private val _stepUnlocked = MutableStateFlow(false)
    val stepUnlocked: StateFlow<Boolean> = _stepUnlocked.asStateFlow()

    // Learn stage state
    val learnSpeedOptions = listOf(
        "0.25x" to 4800L,
        "0.5x" to 2600L,
        "1x" to 1400L,
        "1.5x" to 950L,
        "2x" to 700L
    )
    private val _learnSteps = MutableStateFlow(InsertionSortPuzzleEngine.generate(listOf(5, 10, 7, 9)))
    val learnSteps: StateFlow<List<PuzzleCard>> = _learnSteps.asStateFlow()

    private val _learnIdx = MutableStateFlow(0)
    val learnIdx: StateFlow<Int> = _learnIdx.asStateFlow()

    private val _learnPlaying = MutableStateFlow(false)
    val learnPlaying: StateFlow<Boolean> = _learnPlaying.asStateFlow()

    private val _learnSpeedIdx = MutableStateFlow(2) // 1x default
    val learnSpeedIdx: StateFlow<Int> = _learnSpeedIdx.asStateFlow()

    private val _learnReplayKey = MutableStateFlow(0)
    val learnReplayKey: StateFlow<Int> = _learnReplayKey.asStateFlow()

    private var learnPlaybackJob: Job? = null

    // Stage 3: Final Challenge state
    private val _challengeArray = MutableStateFlow<List<Int>>(emptyList())
    val challengeArray: StateFlow<List<Int>> = _challengeArray.asStateFlow()

    private val _challengeCards = MutableStateFlow<List<InsertionSortPuzzleEngine.InsertionSortOp>>(emptyList())
    val challengeCards: StateFlow<List<InsertionSortPuzzleEngine.InsertionSortOp>> = _challengeCards.asStateFlow()

    private val _challengeIndex = MutableStateFlow(0)
    val challengeIndex: StateFlow<Int> = _challengeIndex.asStateFlow()

    private val _challengeWorkingArray = MutableStateFlow<List<Int?>>(emptyList())
    val challengeWorkingArray: StateFlow<List<Int?>> = _challengeWorkingArray.asStateFlow()

    private val _challengeFeedback = MutableStateFlow<PuzzleFeedback>(PuzzleFeedback.None)
    val challengeFeedback: StateFlow<PuzzleFeedback> = _challengeFeedback.asStateFlow()

    private val _challengeAttempts = MutableStateFlow(0)
    val challengeAttempts: StateFlow<Int> = _challengeAttempts.asStateFlow()

    private val _challengeScore = MutableStateFlow(0)
    val challengeScore: StateFlow<Int> = _challengeScore.asStateFlow()

    private val _challengeMistakes = MutableStateFlow<List<String>>(emptyList())
    val challengeMistakes: StateFlow<List<String>> = _challengeMistakes.asStateFlow()

    private val _challengeUnlocked = MutableStateFlow(false)
    val challengeUnlocked: StateFlow<Boolean> = _challengeUnlocked.asStateFlow()

    private val _challengeCompleted = MutableStateFlow(false)
    val challengeCompleted: StateFlow<Boolean> = _challengeCompleted.asStateFlow()

    init {
        generatePuzzles()
        startNewChallenge()
    }

    fun onArrayInputChanged(text: String) {
        _arrayInput.value = text
        val res = InputValidator.validate(text, null, AlgorithmType.BUBBLE_SORT, autoSortIfRequired = false)
        _inputError.value = (res as? ValidationResult.Error)?.message
        // Clear stale puzzle state when input changes
        _cards.value = emptyList()
        _workingArray.value = emptyList()
        _currentIndex.value = 0
        _feedback.value = PuzzleFeedback.None
        _showHint.value = false
        _isCompleted.value = false
        _stepUnlocked.value = false
    }

    private fun generateOpsForSelected(input: List<Int>): List<InsertionSortPuzzleEngine.InsertionSortOp> {
        return when (_selectedAlgId.value) {
            "bubble-sort" -> InsertionSortPuzzleEngine.generateBubbleSortOperations(input)
            "selection-sort" -> InsertionSortPuzzleEngine.generateSelectionSortOperations(input)
            "merge-sort" -> InsertionSortPuzzleEngine.generateMergeSortOperations(input)
            "quick-sort" -> InsertionSortPuzzleEngine.generateQuickSortOperations(input)
            "heap-sort" -> InsertionSortPuzzleEngine.generateHeapSortOperations(input)
            "counting-sort" -> InsertionSortPuzzleEngine.generateCountingSortOperations(input)
            "search_linear" -> InsertionSortPuzzleEngine.generateLinearSearchOperations(input, 7)
            "search_binary" -> InsertionSortPuzzleEngine.generateBinarySearchOperations(input, 7)
            "search_jump" -> InsertionSortPuzzleEngine.generateJumpSearchOperations(input, 7)
            "search_interpolation" -> InsertionSortPuzzleEngine.generateInterpolationSearchOperations(input, 7)
            "ll_singly" -> InsertionSortPuzzleEngine.generateSinglyLinkedListOperations(input)
            "ll_doubly" -> InsertionSortPuzzleEngine.generateDoublyLinkedListOperations(input)
            "ll_circular" -> InsertionSortPuzzleEngine.generateCircularLinkedListOperations(input)
            "ll_insertion_deletion" -> InsertionSortPuzzleEngine.generateLinkedListInsertionDeletionOperations(input)
            "ll_reversal" -> InsertionSortPuzzleEngine.generateLinkedListReversalOperations(input)
            "stack_operations" -> InsertionSortPuzzleEngine.generateStackOperations(input)
            "stack_push_pop" -> InsertionSortPuzzleEngine.generateStackPushPopOperations(input)
            "stack_applications" -> InsertionSortPuzzleEngine.generateNextGreaterElementOperations(input)
            "queue_simple" -> InsertionSortPuzzleEngine.generateSimpleQueueOperations(input)
            "queue_circular" -> InsertionSortPuzzleEngine.generateCircularQueueOperations(input)
            "queue_priority" -> InsertionSortPuzzleEngine.generatePriorityQueueOperations(input)
            "queue_deque" -> InsertionSortPuzzleEngine.generateDequeOperations(input)
            "rec_intro" -> InsertionSortPuzzleEngine.generateRecursionIntroOperations(input.firstOrNull() ?: 3)
            "rec_factorial" -> InsertionSortPuzzleEngine.generateFactorialOperations(input.firstOrNull() ?: 4)
            "rec_fibonacci" -> InsertionSortPuzzleEngine.generateFibonacciOperations(input.firstOrNull() ?: 4)
            "rec_binary_search" -> InsertionSortPuzzleEngine.generateRecursiveBinarySearchOperations(input, 12)
            "rec_tower_of_hanoi" -> InsertionSortPuzzleEngine.generateTowerOfHanoiOperations(input.firstOrNull() ?: 3)
            "tree_binary" -> InsertionSortPuzzleEngine.generateBinaryTreeAnatomyOperations(input)
            "tree_bst" -> InsertionSortPuzzleEngine.generateBstSearchOperations(input, 15)
            "tree_traversal" -> InsertionSortPuzzleEngine.generateTreeLevelOrderOperations(input)
            "tree_inorder" -> InsertionSortPuzzleEngine.generateTreeInorderOperations(input)
            "tree_preorder" -> InsertionSortPuzzleEngine.generateTreePreorderOperations(input)
            "tree_postorder" -> InsertionSortPuzzleEngine.generateTreePostorderOperations(input)
            "tree_avl" -> InsertionSortPuzzleEngine.generateAvlRightRotationOperations(input)
            "graph_representation" -> InsertionSortPuzzleEngine.generateGraphRepresentationOperations(input)
            "graph_bfs" -> InsertionSortPuzzleEngine.generateGraphBfsOperations()
            "graph_dfs" -> InsertionSortPuzzleEngine.generateGraphDfsOperations()
            "graph_shortest_path" -> InsertionSortPuzzleEngine.generateGraphShortestPathOperations(4)
            "graph_dijkstra" -> InsertionSortPuzzleEngine.generateDijkstraOperations()
            "graph_mst" -> InsertionSortPuzzleEngine.generateKruskalMstOperations()
            "adv_greedy" -> InsertionSortPuzzleEngine.generateFractionalKnapsackOperations()
            "adv_dp" -> InsertionSortPuzzleEngine.generateDpOperations(input.firstOrNull() ?: 5)
            "adv_backtracking" -> InsertionSortPuzzleEngine.generateFourQueensOperations()
            "adv_divide_conquer" -> InsertionSortPuzzleEngine.generateDivideConquerMergeOperations(input)
            "adv_hashing" -> InsertionSortPuzzleEngine.generateHashingOperations(input)
            "adv_heap_pq" -> InsertionSortPuzzleEngine.generateBinaryHeapArrayOperations(input)
            else -> InsertionSortPuzzleEngine.generateOperations(input)
        }
    }

    fun selectAlgorithm(algId: String) {
        if (_selectedAlgId.value == algId) return
        _selectedAlgId.value = algId
        pauseLearn()
        _learnIdx.value = 0
        val defaultDemo = listOf(5, 10, 7, 9)
        _learnSteps.value = when (algId) {
            "bubble-sort" -> InsertionSortPuzzleEngine.generateBubbleSortOperations(defaultDemo)
                .mapIndexed { idx, op ->
                    PuzzleCard(
                        id = op.id,
                        algorithmId = algId,
                        stepNumber = idx + 1,
                        operationType = op.type,
                        title = op.title,
                        prompt = op.prompt,
                        beforeArray = op.array.filterNotNull(),
                        expectedArray = (op.expectedArray ?: op.array).filterNotNull(),
                        keyIndex = op.fromIndex ?: 0,
                        keyValue = op.keyValue,
                        targetIndex = op.toIndex ?: 0,
                        sortedBoundary = 0,
                        explanation = op.explanation,
                        hint = ""
                    )
                }
            "selection-sort" -> InsertionSortPuzzleEngine.generateSelectionSortOperations(defaultDemo)
                .mapIndexed { idx, op ->
                    PuzzleCard(
                        id = op.id,
                        algorithmId = algId,
                        stepNumber = idx + 1,
                        operationType = op.type,
                        title = op.title,
                        prompt = op.prompt,
                        beforeArray = op.array.filterNotNull(),
                        expectedArray = (op.expectedArray ?: op.array).filterNotNull(),
                        keyIndex = op.fromIndex ?: (op.targetIndex ?: 0),
                        keyValue = op.keyValue,
                        targetIndex = op.toIndex ?: (op.targetIndex ?: 0),
                        sortedBoundary = 0,
                        explanation = op.explanation,
                        hint = ""
                    )
                }
            "merge-sort" -> InsertionSortPuzzleEngine.generateMergeSortOperations(defaultDemo)
                .mapIndexed { idx, op ->
                    PuzzleCard(
                        id = op.id,
                        algorithmId = algId,
                        stepNumber = idx + 1,
                        operationType = op.type,
                        title = op.title,
                        prompt = op.prompt,
                        beforeArray = op.array.filterNotNull(),
                        expectedArray = (op.expectedArray ?: op.array).filterNotNull(),
                        keyIndex = op.targetIndex ?: 0,
                        keyValue = op.keyValue,
                        targetIndex = op.targetIndex ?: 0,
                        sortedBoundary = 0,
                        explanation = op.explanation,
                        hint = ""
                    )
                }
            "quick-sort" -> InsertionSortPuzzleEngine.generateQuickSortOperations(defaultDemo)
                .mapIndexed { idx, op ->
                    PuzzleCard(
                        id = op.id,
                        algorithmId = algId,
                        stepNumber = idx + 1,
                        operationType = op.type,
                        title = op.title,
                        prompt = op.prompt,
                        beforeArray = op.array.filterNotNull(),
                        expectedArray = (op.expectedArray ?: op.array).filterNotNull(),
                        keyIndex = op.fromIndex ?: (op.targetIndex ?: 0),
                        keyValue = op.keyValue,
                        targetIndex = op.toIndex ?: (op.targetIndex ?: 0),
                        sortedBoundary = 0,
                        explanation = op.explanation,
                        hint = ""
                    )
                }
            else -> InsertionSortPuzzleEngine.generate(defaultDemo)
        }
        generatePuzzles()
        startNewChallenge()
    }

    fun generatePuzzles() {
        if (_selectedAlgId.value == "string_traversal" ||
            _selectedAlgId.value == "string_reversal" ||
            _selectedAlgId.value == "string_palindrome" ||
            _selectedAlgId.value == "stack_infix_postfix" ||
            _selectedAlgId.value == "stack_balanced_parentheses"
        ) {
            val text = _arrayInput.value.trim()
            if (text.isEmpty() || text.length > 16) {
                _inputError.value = if (text.isEmpty()) "Please enter a non-empty string (e.g. HELLO)." else "Maximum 16 characters."
                _cards.value = emptyList()
                _workingArray.value = emptyList()
                return
            }
            _inputError.value = null
            val generated = when (_selectedAlgId.value) {
                "string_traversal" -> InsertionSortPuzzleEngine.generateStringTraversalOperations(text)
                "string_reversal" -> InsertionSortPuzzleEngine.generateStringReversalOperations(text)
                "stack_infix_postfix" -> InsertionSortPuzzleEngine.generateInfixToPostfixOperations(text)
                "stack_balanced_parentheses" -> InsertionSortPuzzleEngine.generateBalancedParenthesesOperations(text)
                else -> InsertionSortPuzzleEngine.generateStringPalindromeOperations(text)
            }
            _cards.value = generated
            _currentIndex.value = 0
            _workingArray.value = generated.firstOrNull()?.array ?: emptyList()
            _feedback.value = PuzzleFeedback.None
            _showHint.value = false
            _attempts.value = 0
            _score.value = 0
            _isCompleted.value = generated.isEmpty()
            _stepUnlocked.value = false
            return
        }
        if (_selectedAlgId.value == "string_anagram" || _selectedAlgId.value == "string_pattern_matching") {
            val parts = _arrayInput.value.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            if (parts.size != 2) {
                _inputError.value = if (_selectedAlgId.value == "string_pattern_matching") {
                    "Enter text and pattern separated by a comma (e.g. ABABCABAB, ABAB)."
                } else {
                    "Enter two strings separated by a comma (e.g. LISTEN, SILENT)."
                }
                _cards.value = emptyList()
                _workingArray.value = emptyList()
                return
            }
            _inputError.value = null
            val generated = if (_selectedAlgId.value == "string_pattern_matching") {
                InsertionSortPuzzleEngine.generateStringPatternMatchingOperations(parts[0], parts[1])
            } else {
                InsertionSortPuzzleEngine.generateStringAnagramOperations(parts[0], parts[1])
            }
            _cards.value = generated
            _currentIndex.value = 0
            _workingArray.value = generated.firstOrNull()?.array ?: emptyList()
            _feedback.value = PuzzleFeedback.None
            _showHint.value = false
            _attempts.value = 0
            _score.value = 0
            _isCompleted.value = generated.isEmpty()
            _stepUnlocked.value = false
            return
        }
        val res = InputValidator.validate(_arrayInput.value, null, AlgorithmType.BUBBLE_SORT, autoSortIfRequired = false)
        when (res) {
            is ValidationResult.Error -> {
                _inputError.value = res.message
                _cards.value = emptyList()
                _workingArray.value = emptyList()
            }
            is ValidationResult.Success -> {
                _inputError.value = null
                val generated = generateOpsForSelected(res.array)
                _cards.value = generated
                _currentIndex.value = 0
                _workingArray.value = generated.firstOrNull()?.array ?: res.array
                _feedback.value = PuzzleFeedback.None
                _showHint.value = false
                _attempts.value = 0
                _score.value = 0
                _isCompleted.value = generated.isEmpty()
                _stepUnlocked.value = false
            }
        }
    }

    fun submitPuzzleSelectKey(selectedIdx: Int) {
        val op = _cards.value.getOrNull(_currentIndex.value) ?: return
        if (_isCompleted.value) return
        _attempts.value += 1
        if (selectedIdx == op.targetIndex) {
            advancePuzzleStep()
        } else {
            val msg = if (op.type == com.example.myapplication.data.algorithm.PuzzleOperationType.SELECT_MIN) {
                "Not quite! Select the minimum element in the unsorted portion."
            } else {
                "Not quite! Select the first unsorted element (index ${op.targetIndex})."
            }
            _feedback.value = PuzzleFeedback.Incorrect(msg)
        }
    }

    fun submitPuzzleCompare(shiftRequired: Boolean) {
        val op = _cards.value.getOrNull(_currentIndex.value) ?: return
        if (_isCompleted.value) return
        _attempts.value += 1
        if (shiftRequired == op.expectedShiftRequired) {
            advancePuzzleStep()
        } else {
            _feedback.value = PuzzleFeedback.Incorrect("Incorrect comparison decision. Check the two highlighted values!")
        }
    }

    fun submitPuzzleShift(fromIndex: Int, toIndex: Int) {
        val op = _cards.value.getOrNull(_currentIndex.value) ?: return
        if (_isCompleted.value) return
        _attempts.value += 1
        if (fromIndex == op.fromIndex && toIndex == op.toIndex) {
            advancePuzzleStep()
        } else {
            _feedback.value = PuzzleFeedback.Incorrect("Move the highlighted element one position to the right.")
        }
    }

    fun submitPuzzleInsert(targetIndex: Int) {
        val op = _cards.value.getOrNull(_currentIndex.value) ?: return
        if (_isCompleted.value) return
        _attempts.value += 1
        if (targetIndex == op.targetIndex) {
            advancePuzzleStep()
        } else {
            _feedback.value = PuzzleFeedback.Incorrect("Place the held key into the EMPTY slot.")
        }
    }

    private fun advancePuzzleStep() {
        _score.value += 100
        _feedback.value = PuzzleFeedback.None
        _showHint.value = false
        val nextIdx = _currentIndex.value + 1
        if (nextIdx >= _cards.value.size) {
            _isCompleted.value = true
            _workingArray.value = _cards.value.lastOrNull()?.expectedArray ?: _workingArray.value
        } else {
            _currentIndex.value = nextIdx
            _workingArray.value = _cards.value[nextIdx].array
        }
    }

    fun submitPuzzleBinaryDecision(decision: String) {
        val op = _cards.value.getOrNull(_currentIndex.value) ?: return
        if (_isCompleted.value) return
        _attempts.value += 1
        if (decision == op.expectedDecision) {
            advancePuzzleStep()
        } else {
            _feedback.value = PuzzleFeedback.Incorrect("Check whether mid is <, ==, or > target!")
        }
    }

    fun submitChallengeBinaryDecision(decision: String) {
        val op = _challengeCards.value.getOrNull(_challengeIndex.value) ?: return
        if (_challengeUnlocked.value || _challengeCompleted.value) return
        _challengeAttempts.value += 1
        if (decision == op.expectedDecision) {
            _challengeScore.value += 100
            _challengeUnlocked.value = true
            _challengeFeedback.value = PuzzleFeedback.Correct(op.explanation)
        } else {
            _challengeMistakes.value = _challengeMistakes.value + "${op.title}: ${op.explanation}"
            _challengeFeedback.value = PuzzleFeedback.Incorrect("Check whether mid is <, ==, or > target!")
        }
    }

    fun retryStep() {
        val op = _cards.value.getOrNull(_currentIndex.value) ?: return
        _workingArray.value = op.array
        _feedback.value = PuzzleFeedback.None
    }

    fun toggleHint() {
        _showHint.value = !_showHint.value
    }

    // Learn stage controls
    fun setLearnSpeed(speedIdx: Int) {
        if (speedIdx !in learnSpeedOptions.indices) return
        _learnSpeedIdx.value = speedIdx
        if (_learnPlaying.value) {
            startLearnPlayback()
        }
    }

    fun toggleLearnPlayPause() {
        if (_learnPlaying.value) {
            pauseLearn()
        } else {
            if (_learnIdx.value < _learnSteps.value.size - 1) {
                _learnPlaying.value = true
                startLearnPlayback()
            }
        }
    }

    fun pauseLearn() {
        learnPlaybackJob?.cancel()
        learnPlaybackJob = null
        _learnPlaying.value = false
    }

    private fun startLearnPlayback() {
        learnPlaybackJob?.cancel()
        learnPlaybackJob = viewModelScope.launch {
            val delayMs = learnSpeedOptions[_learnSpeedIdx.value].second
            delay(delayMs)
            val next = (_learnIdx.value + 1).coerceAtMost((_learnSteps.value.size - 1).coerceAtLeast(0))
            _learnIdx.value = next
            // Auto-pause after each operation so the student can study the explanation
            _learnPlaying.value = false
        }
    }

    fun learnNextStep() {
        pauseLearn()
        val maxIdx = (_learnSteps.value.size - 1).coerceAtLeast(0)
        if (_learnIdx.value < maxIdx) {
            _learnIdx.value += 1
        }
    }

    fun learnPreviousStep() {
        pauseLearn()
        if (_learnIdx.value > 0) {
            _learnIdx.value -= 1
        }
    }

    fun learnReplayStep() {
        pauseLearn()
        _learnReplayKey.value += 1
    }

    fun learnReset() {
        pauseLearn()
        _learnIdx.value = 0
    }

    // Stage 3: Final Challenge controls
    fun startNewChallenge() {
        val prev = _challengeArray.value
        var candidate: List<Int>
        var guard = 0
        do {
            val mode = kotlin.random.Random.nextInt(5)
            candidate = when (mode) {
                0 -> List(5) { kotlin.random.Random.nextInt(1, 25) } // unique/random
                1 -> { // duplicates
                    val a = kotlin.random.Random.nextInt(1, 15)
                    val b = kotlin.random.Random.nextInt(1, 15)
                    listOf(a, b, a, kotlin.random.Random.nextInt(1, 15), b)
                }
                2 -> List(5) { kotlin.random.Random.nextInt(-10, 15) } // negatives
                3 -> List(5) { kotlin.random.Random.nextInt(1, 20) }.sorted() // sorted
                else -> List(5) { kotlin.random.Random.nextInt(1, 20) }.sortedDescending() // reverse-sorted
            }
            guard++
        } while (candidate == prev && guard < 10)

        val generated = generateOpsForSelected(candidate)
        _challengeArray.value = candidate
        _challengeCards.value = generated
        _challengeIndex.value = 0
        _challengeWorkingArray.value = generated.firstOrNull()?.array ?: candidate
        _challengeFeedback.value = PuzzleFeedback.None
        _challengeAttempts.value = 0
        _challengeScore.value = 0
        _challengeMistakes.value = emptyList()
        _challengeUnlocked.value = false
        _challengeCompleted.value = generated.isEmpty()
    }

    fun submitChallengeSelectKey(selectedIdx: Int) {
        val op = _challengeCards.value.getOrNull(_challengeIndex.value) ?: return
        if (_challengeUnlocked.value || _challengeCompleted.value) return
        _challengeAttempts.value += 1
        if (selectedIdx == op.targetIndex) {
            _challengeScore.value += 100
            _challengeUnlocked.value = true
            _challengeFeedback.value = PuzzleFeedback.Correct(op.explanation)
        } else {
            _challengeMistakes.value = _challengeMistakes.value + "${op.title}: ${op.explanation}"
            val msg = if (op.type == com.example.myapplication.data.algorithm.PuzzleOperationType.SELECT_MIN) {
                "Not quite! Select the minimum element in the unsorted portion."
            } else {
                "Not quite! Select the first unsorted element."
            }
            _challengeFeedback.value = PuzzleFeedback.Incorrect(msg)
        }
    }

    fun submitChallengeCompare(shiftRequired: Boolean) {
        val op = _challengeCards.value.getOrNull(_challengeIndex.value) ?: return
        if (_challengeUnlocked.value || _challengeCompleted.value) return
        _challengeAttempts.value += 1
        if (shiftRequired == op.expectedShiftRequired) {
            _challengeScore.value += 100
            _challengeUnlocked.value = true
            _challengeFeedback.value = PuzzleFeedback.Correct(op.explanation)
        } else {
            _challengeMistakes.value = _challengeMistakes.value + "${op.title}: ${op.explanation}"
            _challengeFeedback.value = PuzzleFeedback.Incorrect("Incorrect comparison decision. Try again!")
        }
    }

    fun submitChallengeShift(fromIndex: Int, toIndex: Int) {
        val op = _challengeCards.value.getOrNull(_challengeIndex.value) ?: return
        if (_challengeUnlocked.value || _challengeCompleted.value) return
        _challengeAttempts.value += 1
        if (fromIndex == op.fromIndex && toIndex == op.toIndex && op.expectedArray != null) {
            _challengeWorkingArray.value = op.expectedArray
            _challengeScore.value += 100
            _challengeUnlocked.value = true
            _challengeFeedback.value = PuzzleFeedback.Correct(op.explanation)
        } else {
            _challengeMistakes.value = _challengeMistakes.value + "${op.title}: ${op.explanation}"
            _challengeFeedback.value = PuzzleFeedback.Incorrect("Move the highlighted element one position to the right.")
        }
    }

    fun submitChallengeInsert(targetIndex: Int) {
        val op = _challengeCards.value.getOrNull(_challengeIndex.value) ?: return
        if (_challengeUnlocked.value || _challengeCompleted.value) return
        _challengeAttempts.value += 1
        if (targetIndex == op.targetIndex && op.expectedArray != null) {
            _challengeWorkingArray.value = op.expectedArray
            _challengeScore.value += 100
            _challengeUnlocked.value = true
            _challengeFeedback.value = PuzzleFeedback.Correct(op.explanation)
        } else {
            _challengeMistakes.value = _challengeMistakes.value + "${op.title}: ${op.explanation}"
            _challengeFeedback.value = PuzzleFeedback.Incorrect("Place the held key into the EMPTY slot.")
        }
    }

    fun retryChallengeStep() {
        val op = _challengeCards.value.getOrNull(_challengeIndex.value) ?: return
        _challengeWorkingArray.value = op.array
        _challengeFeedback.value = PuzzleFeedback.None
    }

    fun nextChallengeStep() {
        if (!_challengeUnlocked.value) return
        val nextIdx = _challengeIndex.value + 1
        if (nextIdx >= _challengeCards.value.size) {
            _challengeCompleted.value = true
        } else {
            _challengeIndex.value = nextIdx
            _challengeWorkingArray.value = _challengeCards.value[nextIdx].array
            _challengeFeedback.value = PuzzleFeedback.None
            _challengeUnlocked.value = false
        }
    }
}
