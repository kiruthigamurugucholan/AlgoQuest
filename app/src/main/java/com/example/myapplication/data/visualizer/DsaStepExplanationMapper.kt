package com.example.myapplication.data.visualizer

import com.example.myapplication.data.model.visualizer.DsaVisualizerStep

/**
 * Structured educational explanation for a single DsaVisualizerStep.
 */
data class StepExplanation(
    val what: String,
    val why: String,
    val takeaway: String
)

/**
 * Maps a DsaVisualizerStep into a structured What / Why / Key Takeaway explanation
 * derived directly from the step's actual data and actionType.
 */
object DsaStepExplanationMapper {

    fun explain(subtopicId: String, step: DsaVisualizerStep): StepExplanation {
        val id = subtopicId.lowercase()
        return when {
            id in listOf("binary-search", "search_binary") -> explainBinarySearch(step)
            id in listOf("bubble-sort", "sort_bubble") -> explainBubbleSort(step)
            id in listOf("two-pointers", "array_two_pointers") -> explainTwoPointers(step)
            id.startsWith("prog_") -> explainFundamentals(id, step)
            id.startsWith("array_") -> explainArrayAndSlidingWindow(id, step)
            id.startsWith("search_") -> explainSearching(id, step)
            id.startsWith("sort_") -> explainSorting(id, step)
            id.startsWith("string_") -> explainString(id, step)
            id.startsWith("ll_") || id.contains("linked") -> explainLinkedList(step)
            id.startsWith("stack_") -> explainStack(step)
            id.startsWith("queue_") -> explainQueue(id, step)
            id.startsWith("rec_") -> explainRecursion(id, step)
            id.startsWith("tree_") -> explainTree(id, step)
            id.startsWith("graph_") -> explainGraph(id, step)
            id.startsWith("adv_") -> explainAdvanced(id, step)
            else -> explainGeneric(step)
        }
    }

    private fun explainBinarySearch(step: DsaVisualizerStep): StepExplanation {
        val action = step.actionType.trim().uppercase()
        val low = step.variables["low"]
        val mid = step.variables["mid"]
        val high = step.variables["high"]
        val foundIdx = step.variables["foundIndex"] ?: mid
        val target = step.targetValue ?: step.variables["target"]

        val isNotFound = action == "NOT_FOUND" ||
            step.title.contains("Not Found", ignoreCase = true) ||
            step.description.contains("not found", ignoreCase = true) ||
            step.description.contains("not present", ignoreCase = true)

        val isFoundStep = !isNotFound && (
            step.isFound ||
                action == "FOUND" ||
                step.variables.containsKey("foundIndex") ||
                step.title.contains("Found", ignoreCase = true)
            )

        val what = when {
            isFoundStep && target != null && foundIdx != null ->
                "The target value $target was found at index $foundIdx."
            else -> step.description.ifBlank { step.title }
        }

        val why = when {
            isFoundStep -> {
                val idxInfo = foundIdx?.let { " at index $it" } ?: ""
                "The middle element$idxInfo matched the target${target?.let { " ($it)" } ?: ""}, so the search terminated successfully."
            }
            action == "INIT" || (action == "PROCESS" && step.stepIndex == 0) -> {
                "Binary Search starts with the full sorted range${if (low != null && high != null) " [$low..$high]" else ""} so it can repeatedly check the midpoint."
            }
            action == "COMPARE" -> {
                "Checking the midpoint${mid?.let { " (index $it)" } ?: ""} lets Binary Search decide which half of the sorted array can be safely discarded."
            }
            action == "UPDATE" -> {
                "Because the sorted order guarantees the target cannot be in the discarded half, updating the search bounds eliminates half of the remaining elements."
            }
            isNotFound || action == "COMPLETE" -> {
                "The search interval became empty (low > high), proving the target is not present in the sorted array."
            }
            else -> {
                "Binary Search narrows the search space by comparing the midpoint against the target."
            }
        }

        val takeaway = when {
            isFoundStep -> "When arr[mid] == target, Binary Search returns the middle index in O(log n) time."
            isNotFound || action == "COMPLETE" -> "When low > high, Binary Search concludes the target is absent in O(log n) time."
            else -> "Every comparison cuts the remaining search space in half."
        }

        return StepExplanation(what = what, why = why, takeaway = takeaway)
    }

    private fun explainBubbleSort(step: DsaVisualizerStep): StepExplanation {
        val action = step.actionType.uppercase()
        val what = step.description.ifBlank { step.title }
        val sortedCount = step.sortedIndices.size

        val why = when {
            action == "COMPLETE" -> {
                "Every element has bubbled into its final sorted position, so no more passes or swaps are needed."
            }
            step.swappedIndices != null || action == "SWAP" -> {
                val pair = step.swappedIndices
                if (pair != null && pair.first in step.arrayElements.indices && pair.second in step.arrayElements.indices) {
                    val a = step.arrayElements[pair.first]
                    val b = step.arrayElements[pair.second]
                    "Adjacent elements ($a and $b) were out of order, so swapping them moves the larger value closer to the sorted suffix."
                } else {
                    "The two adjacent elements were out of order, so swapping them moves the larger value toward the end."
                }
            }
            action == "COMPARE" -> {
                "Bubble Sort compares adjacent pairs to check if the left element is larger than the right element."
            }
            action == "UPDATE" -> {
                if (sortedCount > 0) {
                    "The largest unsorted element has reached its final position, growing the sorted suffix to $sortedCount element(s)."
                } else {
                    "Completing a pass locks the largest remaining element at the end of the array."
                }
            }
            else -> {
                "Bubble Sort repeatedly compares adjacent elements and swaps them if they are in the wrong order."
            }
        }

        val takeaway = when {
            action == "COMPLETE" -> "Bubble Sort finishes in O(n^2) worst-case time and O(1) extra space."
            sortedCount > 0 -> "After each pass, the sorted suffix at the end grows by 1 element."
            else -> "Comparing and swapping adjacent pairs bubbles larger values to the right."
        }

        return StepExplanation(what = what, why = why, takeaway = takeaway)
    }

    private fun explainTwoPointers(step: DsaVisualizerStep): StepExplanation {
        val action = step.actionType.trim().uppercase()
        val what = step.description.ifBlank { step.title }
        val left = step.variables["left"]
        val right = step.variables["right"]
        val lInfo = step.variables["L"]
        val rInfo = step.variables["R"]
        val sumVal = step.variables["sum"]?.toIntOrNull()
        val targetVal = (step.variables["target"] ?: step.variables["targetSum"] ?: step.targetValue)?.toIntOrNull()
        val foundFlag = step.variables["found"]?.toBooleanStrictOrNull()

        val why = when {
            step.isFound || action == "FOUND" -> {
                "The sum of ${lInfo ?: "Left"} and ${rInfo ?: "Right"} equals the target (${targetVal ?: sumVal ?: ""}), so a valid pair has been found."
            }
            action == "INITIALIZE" || action == "INIT" -> {
                "Starting Left at index ${left ?: "0"} and Right at index ${right ?: "end"} of the sorted array lets us adjust the sum predictably by moving one pointer at a time."
            }
            action == "COMPARE" && sumVal != null && targetVal != null -> {
                when {
                    sumVal < targetVal ->
                        "Because $sumVal < $targetVal, the current sum is too small. Moving Left right increases the sum in a sorted array."
                    sumVal > targetVal ->
                        "Because $sumVal > $targetVal, the current sum is too large. Moving Right left decreases the sum in a sorted array."
                    else ->
                        "The sum $sumVal matches the target $targetVal."
                }
            }
            action == "COMPLETE" -> {
                if (foundFlag == true || step.title.contains("Found", ignoreCase = true)) {
                    "The target pair was found in a single O(N) pass without needing nested loops."
                } else {
                    "The Left and Right pointers crossed (left >= right) without finding a pair summing to ${targetVal ?: "the target"}."
                }
            }
            else -> {
                "Two Pointers evaluates the sum at Left and Right and moves one pointer inward based on how the sum compares to the target."
            }
        }

        val takeaway = when {
            step.isFound || action == "FOUND" || (action == "COMPLETE" && foundFlag == true) ->
                "On a sorted array, Two Pointers finds a target pair in O(N) time and O(1) space."
            action == "COMPLETE" ->
                "When Left and Right cross without a match, no pair in the sorted array sums to the target."
            else ->
                "Move Left right to increase the sum, or move Right left to decrease the sum."
        }

        return StepExplanation(what = what, why = why, takeaway = takeaway)
    }

    private fun explainFundamentals(subtopicId: String, step: DsaVisualizerStep): StepExplanation {
        val what = step.description.ifBlank { step.title }
        val why = when (subtopicId) {
            "prog_time_complexity", "prog_big_o" ->
                "Measuring how operations grow with input size n helps predict performance at scale."
            "prog_space_complexity" ->
                "Tracking auxiliary memory ensures the algorithm fits within memory constraints."
            else ->
                "Understanding how data is organized and processed is the foundation for choosing efficient algorithms."
        }
        val takeaway = "Big-O notation describes worst-case growth as input size n increases."
        return StepExplanation(what = what, why = why, takeaway = takeaway)
    }

    private fun explainArrayAndSlidingWindow(subtopicId: String, step: DsaVisualizerStep): StepExplanation {
        val action = step.actionType.trim().uppercase()
        val what = step.description.ifBlank { step.title }
        val why = when {
            subtopicId == "array_sliding_window" -> when (action) {
                "INITIALIZE", "INIT" -> "Sliding Window computes the initial window sum once so subsequent windows only add the entering element and subtract the leaving element."
                "UPDATE", "SLIDE" -> "Sliding the window by 1 avoids recomputing the entire window sum from scratch, keeping each step O(1)."
                "COMPLETE" -> "All contiguous windows of size k have been evaluated in a single O(N) pass."
                else -> "Sliding Window maintains a running aggregate over a fixed or dynamic subarray."
            }
            action == "INSERT" || subtopicId == "array_insertion" ->
                "Arrays store elements contiguously, so inserting at an index requires shifting subsequent elements right."
            action == "DELETE" || subtopicId == "array_deletion" ->
                "Deleting an element leaves a gap that must be closed by shifting subsequent elements left."
            else ->
                "Contiguous memory allows O(1) random access by index, while sequential traversal visits each element in O(N) time."
        }
        val takeaway = if (subtopicId == "array_sliding_window") {
            "Sliding Window reduces nested O(N*k) subarray scans to O(N) time."
        } else {
            "Arrays give O(1) index access, while insertions/deletions in the middle take O(N) shifts."
        }
        return StepExplanation(what = what, why = why, takeaway = takeaway)
    }

    private fun explainSearching(subtopicId: String, step: DsaVisualizerStep): StepExplanation {
        val action = step.actionType.trim().uppercase()
        val what = step.description.ifBlank { step.title }
        val why = when {
            step.isFound || action == "FOUND" ->
                "The inspected element matches the target, so the search terminates immediately."
            subtopicId == "search_linear" ->
                "Linear Search checks elements one by one from left to right because the array is not assumed to be sorted."
            subtopicId == "search_jump" ->
                "Jump Search skips ahead by fixed block sizes to locate the candidate block before scanning linearly."
            subtopicId == "search_interpolation" ->
                "Interpolation Search estimates the target's likely position using its value relative to the range bounds."
            action == "COMPLETE" ->
                "All candidate positions have been checked without finding the target."
            else ->
                "The search narrows down candidate indices based on the current comparison."
        }
        val takeaway = when (subtopicId) {
            "search_linear" -> "Linear Search works on any array in O(N) time."
            "search_jump" -> "Jump Search runs in O(sqrt(N)) time on sorted arrays."
            else -> "Interpolation Search averages O(log(log N)) on uniformly distributed sorted data."
        }
        return StepExplanation(what = what, why = why, takeaway = takeaway)
    }

    private fun explainSorting(subtopicId: String, step: DsaVisualizerStep): StepExplanation {
        val action = step.actionType.trim().uppercase()
        val what = step.description.ifBlank { step.title }
        val why = when {
            action == "COMPLETE" -> "All elements are now in their final sorted positions."
            step.swappedIndices != null || action == "SWAP" ->
                "Swapping these elements places the smaller/larger value into its correct relative order."
            subtopicId == "sort_selection" ->
                "Selection Sort scans the unsorted suffix to find the minimum element and places it at the front."
            subtopicId == "sort_insertion" ->
                "Insertion Sort shifts larger sorted elements right to insert the current key into its proper position."
            subtopicId == "sort_merge" ->
                "Merge Sort divides the array into halves, sorts each half, and merges them in sorted order."
            subtopicId == "sort_quick" ->
                "Quick Sort partitions elements around a pivot so smaller values sit left and larger values sit right."
            subtopicId == "sort_heap" ->
                "Heap Sort extracts the maximum from a max-heap and places it at the end of the array."
            else ->
                "Counting Sort tallies element frequencies to place values directly without comparisons."
        }
        val takeaway = when (subtopicId) {
            "sort_merge", "sort_heap" -> "Guarantees O(N log N) worst-case time complexity."
            "sort_quick" -> "Averages O(N log N) time with in-place partitioning."
            "sort_counting" -> "Runs in O(N + K) non-comparison time for bounded integer keys."
            else -> "Builds the sorted portion of the array one element at a time."
        }
        return StepExplanation(what = what, why = why, takeaway = takeaway)
    }

    private fun explainString(subtopicId: String, step: DsaVisualizerStep): StepExplanation {
        val action = step.actionType.trim().uppercase()
        val what = step.description.ifBlank { step.title }
        val why = when {
            subtopicId == "string_palindrome" && action == "COMPARE" ->
                "Comparing symmetric characters from both ends verifies whether the string reads the same forward and backward."
            subtopicId == "string_reversal" && (action == "SWAP" || step.swappedIndices != null) ->
                "Swapping characters at Left and Right pointers reverses the string in-place."
            else ->
                "Processing characters sequentially lets us inspect or transform the string in O(N) time."
        }
        val takeaway = "Two-pointer character checks solve reversal and palindrome problems in O(N) time and O(1) space."
        return StepExplanation(what = what, why = why, takeaway = takeaway)
    }

    private fun explainLinkedList(step: DsaVisualizerStep): StepExplanation {
        val action = step.actionType.trim().uppercase()
        val what = step.description.ifBlank { step.title }
        val why = when (action) {
            "INSERT" -> "Updating the next pointer links the new node into the list in O(1) time once the position is reached."
            "DELETE" -> "Bypassing the target node's next pointer removes it without shifting other elements."
            "VISIT", "TRAVERSE" -> "Linked lists do not support random index access, so we follow next pointers from head."
            else -> "Pointer manipulation updates node connections dynamically."
        }
        val takeaway = "Linked lists allow O(1) pointer-based insertion/deletion but require O(N) traversal."
        return StepExplanation(what = what, why = why, takeaway = takeaway)
    }

    private fun explainStack(step: DsaVisualizerStep): StepExplanation {
        val action = step.actionType.trim().uppercase()
        val what = step.description.ifBlank { step.title }
        val why = when (action) {
            "PUSH" -> "Pushing places the new element on top of the stack in O(1) time."
            "POP" -> "Popping removes the most recently added element, enforcing Last-In-First-Out (LIFO) order."
            else -> "Stack operations only interact with the top element."
        }
        val takeaway = "Stacks follow LIFO (Last-In, First-Out) with O(1) push, pop, and peek."
        return StepExplanation(what = what, why = why, takeaway = takeaway)
    }

    private fun explainQueue(subtopicId: String, step: DsaVisualizerStep): StepExplanation {
        val action = step.actionType.trim().uppercase()
        val what = step.description.ifBlank { step.title }
        val why = when {
            subtopicId == "queue_priority" ->
                "A Priority Queue orders elements by priority so the highest-priority item is always served first."
            subtopicId == "queue_deque" ->
                "A Deque supports insertions and removals at both the front and the rear in O(1) time."
            action == "ENQUEUE" || action == "PUSH" ->
                "Enqueue adds the new element to the rear of the queue."
            action == "DEQUEUE" || action == "POP" ->
                "Dequeue removes the oldest element from the front, enforcing First-In-First-Out (FIFO) order."
            else ->
                "Queue operations maintain arrival order from front to rear."
        }
        val takeaway = "Standard queues follow FIFO (First-In, First-Out) with O(1) enqueue and dequeue."
        return StepExplanation(what = what, why = why, takeaway = takeaway)
    }

    private fun explainRecursion(subtopicId: String, step: DsaVisualizerStep): StepExplanation {
        val action = step.actionType.trim().uppercase()
        val what = step.description.ifBlank { step.title }
        val why = when {
            action == "RECURSE" -> "The function calls itself on a smaller subproblem, pushing a new frame onto the call stack."
            action == "RETURN" || action == "POP" -> "A base case or subproblem finished, returning its result up the call stack."
            subtopicId == "rec_tower_of_hanoi" -> "Moving n-1 disks to the auxiliary peg frees the largest disk to move to the target peg."
            else -> "Recursion breaks a problem into smaller self-similar subproblems until a base case is reached."
        }
        val takeaway = "Every recursive algorithm needs a base case to stop and a recursive step that shrinks the problem."
        return StepExplanation(what = what, why = why, takeaway = takeaway)
    }

    private fun explainTree(subtopicId: String, step: DsaVisualizerStep): StepExplanation {
        val action = step.actionType.trim().uppercase()
        val what = step.description.ifBlank { step.title }
        val why = when {
            subtopicId == "tree_bst" && action == "COMPARE" ->
                "In a Binary Search Tree, smaller values go left and larger values go right, eliminating half the tree."
            subtopicId == "tree_avl" ->
                "AVL trees perform rotations when balance factors exceed 1 to keep height O(log N)."
            subtopicId == "tree_inorder" ->
                "Inorder traversal visits Left -> Root -> Right, producing sorted order on a BST."
            subtopicId == "tree_preorder" ->
                "Preorder traversal visits Root -> Left -> Right, useful for copying or serializing a tree."
            subtopicId == "tree_postorder" ->
                "Postorder traversal visits Left -> Right -> Root, useful for deleting or evaluating subtrees."
            else ->
                "Tree traversal systematically visits each node by following left and right child references."
        }
        val takeaway = "Balanced binary trees support O(log N) search, insertion, and deletion."
        return StepExplanation(what = what, why = why, takeaway = takeaway)
    }

    private fun explainGraph(subtopicId: String, step: DsaVisualizerStep): StepExplanation {
        val what = step.description.ifBlank { step.title }
        val why = when (subtopicId) {
            "graph_bfs" -> "BFS uses a queue to explore all neighbors at the current distance before moving deeper."
            "graph_dfs" -> "DFS explores as far as possible along each branch before backtracking."
            "graph_dijkstra", "graph_shortest_path" ->
                "Dijkstra's algorithm greedily picks the unvisited vertex with the smallest known distance and relaxes its edges."
            "graph_mst" ->
                "Minimum Spanning Tree algorithms select the lowest-weight edges that connect all vertices without forming cycles."
            else ->
                "Graph algorithms track visited vertices to avoid infinite cycles while exploring edges."
        }
        val takeaway = when (subtopicId) {
            "graph_bfs" -> "BFS guarantees the shortest path in unweighted graphs in O(V + E) time."
            "graph_dijkstra" -> "Dijkstra finds shortest paths in non-negative weighted graphs."
            else -> "Tracking visited nodes prevents revisiting vertices in cyclic graphs."
        }
        return StepExplanation(what = what, why = why, takeaway = takeaway)
    }

    private fun explainAdvanced(subtopicId: String, step: DsaVisualizerStep): StepExplanation {
        val what = step.description.ifBlank { step.title }
        val why = when (subtopicId) {
            "adv_greedy" -> "Greedy algorithms make the locally optimal choice at each step hoping to reach a global optimum."
            "adv_dp" -> "Dynamic Programming stores subproblem results in a table to avoid redundant recomputation."
            "adv_backtracking" -> "Backtracking explores a candidate path and undoes choices when a constraint is violated."
            "adv_divide_conquer" -> "Divide & Conquer splits the problem into independent subproblems and combines their solutions."
            "adv_hashing" -> "Hashing maps keys to bucket indices for average O(1) lookup, insertion, and deletion."
            "adv_heap_pq" -> "A binary heap maintains the parent-child order property in O(log N) per insert or extract."
            else -> "This step advances the algorithm's state toward the optimal solution."
        }
        val takeaway = when (subtopicId) {
            "adv_dp" -> "Memoization/tabulation turns exponential overlapping subproblems into polynomial time."
            "adv_hashing" -> "Hash tables provide O(1) average-case lookups."
            else -> "Choosing the right paradigm (Greedy, DP, Backtracking, or Hashing) unlocks optimal efficiency."
        }
        return StepExplanation(what = what, why = why, takeaway = takeaway)
    }

    private fun explainGeneric(step: DsaVisualizerStep): StepExplanation {
        val what = step.description.ifBlank { step.title }
        val why = when (step.actionType.uppercase()) {
            "COMPARE" -> "Comparing values determines the next branch or ordering decision."
            "SWAP" -> "Swapping elements restores the required order."
            "FOUND" -> "The target condition has been satisfied."
            "COMPLETE" -> "All steps of the algorithm have finished."
            else -> "This step updates the data structure state toward the final result."
        }
        val takeaway = "Follow how each ${step.actionType.lowercase()} step transforms the state."
        return StepExplanation(what = what, why = why, takeaway = takeaway)
    }
}

