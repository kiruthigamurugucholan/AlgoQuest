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

    fun generateStringTraversalOperations(input: String): List<InsertionSortOp> {
        val text = input.trim()
        if (text.isEmpty()) return emptyList()
        val chars = text.map { it.code }
        val ops = mutableListOf<InsertionSortOp>()
        for (i in text.indices) {
            val ch = text[i]
            ops.add(
                InsertionSortOp(
                    id = i + 1,
                    pass = i + 1,
                    type = PuzzleOperationType.SELECT_KEY,
                    title = "Step ${i + 1}: Access '$ch' at Index $i",
                    prompt = "Select character '$ch' at index $i to visit it.",
                    array = chars,
                    keyValue = ch.code,
                    targetIndex = i,
                    explanation = "Accessed '$ch' at index $i${if (i == text.lastIndex) ". Traversal complete!" else "."}"
                )
            )
        }
        return ops
    }

    fun generateStringReversalOperations(input: String): List<InsertionSortOp> {
        val text = input.trim()
        if (text.isEmpty()) return emptyList()
        val chars = text.map { it.code }.toMutableList()
        if (chars.size == 1) {
            return listOf(
                InsertionSortOp(
                    id = 1,
                    pass = 1,
                    type = PuzzleOperationType.SELECT_KEY,
                    title = "Single Character '${text[0]}'",
                    prompt = "Single-character string is already reversed. Tap index 0 to finish.",
                    array = chars.toList(),
                    expectedArray = chars.toList(),
                    keyValue = chars[0],
                    targetIndex = 0,
                    explanation = "Pointers meet at index 0. Reversed string: $text."
                )
            )
        }
        val ops = mutableListOf<InsertionSortOp>()
        var stepId = 1
        var left = 0
        var right = chars.size - 1
        while (left < right) {
            val before = chars.toList()
            val tmp = chars[left]
            chars[left] = chars[right]
            chars[right] = tmp
            val leftCh = before[left].toChar()
            val rightCh = before[right].toChar()
            val nowStr = chars.map { it.toChar() }.joinToString("")
            ops.add(
                InsertionSortOp(
                    id = stepId++,
                    pass = stepId,
                    type = PuzzleOperationType.SWAP,
                    title = "Swap Left [$left] ('$leftCh') & Right [$right] ('$rightCh')",
                    prompt = "Swap index $left ('$leftCh') and index $right ('$rightCh').",
                    array = before,
                    expectedArray = chars.toList(),
                    keyValue = before[left],
                    fromIndex = left,
                    toIndex = right,
                    explanation = "Swapped '$leftCh' and '$rightCh'. String is now \"$nowStr\"."
                )
            )
            left++
            right--
        }
        return ops
    }

    fun generateStringPalindromeOperations(input: String): List<InsertionSortOp> {
        val text = input.trim()
        if (text.isEmpty()) return emptyList()
        val chars = text.map { it.code }
        if (chars.size == 1) {
            return listOf(
                InsertionSortOp(
                    id = 1,
                    pass = 1,
                    type = PuzzleOperationType.SELECT_KEY,
                    title = "Single Character '${text[0]}'",
                    prompt = "Single-character string is a palindrome. Tap index 0 to finish.",
                    array = chars,
                    keyValue = chars[0],
                    targetIndex = 0,
                    explanation = "'${text[0]}' reads the same forward and backward → Palindrome!"
                )
            )
        }
        val ops = mutableListOf<InsertionSortOp>()
        var stepId = 1
        var left = 0
        var right = text.length - 1
        while (left < right) {
            val isMatch = text[left] == text[right]
            ops.add(
                InsertionSortOp(
                    id = stepId++,
                    pass = stepId,
                    type = PuzzleOperationType.COMPARE_SEARCH,
                    title = "Compare Left [$left] ('${text[left]}') & Right [$right] ('${text[right]}')",
                    prompt = "Do '${text[left]}' and '${text[right]}' match?",
                    array = chars,
                    keyValue = text[right].code,
                    compareIndex = left,
                    expectedShiftRequired = isMatch,
                    explanation = if (isMatch) {
                        "'${text[left]}' == '${text[right]}' → Match! Move pointers inward."
                    } else {
                        "'${text[left]}' != '${text[right]}' → Not a palindrome!"
                    }
                )
            )
            if (!isMatch) break
            left++
            right--
        }
        return ops
    }

    fun generateStringAnagramOperations(input1: String, input2: String): List<InsertionSortOp> {
        val s1 = input1.trim()
        val s2 = input2.trim()
        if (s1.isEmpty() || s2.isEmpty()) return emptyList()
        val chars = s1.map { it.code }
        val ops = mutableListOf<InsertionSortOp>()
        var stepId = 1

        if (s1.length != s2.length) {
            ops.add(
                InsertionSortOp(
                    id = stepId,
                    pass = 1,
                    type = PuzzleOperationType.COMPARE_SEARCH,
                    title = "Compare Lengths (${s1.length} vs ${s2.length})",
                    prompt = "\"$s1\" has length ${s1.length} and \"$s2\" has length ${s2.length}. Can they be anagrams?",
                    array = chars,
                    keyValue = s2.length,
                    compareIndex = 0,
                    expectedShiftRequired = false,
                    explanation = "Lengths differ (${s1.length} != ${s2.length}) → Not anagrams!"
                )
            )
            return ops
        }

        val freq1 = linkedMapOf<Char, Int>()
        val freq2 = mutableMapOf<Char, Int>()
        for (ch in s1) freq1[ch] = (freq1[ch] ?: 0) + 1
        for (ch in s2) freq2[ch] = (freq2[ch] ?: 0) + 1

        for ((ch, c1) in freq1) {
            val c2 = freq2[ch] ?: 0
            val match = c1 == c2
            ops.add(
                InsertionSortOp(
                    id = stepId++,
                    pass = stepId,
                    type = PuzzleOperationType.COMPARE_SEARCH,
                    title = "Check Frequency of '$ch'",
                    prompt = "In \"$s1\", '$ch' appears $c1 time(s). In \"$s2\", '$ch' appears $c2 time(s). Do they match?",
                    array = chars,
                    keyValue = c2,
                    compareIndex = s1.indexOf(ch),
                    expectedShiftRequired = match,
                    explanation = if (match) {
                        "Frequency of '$ch' matches ($c1 == $c2)."
                    } else {
                        "Frequency of '$ch' differs ($c1 != $c2) → Not anagrams!"
                    }
                )
            )
            if (!match) break
        }
        return ops
    }

    fun generateStringPatternMatchingOperations(textInput: String, patternInput: String): List<InsertionSortOp> {
        val text = textInput.trim()
        val pattern = patternInput.trim()
        if (text.isEmpty() || pattern.isEmpty()) return emptyList()
        val chars = text.map { it.code }
        val ops = mutableListOf<InsertionSortOp>()
        val n = text.length
        val m = pattern.length
        var stepId = 1

        if (m > n) {
            ops.add(
                InsertionSortOp(
                    id = stepId,
                    pass = 1,
                    type = PuzzleOperationType.COMPARE_SEARCH,
                    title = "Pattern Longer Than Text ($m > $n)",
                    prompt = "Pattern \"$pattern\" (length $m) is longer than text \"$text\" (length $n). Can it match?",
                    array = chars,
                    keyValue = m,
                    compareIndex = 0,
                    expectedShiftRequired = false,
                    explanation = "Pattern length ($m) > text length ($n) → Not found."
                )
            )
            return ops
        }

        val matches = mutableListOf<Int>()
        for (i in 0..(n - m)) {
            var j = 0
            while (j < m && text[i + j] == pattern[j]) {
                j++
            }
            val isMatch = j == m
            if (isMatch) matches.add(i)
            ops.add(
                InsertionSortOp(
                    id = stepId++,
                    pass = i + 1,
                    type = PuzzleOperationType.COMPARE_SEARCH,
                    title = "Alignment at Index $i: \"${text.substring(i, i + m)}\" vs \"$pattern\"",
                    prompt = "Does \"$pattern\" match \"$text\" starting at index $i?",
                    array = chars,
                    keyValue = i,
                    compareIndex = i,
                    expectedShiftRequired = isMatch,
                    explanation = if (isMatch) {
                        "Complete match at index $i! (Matches: [${matches.joinToString(", ")}])"
                    } else {
                        "Mismatch at offset $j ('${text[i + j]}' != '${pattern[j]}'). Shift to index ${i + 1}."
                    }
                )
            )
        }
        return ops
    }

    fun generateSinglyLinkedListOperations(input: List<Int>): List<InsertionSortOp> {
        if (input.isEmpty()) return emptyList()
        return input.mapIndexed { i, value ->
            InsertionSortOp(
                id = i + 1,
                pass = i + 1,
                type = PuzzleOperationType.SELECT_KEY,
                title = if (i == 0) "Start at Head ($value)" else "Follow next → Node $value",
                prompt = if (i == 0) "Select head node ($value) at index 0." else "Select next node ($value) at index $i.",
                array = input,
                keyValue = value,
                targetIndex = i,
                explanation = if (i == input.lastIndex) {
                    "Visited node $value. Its next pointer is NULL, so traversal stops."
                } else {
                    "Visited node $value; follow next pointer to ${input[i + 1]}."
                }
            )
        }
    }

    fun generateDoublyLinkedListOperations(input: List<Int>): List<InsertionSortOp> {
        if (input.isEmpty()) return emptyList()
        val ops = mutableListOf<InsertionSortOp>()
        var stepId = 1
        for (i in input.indices) {
            ops.add(
                InsertionSortOp(
                    id = stepId++,
                    pass = stepId,
                    type = PuzzleOperationType.SELECT_KEY,
                    title = "Forward: ${if (i == 0) "Head" else "next →"} ${input[i]}",
                    prompt = "Forward traversal: select node ${input[i]} at index $i.",
                    array = input,
                    keyValue = input[i],
                    targetIndex = i,
                    explanation = if (i == input.lastIndex) {
                        "Reached tail (${input[i]}). Next is NULL; now traverse backward via prev."
                    } else {
                        "Visited ${input[i]} moving forward via next."
                    }
                )
            )
        }
        for (i in input.indices.reversed()) {
            ops.add(
                InsertionSortOp(
                    id = stepId++,
                    pass = stepId,
                    type = PuzzleOperationType.SELECT_KEY,
                    title = "Backward: ${if (i == input.lastIndex) "Tail" else "← prev"} ${input[i]}",
                    prompt = "Backward traversal: select node ${input[i]} at index $i.",
                    array = input,
                    keyValue = input[i],
                    targetIndex = i,
                    explanation = if (i == 0) {
                        "Reached head (${input[i]}). Prev is NULL; bidirectional traversal complete!"
                    } else {
                        "Visited ${input[i]} moving backward via prev."
                    }
                )
            )
        }
        return ops
    }

    fun generateCircularLinkedListOperations(input: List<Int>): List<InsertionSortOp> {
        if (input.isEmpty()) return emptyList()
        return input.mapIndexed { i, value ->
            InsertionSortOp(
                id = i + 1,
                pass = i + 1,
                type = PuzzleOperationType.SELECT_KEY,
                title = if (i == 0) "Start at Head ($value)" else "Ring next → Node $value",
                prompt = if (i == 0) "Select head node ($value) at index 0." else "Select next node ($value) at index $i.",
                array = input,
                keyValue = value,
                targetIndex = i,
                explanation = if (i == input.lastIndex) {
                    "Visited last node $value; its next pointer points back to Head (${input[0]}). Stop to avoid infinite loop!"
                } else {
                    "Visited node $value; follow next pointer to ${input[i + 1]}."
                }
            )
        }
    }

    fun generateLinkedListInsertionDeletionOperations(
        input: List<Int>,
        mode: String = "INSERT",
        value: Int = 15,
        position: Int = 2
    ): List<InsertionSortOp> {
        val ops = mutableListOf<InsertionSortOp>()
        var stepId = 1
        if (mode == "DELETE") {
            if (input.isEmpty() || position < 1 || position > input.size) return emptyList()
            val targetIdx = position - 1
            val removedVal = input[targetIdx]
            val updated = input.toMutableList().apply { removeAt(targetIdx) }
            if (targetIdx > 0) {
                ops.add(
                    InsertionSortOp(
                        id = stepId++,
                        pass = 1,
                        type = PuzzleOperationType.SELECT_KEY,
                        title = "Locate Predecessor (Position ${position - 1})",
                        prompt = "Select node ${input[targetIdx - 1]} (index ${targetIdx - 1}) before target $removedVal.",
                        array = input,
                        keyValue = input[targetIdx - 1],
                        targetIndex = targetIdx - 1,
                        explanation = "Located predecessor ${input[targetIdx - 1]} at index ${targetIdx - 1}."
                    )
                )
            }
            ops.add(
                InsertionSortOp(
                    id = stepId,
                    pass = 2,
                    type = PuzzleOperationType.SELECT_KEY,
                    title = "Delete Node $removedVal (Position $position)",
                    prompt = "Select node $removedVal (index $targetIdx) to unlink it.",
                    array = input,
                    expectedArray = updated,
                    keyValue = removedVal,
                    targetIndex = targetIdx,
                    explanation = if (targetIdx == 0) {
                        "Updated head to ${updated.firstOrNull() ?: "NULL"}, removing $removedVal."
                    } else {
                        "Rewired ${input[targetIdx - 1]}.next to ${input.getOrNull(targetIdx + 1) ?: "NULL"}, removing $removedVal."
                    }
                )
            )
            return ops
        }

        if (position < 1 || position > input.size + 1) return emptyList()
        val insertIdx = position - 1
        val updated = input.toMutableList().apply { add(insertIdx, value) }
        if (input.isNotEmpty() && insertIdx > 0) {
            ops.add(
                InsertionSortOp(
                    id = stepId,
                    pass = 1,
                    type = PuzzleOperationType.SELECT_KEY,
                    title = "Locate Predecessor for Insert($value at pos $position)",
                    prompt = "Select node ${input[insertIdx - 1]} (index ${insertIdx - 1}) whose next will point to $value.",
                    array = input,
                    expectedArray = updated,
                    keyValue = input[insertIdx - 1],
                    targetIndex = insertIdx - 1,
                    explanation = "Set $value.next = ${input.getOrNull(insertIdx) ?: "NULL"}, then ${input[insertIdx - 1]}.next = $value."
                )
            )
        } else {
            ops.add(
                InsertionSortOp(
                    id = stepId,
                    pass = 1,
                    type = PuzzleOperationType.SELECT_KEY,
                    title = "Insert $value at Head (Position 1)",
                    prompt = "Confirm inserting $value at head. ${if (input.isNotEmpty()) "Tap current head (${input[0]}) at index 0." else "Tap index 0."}",
                    array = if (input.isNotEmpty()) input else listOf(value),
                    expectedArray = updated,
                    keyValue = input.firstOrNull() ?: value,
                    targetIndex = 0,
                    explanation = "Set $value.next = ${input.firstOrNull() ?: "NULL"} and update head to $value."
                )
            )
        }
        return ops
    }

    fun generateLinkedListReversalOperations(input: List<Int>): List<InsertionSortOp> {
        if (input.isEmpty()) return emptyList()
        val reversed = input.reversed()
        return input.mapIndexed { i, value ->
            val prevVal = if (i == 0) "NULL" else input[i - 1].toString()
            val nextVal = if (i == input.lastIndex) "NULL" else input[i + 1].toString()
            InsertionSortOp(
                id = i + 1,
                pass = i + 1,
                type = PuzzleOperationType.SELECT_KEY,
                title = "Step ${i + 1}: Reverse $value.next → $prevVal",
                prompt = "Save next=$nextVal, then select current node $value (index $i) to point its next to $prevVal.",
                array = input,
                expectedArray = if (i == input.lastIndex) reversed else null,
                keyValue = value,
                targetIndex = i,
                explanation = "Saved next=$nextVal, set $value.next=$prevVal, moved prev=$value and current=$nextVal."
            )
        }
    }

    fun generateStackOperations(input: List<Int>): List<InsertionSortOp> {
        if (input.isEmpty()) return emptyList()
        val stack = mutableListOf<Int>()
        val ops = mutableListOf<InsertionSortOp>()
        var stepId = 1
        for (v in input) {
            stack.add(v)
            ops.add(
                InsertionSortOp(
                    id = stepId++,
                    pass = stepId,
                    type = PuzzleOperationType.SELECT_KEY,
                    title = "PUSH($v)",
                    prompt = "Pushed $v onto stack. Tap new TOP element (index ${stack.lastIndex}).",
                    array = stack.toList(),
                    keyValue = v,
                    targetIndex = stack.lastIndex,
                    explanation = "PUSH($v) → Stack: [${stack.joinToString(", ")}], TOP = $v."
                )
            )
        }
        val topIdx = stack.lastIndex
        ops.add(
            InsertionSortOp(
                id = stepId++,
                pass = stepId,
                type = PuzzleOperationType.SELECT_KEY,
                title = "PEEK()",
                prompt = "PEEK returns TOP without removing it. Tap TOP (index $topIdx).",
                array = stack.toList(),
                keyValue = stack[topIdx],
                targetIndex = topIdx,
                explanation = "PEEK() returned ${stack[topIdx]}. Stack unchanged."
            )
        )
        val popped = stack.removeAt(stack.lastIndex)
        if (stack.isNotEmpty()) {
            ops.add(
                InsertionSortOp(
                    id = stepId,
                    pass = stepId,
                    type = PuzzleOperationType.SELECT_KEY,
                    title = "POP() → Removed $popped",
                    prompt = "POP() removed $popped. Tap new TOP (index ${stack.lastIndex}).",
                    array = stack.toList(),
                    keyValue = stack.last(),
                    targetIndex = stack.lastIndex,
                    explanation = "POP() removed $popped. Stack: [${stack.joinToString(", ")}]."
                )
            )
        }
        return ops
    }

    fun generateStackPushPopOperations(input: List<Int>): List<InsertionSortOp> {
        if (input.isEmpty()) return emptyList()
        val stack = mutableListOf<Int>()
        return input.mapIndexed { idx, v ->
            stack.add(v)
            InsertionSortOp(
                id = idx + 1,
                pass = idx + 1,
                type = PuzzleOperationType.SELECT_KEY,
                title = "top++ → Push $v at top=$idx",
                prompt = "TOP incremented to $idx. Tap stack[$idx] ($v).",
                array = stack.toList(),
                keyValue = v,
                targetIndex = idx,
                explanation = "top = $idx, stack[top] = $v."
            )
        }
    }

    fun generateInfixToPostfixOperations(expr: String): List<InsertionSortOp> {
        val text = expr.replace(" ", "")
        if (text.isEmpty()) return emptyList()
        val chars = text.map { it.code }
        val ops = mutableListOf<InsertionSortOp>()
        var stepId = 1
        for (i in text.indices) {
            val ch = text[i]
            ops.add(
                InsertionSortOp(
                    id = stepId++,
                    pass = i + 1,
                    type = PuzzleOperationType.SELECT_KEY,
                    title = if (ch.isLetterOrDigit()) "Operand '$ch' → Output" else "Operator '$ch' → Stack",
                    prompt = "Tap index $i ('$ch') to process it.",
                    array = chars,
                    keyValue = ch.code,
                    targetIndex = i,
                    explanation = if (ch.isLetterOrDigit()) "Appended operand '$ch' to postfix output." else "Processed operator '$ch' on operator stack."
                )
            )
        }
        return ops
    }

    fun generateBalancedParenthesesOperations(expr: String): List<InsertionSortOp> {
        val text = expr.trim()
        if (text.isEmpty()) return emptyList()
        val chars = text.map { it.code }
        val pairs = mapOf(')' to '(', '}' to '{', ']' to '[')
        val stack = mutableListOf<Char>()
        val ops = mutableListOf<InsertionSortOp>()
        var stepId = 1
        var balanced = true

        for (i in text.indices) {
            val ch = text[i]
            if (ch == '(' || ch == '{' || ch == '[') {
                stack.add(ch)
                ops.add(
                    InsertionSortOp(
                        id = stepId++,
                        pass = i + 1,
                        type = PuzzleOperationType.SELECT_KEY,
                        title = "Char '$ch' (Index $i): Push",
                        prompt = "'$ch' is an opening bracket. Tap index $i to push it.",
                        array = chars,
                        keyValue = ch.code,
                        targetIndex = i,
                        explanation = "Pushed '$ch'. Stack: [${stack.joinToString(", ")}]."
                    )
                )
            } else if (pairs.containsKey(ch)) {
                val top = stack.lastOrNull()
                val matches = top == pairs[ch]
                if (matches) stack.removeAt(stack.lastIndex) else balanced = false
                ops.add(
                    InsertionSortOp(
                        id = stepId++,
                        pass = i + 1,
                        type = PuzzleOperationType.COMPARE_SEARCH,
                        title = "Char '$ch' (Index $i): Match Top '${top ?: "EMPTY"}'?",
                        prompt = "Does closing '$ch' match top '${top ?: "EMPTY"}'?",
                        array = chars,
                        keyValue = pairs[ch]!!.code,
                        compareIndex = i,
                        expectedShiftRequired = matches,
                        explanation = if (matches) {
                            "Matched '$top' with '$ch' and popped."
                        } else {
                            "Mismatch! '$ch' does not match '${top ?: "EMPTY"}' → Not balanced."
                        }
                    )
                )
                if (!matches) break
            }
        }
        if (balanced && stack.isNotEmpty()) {
            ops.add(
                InsertionSortOp(
                    id = stepId,
                    pass = text.length + 1,
                    type = PuzzleOperationType.COMPARE_SEARCH,
                    title = "End of Expression: Stack Not Empty",
                    prompt = "Unclosed brackets remain: [${stack.joinToString(", ")}]. Is it balanced?",
                    array = chars,
                    keyValue = 0,
                    compareIndex = text.lastIndex,
                    expectedShiftRequired = false,
                    explanation = "Stack still contains [${stack.joinToString(", ")}] → Not balanced!"
                )
            )
        }
        return ops
    }

    fun generateNextGreaterElementOperations(input: List<Int>): List<InsertionSortOp> {
        if (input.isEmpty()) return emptyList()
        val res = MutableList(input.size) { -1 }
        val stack = mutableListOf<Int>()
        val ops = mutableListOf<InsertionSortOp>()
        for (i in input.indices) {
            while (stack.isNotEmpty() && input[stack.last()] < input[i]) {
                val idx = stack.removeAt(stack.lastIndex)
                res[idx] = input[i]
            }
            stack.add(i)
            ops.add(
                InsertionSortOp(
                    id = i + 1,
                    pass = i + 1,
                    type = PuzzleOperationType.SELECT_KEY,
                    title = "Process ${input[i]} (Index $i)",
                    prompt = "Tap ${input[i]} at index $i to update the monotonic decreasing stack.",
                    array = input,
                    expectedArray = res.toList(),
                    keyValue = input[i],
                    targetIndex = i,
                    explanation = "Processed ${input[i]}. Next Greater so far: [${res.joinToString(", ")}]."
                )
            )
        }
        return ops
    }

    fun generateSimpleQueueOperations(input: List<Int>): List<InsertionSortOp> {
        if (input.isEmpty()) return emptyList()
        val queue = mutableListOf<Int>()
        val ops = mutableListOf<InsertionSortOp>()
        var stepId = 1
        for (v in input) {
            queue.add(v)
            ops.add(
                InsertionSortOp(
                    id = stepId++,
                    pass = stepId,
                    type = PuzzleOperationType.SELECT_KEY,
                    title = "ENQUEUE($v)",
                    prompt = "Enqueued $v at REAR (index ${queue.lastIndex}). Tap REAR.",
                    array = queue.toList(),
                    keyValue = v,
                    targetIndex = queue.lastIndex,
                    explanation = "ENQUEUE($v) → Queue: [${queue.joinToString(", ")}], FRONT=0, REAR=${queue.lastIndex}."
                )
            )
        }
        ops.add(
            InsertionSortOp(
                id = stepId++,
                pass = stepId,
                type = PuzzleOperationType.SELECT_KEY,
                title = "PEEK()",
                prompt = "PEEK returns FRONT without removing it. Tap FRONT (index 0).",
                array = queue.toList(),
                keyValue = queue[0],
                targetIndex = 0,
                explanation = "PEEK() returned ${queue[0]}. Queue unchanged."
            )
        )
        val removed = queue.removeAt(0)
        if (queue.isNotEmpty()) {
            ops.add(
                InsertionSortOp(
                    id = stepId,
                    pass = stepId,
                    type = PuzzleOperationType.SELECT_KEY,
                    title = "DEQUEUE() → Removed $removed",
                    prompt = "DEQUEUE() removed $removed. Tap new FRONT (index 0, value ${queue[0]}).",
                    array = queue.toList(),
                    keyValue = queue[0],
                    targetIndex = 0,
                    explanation = "DEQUEUE() removed $removed. Queue: [${queue.joinToString(", ")}]."
                )
            )
        }
        return ops
    }

    fun generateCircularQueueOperations(input: List<Int>, capacity: Int = 5): List<InsertionSortOp> {
        if (input.isEmpty()) return emptyList()
        val cap = kotlin.math.max(capacity, input.size)
        val ring = MutableList<Int?>(cap) { null }
        var front = 0
        var rear = -1
        var size = 0
        val ops = mutableListOf<InsertionSortOp>()
        var stepId = 1

        for (v in input) {
            if (size == cap) break
            rear = (rear + 1) % cap
            ring[rear] = v
            size++
            ops.add(
                InsertionSortOp(
                    id = stepId++,
                    pass = stepId,
                    type = PuzzleOperationType.SELECT_KEY,
                    title = "ENQUEUE($v) at REAR=$rear",
                    prompt = "Enqueued $v at (REAR + 1) % $cap = $rear. Tap slot $rear.",
                    array = ring.toList(),
                    keyValue = v,
                    targetIndex = rear,
                    explanation = "ENQUEUE($v) → FRONT=$front, REAR=$rear, size=$size/$cap."
                )
            )
        }
        if (size > 0) {
            val removed = ring[front]
            ring[front] = null
            front = (front + 1) % cap
            size--
            ops.add(
                InsertionSortOp(
                    id = stepId,
                    pass = stepId,
                    type = PuzzleOperationType.SELECT_KEY,
                    title = "DEQUEUE() → Removed $removed",
                    prompt = "FRONT moved to (FRONT + 1) % $cap = $front. Tap slot $front.",
                    array = ring.toList(),
                    expectedArray = ring.toList(),
                    keyValue = ring[front] ?: 0,
                    targetIndex = front,
                    explanation = "DEQUEUE() removed $removed. FRONT=$front, REAR=$rear, size=$size/$cap."
                )
            )
        }
        return ops
    }

    fun generatePriorityQueueOperations(input: List<Int>): List<InsertionSortOp> {
        if (input.isEmpty()) return emptyList()
        data class PqItem(val priority: Int, val order: Int)
        val items = input.mapIndexed { idx, p -> PqItem(p, idx) }.toMutableList()
        val ops = mutableListOf<InsertionSortOp>()
        val extracted = mutableListOf<Int>()
        var stepId = 1

        while (items.isNotEmpty()) {
            var bestIdx = 0
            for (i in 1 until items.size) {
                if (items[i].priority < items[bestIdx].priority ||
                    (items[i].priority == items[bestIdx].priority && items[i].order < items[bestIdx].order)
                ) {
                    bestIdx = i
                }
            }
            val chosen = items[bestIdx]
            val currentPriorities = items.map { it.priority }
            items.removeAt(bestIdx)
            extracted.add(chosen.priority)
            ops.add(
                InsertionSortOp(
                    id = stepId++,
                    pass = stepId,
                    type = PuzzleOperationType.SELECT_KEY,
                    title = "Extract Highest Priority (p=${chosen.priority})",
                    prompt = "Smaller number = higher priority (FIFO tie-break). Tap next element to extract.",
                    array = currentPriorities,
                    expectedArray = extracted.toList(),
                    keyValue = chosen.priority,
                    targetIndex = bestIdx,
                    explanation = "Extracted priority ${chosen.priority}. Order: [${extracted.joinToString(" → ")}]."
                )
            )
        }
        return ops
    }

    fun generateDequeOperations(input: List<Int>, capacity: Int = 5): List<InsertionSortOp> {
        if (input.isEmpty()) return emptyList()
        val cap = kotlin.math.max(capacity, input.size)
        val ring = MutableList<Int?>(cap) { null }
        var front = 0
        var rear = -1
        var size = 0
        val ops = mutableListOf<InsertionSortOp>()
        var stepId = 1

        for (i in input.indices) {
            val v = input[i]
            if (size == cap) break
            if (i % 2 == 0) {
                rear = (rear + 1) % cap
                ring[rear] = v
                size++
                ops.add(
                    InsertionSortOp(
                        id = stepId++,
                        pass = stepId,
                        type = PuzzleOperationType.SELECT_KEY,
                        title = "INSERT_REAR($v) at $rear",
                        prompt = "Inserted $v at REAR = (REAR + 1) % $cap = $rear. Tap index $rear.",
                        array = ring.toList(),
                        keyValue = v,
                        targetIndex = rear,
                        explanation = "INSERT_REAR($v) → FRONT=$front, REAR=$rear, size=$size/$cap."
                    )
                )
            } else {
                front = (front - 1 + cap) % cap
                ring[front] = v
                size++
                ops.add(
                    InsertionSortOp(
                        id = stepId++,
                        pass = stepId,
                        type = PuzzleOperationType.SELECT_KEY,
                        title = "INSERT_FRONT($v) at $front",
                        prompt = "Inserted $v at FRONT = (FRONT - 1 + $cap) % $cap = $front. Tap index $front.",
                        array = ring.toList(),
                        keyValue = v,
                        targetIndex = front,
                        explanation = "INSERT_FRONT($v) → FRONT=$front, REAR=$rear, size=$size/$cap."
                    )
                )
            }
        }
        return ops
    }

    fun generateRecursionIntroOperations(nInput: Int = 3): List<InsertionSortOp> {
        val n = nInput.coerceIn(0, 6)
        val stack = mutableListOf<Int>()
        val ops = mutableListOf<InsertionSortOp>()
        var stepId = 1
        for (k in n downTo 0) {
            stack.add(k)
            val isBase = k == 0
            ops.add(
                InsertionSortOp(
                    id = stepId++,
                    pass = stepId,
                    type = PuzzleOperationType.SELECT_KEY,
                    title = if (isBase) "Base Case: f(0)" else "Push Frame: f($k)",
                    prompt = if (isBase) "Base case f(0) reached. Tap top frame (index ${stack.lastIndex})." else "Pushed f($k). Tap top frame (index ${stack.lastIndex}).",
                    array = stack.toList(),
                    keyValue = k,
                    targetIndex = stack.lastIndex,
                    explanation = if (isBase) "Base case f(0) returns; unwind stack!" else "f($k) calls f(${k - 1})."
                )
            )
        }
        return ops
    }

    fun generateFactorialOperations(nInput: Int = 4): List<InsertionSortOp> {
        val n = nInput.coerceIn(0, 6)
        val frames = (n downTo 0).toList()
        val ops = mutableListOf<InsertionSortOp>()
        var acc = 1
        var stepId = 1
        for (i in frames.lastIndex downTo 0) {
            val k = frames[i]
            if (k > 0) acc *= k
            ops.add(
                InsertionSortOp(
                    id = stepId++,
                    pass = stepId,
                    type = PuzzleOperationType.SELECT_KEY,
                    title = if (k == 0) "Base Case: 0! = 1" else "Unwind: $k! = $acc",
                    prompt = "Tap frame $k (index $i) to compute ${if (k == 0) "1" else "$k! = $acc"}.",
                    array = frames,
                    expectedArray = listOf(acc),
                    keyValue = k,
                    targetIndex = i,
                    explanation = if (k == 0) "0! = 1 (base case)." else "$k! = $k × ${k - 1}! = $acc."
                )
            )
        }
        return ops
    }

    fun generateFibonacciOperations(nInput: Int = 4): List<InsertionSortOp> {
        val n = nInput.coerceIn(0, 5)
        val ops = mutableListOf<InsertionSortOp>()
        var stepId = 1
        fun fib(k: Int): Int {
            if (k <= 1) {
                ops.add(
                    InsertionSortOp(
                        id = stepId++,
                        pass = stepId,
                        type = PuzzleOperationType.SELECT_KEY,
                        title = "Base Case: F($k) = $k",
                        prompt = "F($k) returns $k. Tap index 0.",
                        array = listOf(k),
                        expectedArray = listOf(k),
                        keyValue = k,
                        targetIndex = 0,
                        explanation = "Base case F($k) = $k."
                    )
                )
                return k
            }
            val l = fib(k - 1)
            val r = fib(k - 2)
            val sum = l + r
            ops.add(
                InsertionSortOp(
                    id = stepId++,
                    pass = stepId,
                    type = PuzzleOperationType.SELECT_KEY,
                    title = "Combine: F($k) = F(${k - 1}) + F(${k - 2}) = $sum",
                    prompt = "F(${k - 1})=$l + F(${k - 2})=$r = $sum. Tap index 0.",
                    array = listOf(sum, l, r),
                    expectedArray = listOf(sum),
                    keyValue = sum,
                    targetIndex = 0,
                    explanation = "F($k) = $l + $r = $sum."
                )
            )
            return sum
        }
        fib(n)
        return ops
    }

    fun generateRecursiveBinarySearchOperations(input: List<Int>, target: Int = 12): List<InsertionSortOp> =
        generateBinarySearchOperations(input, target)

    fun generateTowerOfHanoiOperations(nInput: Int = 3): List<InsertionSortOp> {
        val n = nInput.coerceIn(1, 3)
        val ops = mutableListOf<InsertionSortOp>()
        var stepId = 1
        fun hanoi(disks: Int, from: Char, aux: Char, to: Char) {
            if (disks == 0) return
            hanoi(disks - 1, from, to, aux)
            ops.add(
                InsertionSortOp(
                    id = stepId++,
                    pass = stepId,
                    type = PuzzleOperationType.SELECT_KEY,
                    title = "Move Disk $disks: $from → $to",
                    prompt = "Move Disk $disks from Peg $from to Peg $to. Tap index 0.",
                    array = listOf(disks),
                    expectedArray = listOf(disks),
                    keyValue = disks,
                    targetIndex = 0,
                    explanation = "Moved Disk $disks from $from to $to."
                )
            )
            hanoi(disks - 1, aux, from, to)
        }
        hanoi(n, 'A', 'B', 'C')
        return ops
    }

    fun generateBinaryTreeAnatomyOperations(input: List<Int>): List<InsertionSortOp> {
        if (input.isEmpty()) return emptyList()
        val height = kotlin.math.floor(kotlin.math.log2(input.size.toDouble())).toInt() + 1
        val ops = mutableListOf(
            InsertionSortOp(
                id = 1,
                pass = 1,
                type = PuzzleOperationType.SELECT_KEY,
                title = "Identify Root Node (${input[0]})",
                prompt = "Tap root node at index 0.",
                array = input,
                keyValue = input[0],
                targetIndex = 0,
                explanation = "Root is ${input[0]} (index 0). Tree height = $height."
            )
        )
        if (input.size > 1) {
            ops.add(
                InsertionSortOp(
                    id = 2,
                    pass = 2,
                    type = PuzzleOperationType.SELECT_KEY,
                    title = "Identify Left Child (${input[1]})",
                    prompt = "Left child of root is at 2*0 + 1 = 1. Tap index 1.",
                    array = input,
                    keyValue = input[1],
                    targetIndex = 1,
                    explanation = "Left child of ${input[0]} is ${input[1]} at index 1."
                )
            )
        }
        return ops
    }

    fun generateBstSearchOperations(input: List<Int>, target: Int = 15): List<InsertionSortOp> {
        if (input.isEmpty()) return emptyList()
        val ops = mutableListOf<InsertionSortOp>()
        var idx = 0
        var stepId = 1
        while (idx < input.size) {
            val v = input[idx]
            val decision = when {
                v == target -> "FOUND"
                target < v -> "LEFT"
                else -> "RIGHT"
            }
            ops.add(
                InsertionSortOp(
                    id = stepId++,
                    pass = stepId,
                    type = PuzzleOperationType.COMPARE_BINARY,
                    title = "BST Node $v (Index $idx) vs Target $target",
                    prompt = "Compare target $target with node $v. Which branch?",
                    array = input,
                    keyValue = target,
                    compareIndex = idx,
                    expectedDecision = decision,
                    explanation = when (decision) {
                        "FOUND" -> "Found $target at index $idx!"
                        "LEFT" -> "$target < $v, go left (index ${2 * idx + 1})."
                        else -> "$target > $v, go right (index ${2 * idx + 2})."
                    }
                )
            )
            if (decision == "FOUND") break
            idx = if (decision == "LEFT") 2 * idx + 1 else 2 * idx + 2
        }
        return ops
    }

    fun generateTreeLevelOrderOperations(input: List<Int>): List<InsertionSortOp> {
        if (input.isEmpty()) return emptyList()
        return input.mapIndexed { i, v ->
            InsertionSortOp(
                id = i + 1,
                pass = i + 1,
                type = PuzzleOperationType.SELECT_KEY,
                title = "BFS Visit $v (Index $i)",
                prompt = "Level-order BFS visits left-to-right. Tap index $i.",
                array = input,
                keyValue = v,
                targetIndex = i,
                explanation = "Dequeued and visited $v (index $i)."
            )
        }
    }

    private fun generateDfsOrderOperations(input: List<Int>, orderType: String): List<InsertionSortOp> {
        if (input.isEmpty()) return emptyList()
        val order = mutableListOf<Int>()
        fun dfs(i: Int) {
            if (i >= input.size) return
            if (orderType == "NLR") order.add(i)
            dfs(2 * i + 1)
            if (orderType == "LNR") order.add(i)
            dfs(2 * i + 2)
            if (orderType == "LRN") order.add(i)
        }
        dfs(0)
        return order.mapIndexed { step, nodeIdx ->
            InsertionSortOp(
                id = step + 1,
                pass = step + 1,
                type = PuzzleOperationType.SELECT_KEY,
                title = "$orderType Step ${step + 1}: Visit ${input[nodeIdx]}",
                prompt = "Tap next $orderType node: ${input[nodeIdx]} (index $nodeIdx).",
                array = input,
                expectedArray = order.map { input[it] },
                keyValue = input[nodeIdx],
                targetIndex = nodeIdx,
                explanation = "Visited ${input[nodeIdx]} in $orderType order."
            )
        }
    }

    fun generateTreeInorderOperations(input: List<Int>): List<InsertionSortOp> = generateDfsOrderOperations(input, "LNR")
    fun generateTreePreorderOperations(input: List<Int>): List<InsertionSortOp> = generateDfsOrderOperations(input, "NLR")
    fun generateTreePostorderOperations(input: List<Int>): List<InsertionSortOp> = generateDfsOrderOperations(input, "LRN")

    fun generateAvlRightRotationOperations(input: List<Int>): List<InsertionSortOp> {
        if (input.size < 3) return emptyList()
        val z = input[0]
        val y = input[1]
        val x = input[2]
        val balanced = listOf(y, x, z)
        return listOf(
            InsertionSortOp(
                id = 1,
                pass = 1,
                type = PuzzleOperationType.SELECT_KEY,
                title = "Identify Unbalanced Node ($z)",
                prompt = "Left-Left imbalance at $z (BF = +2). Tap index 0.",
                array = listOf(z, y, x),
                keyValue = z,
                targetIndex = 0,
                explanation = "Node $z has balance factor +2. Perform Right Rotation."
            ),
            InsertionSortOp(
                id = 2,
                pass = 2,
                type = PuzzleOperationType.SELECT_KEY,
                title = "New Root After Right Rotation ($y)",
                prompt = "After right rotation, $y becomes root. Tap index 0.",
                array = balanced,
                expectedArray = balanced,
                keyValue = y,
                targetIndex = 0,
                explanation = "Right rotation complete: [${balanced.joinToString(", ")}] is balanced!"
            )
        )
    }

    private val defaultGraphAdj = listOf(
        listOf(1, 2),
        listOf(0, 3),
        listOf(0, 3, 4),
        listOf(1, 2, 4),
        listOf(2, 3)
    )

    fun generateGraphRepresentationOperations(input: List<Int>): List<InsertionSortOp> {
        val verts = if (input.isNotEmpty()) input else listOf(0, 1, 2, 3, 4)
        return verts.take(3).mapIndexed { i, v ->
            val nbrs = defaultGraphAdj.getOrNull(v)?.joinToString(", ") ?: ""
            InsertionSortOp(
                id = i + 1,
                pass = i + 1,
                type = PuzzleOperationType.SELECT_KEY,
                title = "Inspect Vertex $v Adjacency List",
                prompt = "Tap vertex $v (index $i) to inspect neighbors [$nbrs].",
                array = verts,
                keyValue = v,
                targetIndex = i,
                explanation = "Vertex $v connects to [$nbrs]."
            )
        }
    }

    fun generateGraphBfsOperations(): List<InsertionSortOp> {
        val n = defaultGraphAdj.size
        val visited = BooleanArray(n)
        val q = ArrayDeque<Int>()
        val order = mutableListOf<Int>()
        q.add(0)
        visited[0] = true
        while (q.isNotEmpty()) {
            val u = q.removeFirst()
            order.add(u)
            for (v in defaultGraphAdj[u]) {
                if (!visited[v]) {
                    visited[v] = true
                    q.add(v)
                }
            }
        }
        return order.mapIndexed { step, u ->
            InsertionSortOp(
                id = step + 1,
                pass = step + 1,
                type = PuzzleOperationType.SELECT_KEY,
                title = "BFS Visit Vertex $u",
                prompt = "Tap next BFS vertex $u (index $u).",
                array = listOf(0, 1, 2, 3, 4),
                expectedArray = order,
                keyValue = u,
                targetIndex = u,
                explanation = "Visited $u in BFS order."
            )
        }
    }

    fun generateGraphDfsOperations(): List<InsertionSortOp> {
        val n = defaultGraphAdj.size
        val visited = BooleanArray(n)
        val order = mutableListOf<Int>()
        fun dfs(u: Int) {
            visited[u] = true
            order.add(u)
            for (v in defaultGraphAdj[u]) {
                if (!visited[v]) dfs(v)
            }
        }
        dfs(0)
        return order.mapIndexed { step, u ->
            InsertionSortOp(
                id = step + 1,
                pass = step + 1,
                type = PuzzleOperationType.SELECT_KEY,
                title = "DFS Visit Vertex $u",
                prompt = "Tap next DFS vertex $u (index $u).",
                array = listOf(0, 1, 2, 3, 4),
                expectedArray = order,
                keyValue = u,
                targetIndex = u,
                explanation = "Visited $u in DFS order."
            )
        }
    }

    fun generateGraphShortestPathOperations(target: Int = 4): List<InsertionSortOp> {
        val n = defaultGraphAdj.size
        val dist = IntArray(n) { -1 }
        val parent = IntArray(n) { -1 }
        val q = ArrayDeque<Int>()
        q.add(0)
        dist[0] = 0
        while (q.isNotEmpty()) {
            val u = q.removeFirst()
            if (u == target) break
            for (v in defaultGraphAdj[u]) {
                if (dist[v] == -1) {
                    dist[v] = dist[u] + 1
                    parent[v] = u
                    q.add(v)
                }
            }
        }
        val path = mutableListOf<Int>()
        if (target in 0 until n && dist[target] != -1) {
            var cur = target
            while (cur != -1) {
                path.add(0, cur)
                cur = parent[cur]
            }
        }
        if (path.isEmpty()) return emptyList()
        return path.mapIndexed { step, u ->
            InsertionSortOp(
                id = step + 1,
                pass = step + 1,
                type = PuzzleOperationType.SELECT_KEY,
                title = "Shortest Path Step ${step + 1}: Vertex $u",
                prompt = "Tap vertex $u along shortest path (${path.size - 1} edges).",
                array = listOf(0, 1, 2, 3, 4),
                expectedArray = path,
                keyValue = u,
                targetIndex = u,
                explanation = "Shortest path: [${path.joinToString(" → ")}]."
            )
        }
    }

    fun generateDijkstraOperations(): List<InsertionSortOp> {
        val edges = listOf(Triple(0, 1, 4), Triple(0, 2, 1), Triple(2, 1, 2), Triple(1, 3, 1), Triple(2, 3, 5), Triple(3, 4, 3))
        val n = 5
        val dist = IntArray(n) { Int.MAX_VALUE }
        val used = BooleanArray(n)
        dist[0] = 0
        val ops = mutableListOf<InsertionSortOp>()
        var stepId = 1
        for (iter in 0 until n) {
            var u = -1
            for (i in 0 until n) if (!used[i] && (u == -1 || dist[i] < dist[u])) u = i
            if (u == -1 || dist[u] == Int.MAX_VALUE) break
            used[u] = true
            for ((a, b, w) in edges) {
                if (a == u && dist[u] + w < dist[b]) dist[b] = dist[u] + w
                if (b == u && dist[u] + w < dist[a]) dist[a] = dist[u] + w
            }
            val arr = dist.map { if (it == Int.MAX_VALUE) -1 else it }
            ops.add(
                InsertionSortOp(
                    id = stepId++,
                    pass = stepId,
                    type = PuzzleOperationType.SELECT_KEY,
                    title = "Pick Min-Distance Vertex $u (dist=${dist[u]})",
                    prompt = "Tap vertex $u to relax its edges.",
                    array = arr,
                    expectedArray = arr,
                    keyValue = dist[u],
                    targetIndex = u,
                    explanation = "Relaxed edges from $u. Distances: [${arr.joinToString(", ")}]."
                )
            )
        }
        return ops
    }

    fun generateKruskalMstOperations(): List<InsertionSortOp> {
        val edges = listOf(Triple(0, 1, 4), Triple(0, 2, 1), Triple(2, 1, 2), Triple(1, 3, 1), Triple(2, 3, 5), Triple(3, 4, 3))
            .sortedBy { it.third }
        val n = 5
        val parent = IntArray(n) { it }
        fun find(x: Int): Int {
            if (parent[x] != x) parent[x] = find(parent[x])
            return parent[x]
        }
        val ops = mutableListOf<InsertionSortOp>()
        var totalWeight = 0
        var mstEdges = 0
        var stepId = 1
        for ((u, v, w) in edges) {
            val ru = find(u)
            val rv = find(v)
            val accept = ru != rv
            if (accept) {
                parent[ru] = rv
                totalWeight += w
                mstEdges++
            }
            ops.add(
                InsertionSortOp(
                    id = stepId++,
                    pass = stepId,
                    type = PuzzleOperationType.COMPARE_SEARCH,
                    title = "Edge ($u–$v, w=$w)",
                    prompt = "Should edge ($u–$v) with weight $w be added to the MST?",
                    array = listOf(u, v, w),
                    keyValue = w,
                    compareIndex = 2,
                    expectedShiftRequired = accept,
                    explanation = if (accept) "Added ($u–$v, w=$w). Total weight = $totalWeight." else "Rejected ($u–$v, w=$w): forms a cycle!"
                )
            )
            if (mstEdges == n - 1) break
        }
        return ops
    }

    fun generateFractionalKnapsackOperations(): List<InsertionSortOp> {
        val ratios = listOf(6, 5, 4)
        val weights = listOf(10, 20, 30)
        val values = listOf(60, 100, 120)
        var cap = 50
        var total = 0
        return ratios.indices.map { i ->
            val take = kotlin.math.min(cap, weights[i])
            val gained = (take * values[i]) / weights[i]
            cap -= take
            total += gained
            InsertionSortOp(
                id = i + 1,
                pass = i + 1,
                type = PuzzleOperationType.SELECT_KEY,
                title = "Pick Item ${i + 1} (ratio=${ratios[i]}, take=$take/${weights[i]})",
                prompt = "Tap item $i (ratio=${ratios[i]}) to add $gained.",
                array = ratios,
                expectedArray = listOf(total),
                keyValue = ratios[i],
                targetIndex = i,
                explanation = "Took $take/${weights[i]} (+$gained). Remaining cap=$cap, Total=$total."
            )
        }
    }

    fun generateDpOperations(nInput: Int = 5): List<InsertionSortOp> {
        val n = nInput.coerceIn(2, 8)
        val dp = mutableListOf(0, 1)
        val ops = mutableListOf<InsertionSortOp>()
        for (i in 2..n) {
            dp.add(dp[i - 1] + dp[i - 2])
            ops.add(
                InsertionSortOp(
                    id = i - 1,
                    pass = i - 1,
                    type = PuzzleOperationType.SELECT_KEY,
                    title = "DP[$i] = DP[${i - 1}] + DP[${i - 2}] = ${dp[i]}",
                    prompt = "Tap DP[$i] (index $i).",
                    array = dp.toList(),
                    expectedArray = dp.toList(),
                    keyValue = dp[i],
                    targetIndex = i,
                    explanation = "Stored DP[$i] = ${dp[i]} in bottom-up table."
                )
            )
        }
        return ops
    }

    fun generateFourQueensOperations(): List<InsertionSortOp> {
        val cols = listOf(1, 3, 0, 2)
        return cols.mapIndexed { row, col ->
            InsertionSortOp(
                id = row + 1,
                pass = row + 1,
                type = PuzzleOperationType.SELECT_KEY,
                title = "Row $row: Place Queen at Col $col",
                prompt = "Tap safe column $col (index $col) for Row $row.",
                array = listOf(0, 1, 2, 3),
                expectedArray = cols,
                keyValue = col,
                targetIndex = col,
                explanation = "Placed Queen at ($row, $col) with no conflicts."
            )
        }
    }

    fun generateDivideConquerMergeOperations(input: List<Int>): List<InsertionSortOp> =
        generateMergeSortOperations(input)

    fun generateHashingOperations(input: List<Int>, tableSize: Int = 5): List<InsertionSortOp> {
        val vals = if (input.isNotEmpty()) input else listOf(12, 22, 7, 17)
        val buckets = MutableList(tableSize) { mutableListOf<Int>() }
        return vals.mapIndexed { step, k ->
            val h = ((k % tableSize) + tableSize) % tableSize
            buckets[h].add(k)
            InsertionSortOp(
                id = step + 1,
                pass = step + 1,
                type = PuzzleOperationType.SELECT_KEY,
                title = "Hash($k) = $k % $tableSize = $h",
                prompt = "Tap bucket $h (index $h) to insert $k.",
                array = buckets.map { it.size },
                keyValue = k,
                targetIndex = h,
                explanation = "Inserted $k into bucket $h: [${buckets[h].joinToString(" → ")}]."
            )
        }
    }

    fun generateBinaryHeapArrayOperations(input: List<Int>): List<InsertionSortOp> {
        if (input.isEmpty()) return emptyList()
        val ops = mutableListOf(
            InsertionSortOp(
                id = 1,
                pass = 1,
                type = PuzzleOperationType.SELECT_KEY,
                title = "Heap Root (${input[0]})",
                prompt = "Tap Max Heap root at index 0.",
                array = input,
                keyValue = input[0],
                targetIndex = 0,
                explanation = "Root is at index 0 (${input[0]}). Left=2i+1, Right=2i+2."
            )
        )
        if (input.size > 2) {
            ops.add(
                InsertionSortOp(
                    id = 2,
                    pass = 2,
                    type = PuzzleOperationType.SELECT_KEY,
                    title = "Right Child of Root (${input[2]})",
                    prompt = "Right child of 0 is 2*0+2 = 2. Tap index 2.",
                    array = input,
                    keyValue = input[2],
                    targetIndex = 2,
                    explanation = "Right child of ${input[0]} is ${input[2]} at index 2."
                )
            )
        }
        return ops
    }
}
