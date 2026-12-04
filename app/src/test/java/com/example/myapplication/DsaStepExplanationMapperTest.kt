package com.example.myapplication

import com.example.myapplication.data.model.visualizer.DsaVisualizerStep
import com.example.myapplication.data.visualizer.DsaStepExplanationMapper
import org.junit.Assert.assertTrue
import org.junit.Test

class DsaStepExplanationMapperTest {

    @Test
    fun binarySearch_initialAndComparisonAndFound_produceAccurateExplanations() {
        val initStep = DsaVisualizerStep(
            stepIndex = 0,
            totalSteps = 4,
            title = "Initialize",
            description = "Initialize low=0, high=4, target=12",
            actionType = "INIT",
            variables = mapOf("low" to "0", "high" to "4", "target" to "12"),
            targetValue = "12"
        )
        val initExp = DsaStepExplanationMapper.explain("binary-search", initStep)
        assertTrue(initExp.what.contains("low=0"))
        assertTrue(initExp.why.contains("[0..4]"))

        val compareStep = DsaVisualizerStep(
            stepIndex = 1,
            totalSteps = 4,
            title = "Compare",
            description = "Compare arr[2]=8 with target 12",
            actionType = "COMPARE",
            variables = mapOf("low" to "0", "mid" to "2", "high" to "4")
        )
        val compareExp = DsaStepExplanationMapper.explain("binary-search", compareStep)
        assertTrue(compareExp.why.contains("index 2"))

        val updateStep = DsaVisualizerStep(
            stepIndex = 2,
            totalSteps = 4,
            title = "Update",
            description = "8 < 12, set low = 3",
            actionType = "UPDATE",
            variables = mapOf("low" to "3", "high" to "4")
        )
        val updateExp = DsaStepExplanationMapper.explain("binary-search", updateStep)
        assertTrue(updateExp.why.contains("eliminates half"))

        val foundStep = DsaVisualizerStep(
            stepIndex = 3,
            totalSteps = 4,
            title = "Binary Search Complete: Found at [3]",
            description = "Target 12 located in O(log N) iterations.",
            actionType = "FOUND",
            variables = mapOf("foundIndex" to "3", "target" to "12"),
            targetValue = "12",
            isFound = true
        )
        val foundExp = DsaStepExplanationMapper.explain("binary-search", foundStep)
        assertTrue(foundExp.what.contains("12") && foundExp.what.contains("index 3"))
        assertTrue(foundExp.why.contains("matched the target"))
        assertTrue(foundExp.takeaway.contains("arr[mid] == target"))

        val notFoundStep = DsaVisualizerStep(
            stepIndex = 4,
            totalSteps = 5,
            title = "Binary Search Complete: Not Found",
            description = "Target 99 not found in array.",
            actionType = "COMPLETE",
            variables = mapOf("low" to "5", "high" to "4", "target" to "99"),
            targetValue = "99",
            isFound = false
        )
        val notFoundExp = DsaStepExplanationMapper.explain("binary-search", notFoundStep)
        assertTrue(notFoundExp.why.contains("low > high"))
        assertTrue(notFoundExp.takeaway.contains("absent"))
    }

    @Test
    fun bubbleSort_compareSwapUpdateAndComplete_produceAccurateExplanations() {
        val compareStep = DsaVisualizerStep(
            stepIndex = 0,
            totalSteps = 4,
            title = "Compare",
            description = "Compare 5 and 2",
            actionType = "COMPARE",
            arrayElements = listOf(5, 2, 8)
        )
        val compareExp = DsaStepExplanationMapper.explain("bubble-sort", compareStep)
        assertTrue(compareExp.why.contains("adjacent pairs"))

        val swapStep = DsaVisualizerStep(
            stepIndex = 1,
            totalSteps = 4,
            title = "Swap",
            description = "Swap 5 and 2",
            actionType = "SWAP",
            arrayElements = listOf(5, 2, 8),
            swappedIndices = 0 to 1
        )
        val swapExp = DsaStepExplanationMapper.explain("bubble-sort", swapStep)
        assertTrue(swapExp.why.contains("5 and 2"))

        val passStep = DsaVisualizerStep(
            stepIndex = 2,
            totalSteps = 4,
            title = "Pass Complete",
            description = "8 is in final position",
            actionType = "UPDATE",
            sortedIndices = setOf(2)
        )
        val passExp = DsaStepExplanationMapper.explain("bubble-sort", passStep)
        assertTrue(passExp.why.contains("1 element(s)"))

        val completeStep = DsaVisualizerStep(
            stepIndex = 3,
            totalSteps = 4,
            title = "Sorted",
            description = "Array is sorted",
            actionType = "COMPLETE",
            sortedIndices = setOf(0, 1, 2)
        )
        val completeExp = DsaStepExplanationMapper.explain("bubble-sort", completeStep)
        assertTrue(completeExp.takeaway.contains("O(n^2)"))
    }

    @Test
    fun twoPointers_allActionTypes_produceAccurateExplanations() {
        val initStep = DsaVisualizerStep(
            stepIndex = 0,
            totalSteps = 5,
            title = "Two Pointers Initialization: Target Sum = 18",
            description = "Place Left pointer at index 0 and Right pointer at index 6.",
            actionType = "INITIALIZE",
            variables = mapOf("left" to "0", "right" to "6", "targetSum" to "18")
        )
        val initExp = DsaStepExplanationMapper.explain("array_two_pointers", initStep)
        assertTrue(initExp.why.contains("index 0") && initExp.why.contains("index 6"))

        val sumLessStep = DsaVisualizerStep(
            stepIndex = 1,
            totalSteps = 5,
            title = "Evaluate Sum: arr[0] + arr[5] = 16",
            description = "arr[0] (2) + arr[5] (14) = 16. Sum is less than 18, increment Left.",
            actionType = "COMPARE",
            variables = mapOf("L" to "0 (2)", "R" to "5 (14)", "sum" to "16", "target" to "18")
        )
        val sumLessExp = DsaStepExplanationMapper.explain("two-pointers", sumLessStep)
        assertTrue(sumLessExp.why.contains("16 < 18"))
        assertTrue(sumLessExp.why.contains("Moving Left right"))

        val sumGreaterStep = DsaVisualizerStep(
            stepIndex = 2,
            totalSteps = 5,
            title = "Evaluate Sum: arr[0] + arr[6] = 24",
            description = "arr[0] (2) + arr[6] (22) = 24. Sum is greater than 18, decrement Right.",
            actionType = "COMPARE",
            variables = mapOf("L" to "0 (2)", "R" to "6 (22)", "sum" to "24", "target" to "18")
        )
        val sumGreaterExp = DsaStepExplanationMapper.explain("two-pointers", sumGreaterStep)
        assertTrue(sumGreaterExp.why.contains("24 > 18"))
        assertTrue(sumGreaterExp.why.contains("Moving Right left"))

        val foundStep = DsaVisualizerStep(
            stepIndex = 3,
            totalSteps = 5,
            title = "Evaluate Sum: arr[2] + arr[3] = 18",
            description = "arr[2] (7) + arr[3] (11) = 18. Matches target 18!",
            actionType = "FOUND",
            variables = mapOf("L" to "2 (7)", "R" to "3 (11)", "sum" to "18", "target" to "18"),
            isFound = true
        )
        val foundExp = DsaStepExplanationMapper.explain("array_two_pointers", foundStep)
        assertTrue(foundExp.why.contains("2 (7)") && foundExp.why.contains("3 (11)"))
        assertTrue(foundExp.takeaway.contains("O(N)"))

        val notFoundComplete = DsaVisualizerStep(
            stepIndex = 4,
            totalSteps = 5,
            title = "No Pair Matching Target Sum",
            description = "Search space exhausted without finding pair.",
            actionType = "COMPLETE",
            variables = mapOf("targetSum" to "18", "found" to "false")
        )
        val notFoundExp = DsaStepExplanationMapper.explain("array_two_pointers", notFoundComplete)
        assertTrue(notFoundExp.why.contains("crossed"))
        assertTrue(notFoundExp.takeaway.contains("no pair"))
    }

    @Test
    fun allCategories_produceAlgorithmSpecificExplanations() {
        val cases = listOf(
            "prog_big_o" to DsaVisualizerStep(0, 1, "Big-O", "Analyze growth", "PROCESS"),
            "array_sliding_window" to DsaVisualizerStep(0, 1, "Slide", "Slide window", "SLIDE"),
            "search_linear" to DsaVisualizerStep(0, 1, "Linear", "Check index 0", "COMPARE"),
            "sort_quick" to DsaVisualizerStep(0, 1, "Quick", "Partition pivot", "SWAP"),
            "string_palindrome" to DsaVisualizerStep(0, 1, "Palindrome", "Compare ends", "COMPARE"),
            "ll_singly" to DsaVisualizerStep(0, 1, "Insert", "Insert node", "INSERT"),
            "stack_array" to DsaVisualizerStep(0, 1, "Push", "Push 5", "PUSH"),
            "queue_fifo" to DsaVisualizerStep(0, 1, "Dequeue", "Remove front", "DEQUEUE"),
            "rec_factorial" to DsaVisualizerStep(0, 1, "Recurse", "Call f(n-1)", "RECURSE"),
            "tree_bst" to DsaVisualizerStep(0, 1, "BST", "Compare key", "COMPARE"),
            "graph_bfs" to DsaVisualizerStep(0, 1, "BFS", "Visit neighbor", "VISIT"),
            "adv_dp" to DsaVisualizerStep(0, 1, "DP", "Fill table", "UPDATE")
        )
        cases.forEach { (id, step) ->
            val exp = DsaStepExplanationMapper.explain(id, step)
            assertTrue("Expected non-blank what for $id", exp.what.isNotBlank())
            assertTrue("Expected non-blank why for $id", exp.why.isNotBlank())
            assertTrue("Expected non-blank takeaway for $id", exp.takeaway.isNotBlank())
        }
    }

    @Test
    fun genericAlgorithm_usesSafeFallback() {
        val step = DsaVisualizerStep(
            stepIndex = 0,
            totalSteps = 2,
            title = "Visit",
            description = "Visit node A",
            actionType = "VISIT"
        )
        val exp = DsaStepExplanationMapper.explain("bfs-graph", step)
        assertTrue(exp.what == "Visit node A")
        assertTrue(exp.why.isNotBlank())
        assertTrue(exp.takeaway.isNotBlank())
    }
}

