package com.example.myapplication.data.algorithm

/**
 * Reusable puzzle contract for AlgoQuest's Interactive Algorithm Puzzle System.
 * New algorithms can implement [AlgorithmPuzzleGenerator] without changing UI or session logic.
 */
enum class PuzzleOperationType(val label: String) {
    SELECT_KEY("Select Key"),
    COMPARE("Compare"),
    SHIFT("Shift"),
    INSERT("Insert"),
    ALREADY_SORTED("Already Sorted"),
    COMPARE_ADJACENT("Compare Adjacent"),
    SWAP("Swap"),
    SELECT_MIN("Select Minimum"),
    PLACE_MIN("Place Minimum"),
    DIVIDE("Divide"),
    MERGE_PICK("Merge Pick"),
    SELECT_PIVOT("Select Pivot"),
    COMPARE_PIVOT("Compare Pivot"),
    PLACE_PIVOT("Place Pivot"),
    COMPARE_SEARCH("Compare Search"),
    COMPARE_BINARY("Compare Binary")
}

data class PuzzleCard(
    val id: Int,
    val algorithmId: String,
    val stepNumber: Int,
    val operationType: PuzzleOperationType,
    val title: String,
    val prompt: String,
    val beforeArray: List<Int>,
    val expectedArray: List<Int>,
    val keyIndex: Int,
    val keyValue: Int,
    val targetIndex: Int,
    val sortedBoundary: Int,
    val explanation: String,
    val hint: String
)

interface AlgorithmPuzzleGenerator {
    val algorithmId: String
    val displayName: String
    fun generate(input: List<Int>): List<PuzzleCard>
    fun validateAnswer(card: PuzzleCard, userArray: List<Int>): Boolean =
        userArray == card.expectedArray
}

object InsertionSortPuzzleEngine : AlgorithmPuzzleGenerator {
    override val algorithmId: String = "insertion-sort"
    override val displayName: String = "Insertion Sort"

    override fun generate(input: List<Int>): List<PuzzleCard> {
        if (input.size < 2) return emptyList()

        val arr = input.toMutableList()
        val cards = mutableListOf<PuzzleCard>()
        var stepCounter = 1

        for (i in 1 until arr.size) {
            val before = arr.toList()
            val key = arr[i]
            var j = i - 1
            var comparisons = 0
            var shifts = 0

            while (j >= 0 && arr[j] > key) {
                comparisons++
                arr[j + 1] = arr[j]
                shifts++
                j--
            }
            if (j >= 0) {
                comparisons++
            }

            val targetIdx = j + 1
            arr[targetIdx] = key
            val expected = arr.toList()

            if (shifts == 0) {
                cards.add(
                    PuzzleCard(
                        id = stepCounter,
                        algorithmId = algorithmId,
                        stepNumber = stepCounter,
                        operationType = PuzzleOperationType.ALREADY_SORTED,
                        title = "Pass $i: Check $key",
                        prompt = "$key at index $i is already >= ${before[i - 1]}. Keep it at index $i.",
                        beforeArray = before,
                        expectedArray = expected,
                        keyIndex = i,
                        keyValue = key,
                        targetIndex = targetIdx,
                        sortedBoundary = i,
                        explanation = "Compared $key with ${before[i - 1]} ($comparisons comparison). Since ${before[i - 1]} <= $key, no shifts are needed.",
                        hint = "$key is already in the right spot at index $i."
                    )
                )
            } else {
                cards.add(
                    PuzzleCard(
                        id = stepCounter,
                        algorithmId = algorithmId,
                        stepNumber = stepCounter,
                        operationType = PuzzleOperationType.INSERT,
                        title = "Pass $i: Insert $key",
                        prompt = "Drag $key (index $i) into its sorted position.",
                        beforeArray = before,
                        expectedArray = expected,
                        keyIndex = i,
                        keyValue = key,
                        targetIndex = targetIdx,
                        sortedBoundary = i,
                        explanation = "Made $comparisons comparison(s) and shifted $shifts element(s) right to insert $key at index $targetIdx.",
                        hint = "Move $key left past elements greater than $key, landing at index $targetIdx."
                    )
                )
            }
            stepCounter++
        }

        return cards
    }

    /**
     * Granular operation model for Final Challenge (SELECT_KEY, COMPARE, SHIFT, INSERT).
     */
    data class InsertionSortOp(
        val id: Int,
        val pass: Int,
        val type: PuzzleOperationType,
        val title: String,
        val prompt: String,
        val array: List<Int?>,
        val expectedArray: List<Int?>? = null,
        val keyIndex: Int? = null,
        val keyValue: Int,
        val compareIndex: Int? = null,
        val fromIndex: Int? = null,
        val toIndex: Int? = null,
        val targetIndex: Int? = null,
        val expectedShiftRequired: Boolean? = null,
        val expectedDecision: String? = null,
        val explanation: String
    )

    fun generateOperations(input: List<Int>): List<InsertionSortOp> {
        if (input.size < 2) return emptyList()
        val arr = input.toMutableList()
        val ops = mutableListOf<InsertionSortOp>()
        var stepId = 1

        for (i in 1 until arr.size) {
            val key = arr[i]
            ops.add(
                InsertionSortOp(
                    id = stepId++,
                    pass = i,
                    type = PuzzleOperationType.SELECT_KEY,
                    title = "Pass $i: Select Key",
                    prompt = "Select the next unsorted element (index $i) as the key.",
                    array = arr.toList(),
                    keyIndex = i,
                    keyValue = key,
                    targetIndex = i,
                    explanation = "Picked $key at index $i as the key."
                )
            )

            var j = i - 1
            var shiftedAny = false
            val visual = arr.map<Int, Int?> { it }.toMutableList()

            while (j >= 0) {
                val comparedVal = visual[j] ?: break
                val needsShift = comparedVal > key
                ops.add(
                    InsertionSortOp(
                        id = stepId++,
                        pass = i,
                        type = PuzzleOperationType.COMPARE,
                        title = "Pass $i: Compare Key ($key) with $comparedVal",
                        prompt = "Is a shift required? ($comparedVal vs $key)",
                        array = visual.toList(),
                        keyIndex = if (shiftedAny) null else i,
                        keyValue = key,
                        compareIndex = j,
                        expectedShiftRequired = needsShift,
                        explanation = if (needsShift) {
                            "$comparedVal > $key, so Shift Required."
                        } else {
                            "$comparedVal <= $key, so No Shift needed."
                        }
                    )
                )

                if (!needsShift) break

                if (!shiftedAny) {
                    visual[i] = null
                }
                val beforeShift = visual.toList()
                visual[j + 1] = comparedVal
                visual[j] = null
                shiftedAny = true

                ops.add(
                    InsertionSortOp(
                        id = stepId++,
                        pass = i,
                        type = PuzzleOperationType.SHIFT,
                        title = "Pass $i: Shift $comparedVal Right",
                        prompt = "Drag $comparedVal (index $j) to the highlighted slot (index ${j + 1}).",
                        array = beforeShift,
                        expectedArray = visual.toList(),
                        keyValue = key,
                        compareIndex = j,
                        fromIndex = j,
                        toIndex = j + 1,
                        explanation = "Shifted $comparedVal from index $j to ${j + 1}, leaving index $j EMPTY."
                    )
                )

                arr[j + 1] = comparedVal
                j--
            }

            if (shiftedAny) {
                val targetIdx = j + 1
                val beforeInsert = visual.toList()
                arr[targetIdx] = key
                visual[targetIdx] = key

                ops.add(
                    InsertionSortOp(
                        id = stepId++,
                        pass = i,
                        type = PuzzleOperationType.INSERT,
                        title = "Pass $i: Insert Key ($key)",
                        prompt = "Drag or place held key $key into the EMPTY slot (index $targetIdx).",
                        array = beforeInsert,
                        expectedArray = visual.toList(),
                        keyValue = key,
                        targetIndex = targetIdx,
                        explanation = "Inserted key $key into index $targetIdx."
                    )
                )
            }
        }
        return ops
    }

    fun generateBubbleSortOperations(input: List<Int>): List<InsertionSortOp> {
        if (input.size < 2) return emptyList()
        val arr = input.toMutableList()
        val ops = mutableListOf<InsertionSortOp>()
        var stepId = 1

        for (pass in 0 until arr.size - 1) {
            var swappedInPass = false
            for (j in 0 until arr.size - 1 - pass) {
                val a = arr[j]
                val b = arr[j + 1]
                val needsSwap = a > b

                ops.add(
                    InsertionSortOp(
                        id = stepId++,
                        pass = pass + 1,
                        type = PuzzleOperationType.COMPARE_ADJACENT,
                        title = "Pass ${pass + 1}: Compare $a & $b",
                        prompt = "Should $a (index $j) and $b (index ${j + 1}) swap?",
                        array = arr.toList(),
                        keyValue = a,
                        compareIndex = j,
                        fromIndex = j,
                        toIndex = j + 1,
                        expectedShiftRequired = needsSwap,
                        explanation = if (needsSwap) {
                            "$a > $b, so a swap is required to bubble $a rightward."
                        } else {
                            "$a <= $b, so they are already in order. No swap needed."
                        }
                    )
                )

                if (needsSwap) {
                    val before = arr.toList()
                    arr[j] = b
                    arr[j + 1] = a
                    swappedInPass = true
                    ops.add(
                        InsertionSortOp(
                            id = stepId++,
                            pass = pass + 1,
                            type = PuzzleOperationType.SWAP,
                            title = "Pass ${pass + 1}: Swap $a & $b",
                            prompt = "Drag $a (index $j) onto $b (index ${j + 1}) to swap them.",
                            array = before,
                            expectedArray = arr.toList(),
                            keyValue = a,
                            fromIndex = j,
                            toIndex = j + 1,
                            explanation = "Swapped $a and $b so $a moves toward the sorted end."
                        )
                    )
                }
            }
            if (!swappedInPass) break
        }
        return ops
    }

    fun generateSelectionSortOperations(input: List<Int>): List<InsertionSortOp> {
        if (input.size < 2) return emptyList()
        val arr = input.toMutableList()
        val ops = mutableListOf<InsertionSortOp>()
        var stepId = 1

        for (i in 0 until arr.size - 1) {
            var minIdx = i
            for (j in i + 1 until arr.size) {
                if (arr[j] < arr[minIdx]) {
                    minIdx = j
                }
            }

            ops.add(
                InsertionSortOp(
                    id = stepId++,
                    pass = i + 1,
                    type = PuzzleOperationType.SELECT_MIN,
                    title = "Pass ${i + 1}: Find Minimum",
                    prompt = "Select the smallest element in the unsorted portion (indices $i..${arr.size - 1}).",
                    array = arr.toList(),
                    keyValue = arr[minIdx],
                    targetIndex = minIdx,
                    explanation = "${arr[minIdx]} at index $minIdx is the minimum element in indices $i..${arr.size - 1}."
                )
            )

            if (minIdx != i) {
                val before = arr.toList()
                val minVal = arr[minIdx]
                arr[minIdx] = arr[i]
                arr[i] = minVal
                ops.add(
                    InsertionSortOp(
                        id = stepId++,
                        pass = i + 1,
                        type = PuzzleOperationType.PLACE_MIN,
                        title = "Pass ${i + 1}: Place Minimum ($minVal)",
                        prompt = "Move $minVal (index $minIdx) to the first unsorted position (index $i).",
                        array = before,
                        expectedArray = arr.toList(),
                        keyValue = minVal,
                        fromIndex = minIdx,
                        toIndex = i,
                        explanation = "Placed $minVal at index $i. Elements 0..$i are now sorted."
                    )
                )
            }
        }
        return ops
    }

    fun generateMergeSortOperations(input: List<Int>): List<InsertionSortOp> {
        if (input.size < 2) return emptyList()
        val arr = input.toMutableList()
        val ops = mutableListOf<InsertionSortOp>()
        var stepId = 1

        fun sort(l: Int, r: Int) {
            if (l >= r) return
            val mid = (l + r) / 2
            ops.add(
                InsertionSortOp(
                    id = stepId++,
                    pass = stepId,
                    type = PuzzleOperationType.DIVIDE,
                    title = "Divide [$l..$r]",
                    prompt = "Select midpoint index ($mid) to split [$l..$r] into [$l..$mid] and [${mid + 1}..$r].",
                    array = arr.toList(),
                    keyValue = arr[mid],
                    targetIndex = mid,
                    explanation = "Divided subarray [$l..$r] at midpoint $mid."
                )
            )
            sort(l, mid)
            sort(mid + 1, r)

            val left = arr.subList(l, mid + 1).toList()
            val right = arr.subList(mid + 1, r + 1).toList()
            var li = 0
            var ri = 0
            while (li < left.size && ri < right.size) {
                val leftIdx = l + li
                val rightIdx = mid + 1 + ri
                val pickLeft = left[li] <= right[ri]
                val chosenIdx = if (pickLeft) leftIdx else rightIdx
                val chosenVal = if (pickLeft) left[li] else right[ri]
                ops.add(
                    InsertionSortOp(
                        id = stepId++,
                        pass = stepId,
                        type = PuzzleOperationType.MERGE_PICK,
                        title = "Merge [$l..$r]: Pick Smaller",
                        prompt = "Compare ${left[li]} (index $leftIdx) and ${right[ri]} (index $rightIdx). Select the smaller element.",
                        array = arr.toList(),
                        keyValue = chosenVal,
                        compareIndex = leftIdx,
                        targetIndex = chosenIdx,
                        explanation = "$chosenVal is smaller (or equal), placed next in the merged subarray."
                    )
                )
                if (pickLeft) li++ else ri++
            }
            val merged = (left + right).sorted()
            for (idx in merged.indices) {
                arr[l + idx] = merged[idx]
            }
            if (ops.isNotEmpty()) {
                ops[ops.lastIndex] = ops.last().copy(expectedArray = arr.toList())
            }
        }
        sort(0, arr.size - 1)
        return ops
    }

    fun generateQuickSortOperations(input: List<Int>): List<InsertionSortOp> {
        if (input.size < 2) return emptyList()
        val arr = input.toMutableList()
        val ops = mutableListOf<InsertionSortOp>()
        var stepId = 1

        fun sort(low: Int, high: Int) {
            if (low >= high) return
            val pivot = arr[high]
            ops.add(
                InsertionSortOp(
                    id = stepId++,
                    pass = stepId,
                    type = PuzzleOperationType.SELECT_PIVOT,
                    title = "Partition [$low..$high]: Select Pivot",
                    prompt = "Select the last element (index $high, value $pivot) as the pivot.",
                    array = arr.toList(),
                    keyValue = pivot,
                    targetIndex = high,
                    explanation = "Selected $pivot at index $high as the pivot."
                )
            )
            var i = low
            for (j in low until high) {
                val needsSwap = arr[j] <= pivot
                ops.add(
                    InsertionSortOp(
                        id = stepId++,
                        pass = stepId,
                        type = PuzzleOperationType.COMPARE_PIVOT,
                        title = "Compare ${arr[j]} with Pivot ($pivot)",
                        prompt = "Is ${arr[j]} <= pivot $pivot?",
                        array = arr.toList(),
                        keyIndex = high,
                        keyValue = pivot,
                        compareIndex = j,
                        expectedShiftRequired = needsSwap,
                        explanation = if (needsSwap) "${arr[j]} <= $pivot, belongs in left partition." else "${arr[j]} > $pivot, stays in right partition."
                    )
                )
                if (needsSwap) {
                    if (i != j) {
                        val before = arr.toList()
                        val tmp = arr[i]
                        arr[i] = arr[j]
                        arr[j] = tmp
                        ops.add(
                            InsertionSortOp(
                                id = stepId++,
                                pass = stepId,
                                type = PuzzleOperationType.SWAP,
                                title = "Swap ${before[i]} & ${before[j]}",
                                prompt = "Swap index $i (${before[i]}) and index $j (${before[j]}).",
                                array = before,
                                expectedArray = arr.toList(),
                                keyValue = pivot,
                                fromIndex = i,
                                toIndex = j,
                                explanation = "Swapped ${before[i]} and ${before[j]}."
                            )
                        )
                    }
                    i++
                }
            }
            if (i != high) {
                val before = arr.toList()
                val tmp = arr[i]
                arr[i] = arr[high]
                arr[high] = tmp
                ops.add(
                    InsertionSortOp(
                        id = stepId++,
                        pass = stepId,
                        type = PuzzleOperationType.PLACE_PIVOT,
                        title = "Place Pivot ($pivot)",
                        prompt = "Move pivot $pivot (index $high) to partition index $i.",
                        array = before,
                        expectedArray = arr.toList(),
                        keyValue = pivot,
                        fromIndex = high,
                        toIndex = i,
                        explanation = "Placed pivot $pivot at index $i."
                    )
                )
            }
            sort(low, i - 1)
            sort(i + 1, high)
        }
        sort(0, arr.size - 1)
        return ops
    }

    fun generateHeapSortOperations(input: List<Int>): List<InsertionSortOp> {
        if (input.size < 2) return emptyList()
        val arr = input.toMutableList()
        val ops = mutableListOf<InsertionSortOp>()
        var stepId = 1
        val n = arr.size

        fun heapify(heapSize: Int, rootIdx: Int) {
            var largest = rootIdx
            val left = 2 * rootIdx + 1
            val right = 2 * rootIdx + 2
            if (left < heapSize && arr[left] > arr[largest]) largest = left
            if (right < heapSize && arr[right] > arr[largest]) largest = right
            if (largest != rootIdx) {
                ops.add(
                    InsertionSortOp(
                        id = stepId++,
                        pass = stepId,
                        type = PuzzleOperationType.SELECT_MIN,
                        title = "Heapify (size $heapSize): Pick Largest",
                        prompt = "Select the largest node among parent [$rootIdx]=${arr[rootIdx]} and its children.",
                        array = arr.toList(),
                        keyValue = arr[largest],
                        targetIndex = largest,
                        explanation = "${arr[largest]} at index $largest is the largest in this subtree."
                    )
                )
                val before = arr.toList()
                val tmp = arr[rootIdx]
                arr[rootIdx] = arr[largest]
                arr[largest] = tmp
                ops.add(
                    InsertionSortOp(
                        id = stepId++,
                        pass = stepId,
                        type = PuzzleOperationType.SWAP,
                        title = "Heapify: Swap [$rootIdx] & [$largest]",
                        prompt = "Swap parent ${before[rootIdx]} (index $rootIdx) with ${before[largest]} (index $largest).",
                        array = before,
                        expectedArray = arr.toList(),
                        keyValue = before[largest],
                        fromIndex = rootIdx,
                        toIndex = largest,
                        explanation = "Swapped ${before[rootIdx]} and ${before[largest]} to restore Max Heap."
                    )
                )
                heapify(heapSize, largest)
            }
        }

        for (i in n / 2 - 1 downTo 0) {
            heapify(n, i)
        }
        for (end in n - 1 downTo 1) {
            val before = arr.toList()
            val tmp = arr[0]
            arr[0] = arr[end]
            arr[end] = tmp
            ops.add(
                InsertionSortOp(
                    id = stepId++,
                    pass = stepId,
                    type = PuzzleOperationType.SWAP,
                    title = "Extract Max (${before[0]})",
                    prompt = "Swap root max ${before[0]} (index 0) with last unsorted element ${before[end]} (index $end).",
                    array = before,
                    expectedArray = arr.toList(),
                    keyValue = before[0],
                    fromIndex = 0,
                    toIndex = end,
                    explanation = "Moved max ${before[0]} to its final sorted position at index $end."
                )
            )
            heapify(end, 0)
        }
        return ops
    }

    fun generateCountingSortOperations(input: List<Int>): List<InsertionSortOp> {
        if (input.size < 2) return emptyList()
        val arr = input.toList()
        val ops = mutableListOf<InsertionSortOp>()
        var minIdx = 0
        var maxIdx = 0
        for (i in 1 until arr.size) {
            if (arr[i] < arr[minIdx]) minIdx = i
            if (arr[i] > arr[maxIdx]) maxIdx = i
        }
        val minVal = arr[minIdx]
        val maxVal = arr[maxIdx]
        val range = maxVal - minVal + 1

        ops.add(
            InsertionSortOp(
                id = 1,
                pass = 1,
                type = PuzzleOperationType.SELECT_MIN,
                title = "Find Minimum ($minVal)",
                prompt = "Select the minimum value in the array to set the offset.",
                array = arr,
                keyValue = minVal,
                targetIndex = minIdx,
                explanation = "Minimum is $minVal (offset = $minVal), maximum is $maxVal, count array size = $range."
            )
        )
        ops.add(
            InsertionSortOp(
                id = 2,
                pass = 2,
                type = PuzzleOperationType.SELECT_KEY,
                title = "Find Maximum ($maxVal)",
                prompt = "Select the maximum value in the array to determine range ($range).",
                array = arr,
                keyValue = maxVal,
                targetIndex = maxIdx,
                explanation = "Range is $maxVal - ($minVal) + 1 = $range count buckets."
            )
        )
        val sorted = arr.sorted()
        ops.add(
            InsertionSortOp(
                id = 3,
                pass = 3,
                type = PuzzleOperationType.SELECT_KEY,
                title = "Reconstruct Sorted Output",
                prompt = "Confirm reconstructed sorted array [${sorted.joinToString(", ")}]. Tap index 0 to finish.",
                array = sorted,
                expectedArray = sorted,
                keyValue = sorted[0],
                targetIndex = 0,
                explanation = "Reconstructed [${sorted.joinToString(", ")}] in O(n + k) time using frequency counts!"
            )
        )
        return ops
    }

    fun generateLinearSearchOperations(input: List<Int>, target: Int = 7): List<InsertionSortOp> {
        if (input.size < 2) return emptyList()
        val ops = mutableListOf<InsertionSortOp>()
        var stepId = 1
        for (i in input.indices) {
            ops.add(
                InsertionSortOp(
                    id = stepId++,
                    pass = i + 1,
                    type = PuzzleOperationType.SELECT_KEY,
                    title = "Step ${i + 1}: Check Index $i",
                    prompt = "Select index $i (${input[i]}) to check against target $target.",
                    array = input,
                    keyValue = input[i],
                    targetIndex = i,
                    explanation = "Selected index $i (value ${input[i]}) to compare with target $target."
                )
            )
            val isMatch = input[i] == target
            ops.add(
                InsertionSortOp(
                    id = stepId++,
                    pass = i + 1,
                    type = PuzzleOperationType.COMPARE_SEARCH,
                    title = "Compare ${input[i]} with Target $target",
                    prompt = "Does ${input[i]} (index $i) match target $target?",
                    array = input,
                    keyValue = target,
                    compareIndex = i,
                    expectedShiftRequired = isMatch,
                    explanation = if (isMatch) "Found target $target at index $i!" else "${input[i]} != $target, continue to next element."
                )
            )
            if (isMatch) break
        }
        return ops
    }

    fun generateBinarySearchOperations(input: List<Int>, target: Int = 7): List<InsertionSortOp> {
        if (input.size < 2) return emptyList()
        val arr = input.sorted()
        val ops = mutableListOf<InsertionSortOp>()
        var stepId = 1
        var low = 0
        var high = arr.size - 1
        while (low <= high) {
            val mid = (low + high) / 2
            ops.add(
                InsertionSortOp(
                    id = stepId++,
                    pass = stepId,
                    type = PuzzleOperationType.SELECT_KEY,
                    title = "Range [$low..$high]: Pick Middle",
                    prompt = "Select middle index ($mid) of [$low..$high].",
                    array = arr,
                    keyValue = arr[mid],
                    targetIndex = mid,
                    explanation = "Middle index = ($low + $high) / 2 = $mid (value ${arr[mid]})."
                )
            )
            val decision = when {
                arr[mid] == target -> "FOUND"
                arr[mid] < target -> "RIGHT"
                else -> "LEFT"
            }
            ops.add(
                InsertionSortOp(
                    id = stepId++,
                    pass = stepId,
                    type = PuzzleOperationType.COMPARE_BINARY,
                    title = "Compare Mid (${arr[mid]}) with Target $target",
                    prompt = "Compare ${arr[mid]} with target $target. Which way?",
                    array = arr,
                    keyValue = target,
                    compareIndex = mid,
                    expectedDecision = decision,
                    explanation = when (decision) {
                        "FOUND" -> "Found target $target at index $mid!"
                        "RIGHT" -> "${arr[mid]} < $target, search right half [${mid + 1}..$high]."
                        else -> "${arr[mid]} > $target, search left half [$low..${mid - 1}]."
                    }
                )
            )
            if (decision == "FOUND") break
            if (decision == "RIGHT") low = mid + 1 else high = mid - 1
        }
        return ops
    }

    fun generateJumpSearchOperations(input: List<Int>, target: Int = 7): List<InsertionSortOp> {
        if (input.isEmpty()) return emptyList()
        val arr = input.sorted()
        val n = arr.size
        val stepSize = kotlin.math.max(1, kotlin.math.sqrt(n.toDouble()).toInt())
        val ops = mutableListOf<InsertionSortOp>()
        var stepId = 1
        var prev = 0
        var curr = stepSize

        while (prev < n && arr[kotlin.math.min(curr, n) - 1] < target) {
            val checkIdx = kotlin.math.min(curr, n) - 1
            ops.add(
                InsertionSortOp(
                    id = stepId++,
                    pass = stepId,
                    type = PuzzleOperationType.SELECT_KEY,
                    title = "Block Jump (√$n ≈ $stepSize): Check Index $checkIdx",
                    prompt = "Select block end index $checkIdx (value ${arr[checkIdx]}) to compare with target $target.",
                    array = arr,
                    keyValue = arr[checkIdx],
                    targetIndex = checkIdx,
                    explanation = "${arr[checkIdx]} < $target, so jump to the next block."
                )
            )
            prev = curr
            curr += stepSize
            if (prev >= n) return ops
        }

        val end = kotlin.math.min(curr, n)
        for (i in prev until end) {
            ops.add(
                InsertionSortOp(
                    id = stepId++,
                    pass = stepId,
                    type = PuzzleOperationType.SELECT_KEY,
                    title = "Linear Scan in Block: Index $i",
                    prompt = "Select index $i (${arr[i]}) to check against target $target.",
                    array = arr,
                    keyValue = arr[i],
                    targetIndex = i,
                    explanation = "Scanning index $i (value ${arr[i]}) within block [$prev..${end - 1}]."
                )
            )
            val isMatch = arr[i] == target
            ops.add(
                InsertionSortOp(
                    id = stepId++,
                    pass = stepId,
                    type = PuzzleOperationType.COMPARE_SEARCH,
                    title = "Compare ${arr[i]} with Target $target",
                    prompt = "Does ${arr[i]} (index $i) match target $target?",
                    array = arr,
                    keyValue = target,
                    compareIndex = i,
                    expectedShiftRequired = isMatch,
                    explanation = if (isMatch) "Found target $target at index $i!" else "${arr[i]} != $target, continue scanning."
                )
            )
            if (isMatch) break
        }
        return ops
    }

    fun generateInterpolationSearchOperations(input: List<Int>, target: Int = 7): List<InsertionSortOp> {
        if (input.isEmpty()) return emptyList()
        val arr = input.sorted()
        val ops = mutableListOf<InsertionSortOp>()
        var stepId = 1
        var low = 0
        var high = arr.size - 1

        while (low <= high && target >= arr[low] && target <= arr[high]) {
            val pos = if (arr[high] == arr[low]) {
                low
            } else {
                low + (((target - arr[low]) * (high - low)) / (arr[high] - arr[low]))
            }
            ops.add(
                InsertionSortOp(
                    id = stepId++,
                    pass = stepId,
                    type = PuzzleOperationType.SELECT_KEY,
                    title = "Range [$low..$high]: Estimate Position",
                    prompt = "Select estimated probe index $pos (value ${arr[pos]}).",
                    array = arr,
                    keyValue = arr[pos],
                    targetIndex = pos,
                    explanation = "Estimated probe index = $pos using low=$low (${arr[low]}) and high=$high (${arr[high]})."
                )
            )
            val decision = when {
                arr[pos] == target -> "FOUND"
                arr[pos] < target -> "RIGHT"
                else -> "LEFT"
            }
            ops.add(
                InsertionSortOp(
                    id = stepId++,
                    pass = stepId,
                    type = PuzzleOperationType.COMPARE_BINARY,
                    title = "Compare Probe (${arr[pos]}) with Target $target",
                    prompt = "Compare ${arr[pos]} with target $target. Which way?",
                    array = arr,
                    keyValue = target,
                    compareIndex = pos,
                    expectedDecision = decision,
                    explanation = when (decision) {
                        "FOUND" -> "Found target $target at index $pos!"
                        "RIGHT" -> "${arr[pos]} < $target, search right [$pos + 1..$high]."
                        else -> "${arr[pos]} > $target, search left [$low..${pos - 1}]."
                    }
                )
            )
            if (decision == "FOUND") break
            if (decision == "RIGHT") low = pos + 1 else high = pos - 1
        }
        return ops
    }
}
