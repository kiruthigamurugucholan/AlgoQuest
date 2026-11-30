package com.example.myapplication

import com.example.myapplication.data.model.response.ApiResponse
import com.example.myapplication.data.model.response.LearningResourceData
import com.example.myapplication.data.model.response.LearningResourceDto
import com.example.myapplication.data.model.response.LearningResourceTopicsData
import com.example.myapplication.data.repository.LearningResourceRepository
import com.example.myapplication.util.LearningResourceTextFormatter
import com.example.myapplication.viewmodel.LearningResourceUiState
import com.example.myapplication.viewmodel.LearningResourceViewModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningResourceTest {

    @Test
    fun testDefaultCatalogHasTwentyTopicsAndFourCategories() {
        val topics = LearningResourceRepository.defaultSupportedTopics
        val categories = LearningResourceRepository.defaultCategories

        assertEquals(20, topics.size)
        assertEquals(4, categories.size)
        assertEquals(20, topics.map { it.slug }.toSet().size)

        val requiredSlugs = setOf(
            "linear_search", "binary_search",
            "bubble_sort", "selection_sort", "insertion_sort", "merge_sort", "quick_sort",
            "array", "linked_list", "stack", "queue", "tree", "binary_tree", "graph", "hash_table",
            "bfs", "dfs", "recursion", "greedy_algorithm", "dynamic_programming"
        )
        assertEquals(requiredSlugs, topics.map { it.slug }.toSet())
    }

    @Test
    fun testTopicQueryNormalization() {
        assertEquals("binary_search", LearningResourceRepository.normalizeTopicQuery("Binary Search"))
        assertEquals("quick_sort", LearningResourceRepository.normalizeTopicQuery("quick-sort"))
        assertEquals("bfs", LearningResourceRepository.normalizeTopicQuery("  BFS  "))
        assertEquals("dynamic_programming", LearningResourceRepository.normalizeTopicQuery("Dynamic   Programming!"))
    }

    @Test
    fun testArraysMemoryAliasMapping() {
        assertEquals("array", LearningResourceRepository.normalizeTopicQuery("arrays_memory"))
        assertEquals("array", LearningResourceRepository.normalizeTopicQuery("Arrays & Memory"))
        assertEquals("array", LearningResourceRepository.normalizeTopicQuery("  arrays_memory  "))
        assertEquals("array", LearningResourceRepository.normalizeTopicQuery("Arrays_Memory"))
        assertEquals("array", LearningResourceRepository.normalizeTopicQuery("arrays"))
        assertEquals("array", LearningResourceRepository.normalizeTopicQuery("Array"))
    }

    @Test
    fun testCanonicalAndAliasTopicSlugsPreserved() {
        assertEquals("binary_search", LearningResourceRepository.normalizeTopicQuery("binary_search"))
        assertEquals("binary_search", LearningResourceRepository.normalizeTopicQuery("Binary Search"))
        assertEquals("merge_sort", LearningResourceRepository.normalizeTopicQuery("merge_sort"))
        assertEquals("merge_sort", LearningResourceRepository.normalizeTopicQuery("mergesort"))
        assertEquals("merge_sort", LearningResourceRepository.normalizeTopicQuery("Merge Sort"))
        assertEquals("bubble_sort", LearningResourceRepository.normalizeTopicQuery("bubble_sort"))
        assertEquals("bubble_sort", LearningResourceRepository.normalizeTopicQuery("Bubble Sort"))
        assertEquals("quick_sort", LearningResourceRepository.normalizeTopicQuery("quick_sort"))
        assertEquals("quick_sort", LearningResourceRepository.normalizeTopicQuery("quicksort"))
        assertEquals("bfs", LearningResourceRepository.normalizeTopicQuery("bfs"))
        assertEquals("bfs", LearningResourceRepository.normalizeTopicQuery("breadth_first_search"))
        assertEquals("dfs", LearningResourceRepository.normalizeTopicQuery("dfs"))
        assertEquals("dfs", LearningResourceRepository.normalizeTopicQuery("depth_first_search"))
        assertEquals("dynamic_programming", LearningResourceRepository.normalizeTopicQuery("dp"))
        assertEquals("greedy_algorithm", LearningResourceRepository.normalizeTopicQuery("greedy"))
        assertEquals("hash_table", LearningResourceRepository.normalizeTopicQuery("hashmap"))
        assertEquals("hash_table", LearningResourceRepository.normalizeTopicQuery("hash_map"))
        assertEquals("linked_list", LearningResourceRepository.normalizeTopicQuery("linked_lists"))
        assertEquals("stack", LearningResourceRepository.normalizeTopicQuery("stacks"))
        assertEquals("queue", LearningResourceRepository.normalizeTopicQuery("queues"))
        assertEquals("tree", LearningResourceRepository.normalizeTopicQuery("trees"))
        assertEquals("binary_tree", LearningResourceRepository.normalizeTopicQuery("binary_trees"))
    }

    @Test
    fun testTopicFilteringAndEmptyMatches() {
        val all = LearningResourceRepository.defaultSupportedTopics

        val sortingOnly = LearningResourceViewModel.filterTopics(all, "", "Sorting")
        assertEquals(5, sortingOnly.size)

        val searchBinary = LearningResourceViewModel.filterTopics(all, "binary", null)
        assertEquals(2, searchBinary.size)
        assertTrue(searchBinary.any { it.slug == "binary_search" })
        assertTrue(searchBinary.any { it.slug == "binary_tree" })

        val noMatches = LearningResourceViewModel.filterTopics(all, "quantum_warp_xyz", null)
        assertTrue(noMatches.isEmpty())
    }

    @Test
    fun testExternalUrlSafetyValidation() {
        assertTrue(LearningResourceRepository.isSafeExternalUrl("https://en.wikipedia.org/wiki/Binary_search"))
        assertTrue(LearningResourceRepository.isSafeExternalUrl("http://example.org/dsa"))
        assertFalse(LearningResourceRepository.isSafeExternalUrl("javascript:alert(1)"))
        assertFalse(LearningResourceRepository.isSafeExternalUrl("file:///etc/passwd"))
        assertFalse(LearningResourceRepository.isSafeExternalUrl(""))
        assertFalse(LearningResourceRepository.isSafeExternalUrl(null))
    }

    @Test
    fun testGsonParsesPhpLearningResourcePayload() {
        val sampleJson = """
            {
              "success": true,
              "message": "Learning resource retrieved successfully.",
              "data": {
                "cached": false,
                "resource": {
                  "id": 12,
                  "topic_slug": "binary_search",
                  "topic": "Binary Search",
                  "category": "Searching",
                  "title": "Binary search",
                  "description": "In computer science, binary search is a search algorithm that finds the position of a target value within a sorted array.",
                  "headings": ["Algorithm", "Performance", "Applications"],
                  "content": ["Paragraph 1", "Paragraph 2"],
                  "important_points": ["Runs in O(log n) worst-case time", "Requires sorted input"],
                  "source_name": "Wikipedia",
                  "source_url": "https://en.wikipedia.org/wiki/Binary_search",
                  "scraped_at": "2026-11-18T04:15:00Z",
                  "from_cache": false
                }
              }
            }
        """.trimIndent()

        val type = object : TypeToken<ApiResponse<LearningResourceData>>() {}.type
        val parsed: ApiResponse<LearningResourceData> = Gson().fromJson(sampleJson, type)

        assertTrue(parsed.success)
        assertNotNull(parsed.data)
        val res = parsed.data!!.resource
        assertEquals(12, res.id)
        assertEquals("binary_search", res.topicSlug)
        assertEquals("Binary Search", res.topic)
        assertEquals("Wikipedia", res.sourceName)
        assertEquals(3, res.headings.size)
        assertEquals(2, res.content.size)
        assertEquals(2, res.importantPoints.size)
        assertTrue(LearningResourceRepository.isSafeExternalUrl(res.sourceUrl))
    }

    @Test
    fun testUiStateRepresentations() {
        val loading = LearningResourceUiState.Loading("Binary Search")
        val empty = LearningResourceUiState.Empty("unknown")
        val error = LearningResourceUiState.Error("Timeout", "binary_search")
        val success = LearningResourceUiState.Success(
            resource = LearningResourceDto(topicSlug = "stack", title = "Stack"),
            cached = true
        )

        assertEquals("Binary Search", loading.topicLabel)
        assertEquals("unknown", empty.query)
        assertEquals("binary_search", error.failedTopic)
        assertTrue(success.cached)
        assertEquals("Stack", success.resource.title)
    }

    @Test
    fun testTextFormatterCleansPunctuationAndBrackets() {
        val rawDesc = "In computer science , binary search , also known as half-interval search , is a search algorithm that finds a target value within a sorted array ."
        val expectedDesc = "In computer science, binary search, also known as half-interval search, is a search algorithm that finds a target value within a sorted array."
        assertEquals(expectedDesc, LearningResourceTextFormatter.cleanText(rawDesc))

        val rawBfs = "In computer science , breadth-first search ( BFS ) uses a queue ( First In First Out ) ."
        val expectedBfs = "In computer science, breadth-first search (BFS) uses a queue (First In First Out)."
        assertEquals(expectedBfs, LearningResourceTextFormatter.cleanText(rawBfs))
    }

    @Test
    fun testTextFormatterFormatsMathAndBigOExpressions() {
        val rawMidpoint = "Set m (the position of the middle element) to L plus the floor of R − L 2 , which is the greatest integer less than or equal to R − L 2 ."
        val expectedMidpoint = "Set m (the position of the middle element) to L + floor((R − L) / 2), which is the greatest integer less than or equal to (R − L) / 2."
        assertEquals(expectedMidpoint, LearningResourceTextFormatter.cleanText(rawMidpoint))

        val rawCeiling = "While L ≠ R , Set m to L plus the ceiling of R − L 2 . If A m > T , set R to m − 1 . Else, A m ≤ T ; set L to m ."
        val expectedCeiling = "While L ≠ R, Set m to L + ceil((R − L) / 2). If A[m] > T, set R to m − 1. Else, A[m] ≤ T; set L to m."
        assertEquals(expectedCeiling, LearningResourceTextFormatter.cleanText(rawCeiling))

        val rawBigO = "Binary search runs in logarithmic time in the worst case , making O ( log \u2061 n ) comparisons, while Bubble sort takes O ( n 2 ) time."
        val expectedBigO = "Binary search runs in logarithmic time in the worst case, making O(log n) comparisons, while Bubble sort takes O(n²) time."
        assertEquals(expectedBigO, LearningResourceTextFormatter.cleanText(rawBigO))

        val rawArray = "Given an array A of n elements A 0 , A 1 , A 2 , … , A n − 1 sorted such that A 0 ≤ A 1 ≤ A 2 ≤ ⋯ ≤ A n − 1 , find T ."
        val expectedArray = "Given an array A of n elements A[0], A[1], A[2], …, A[n − 1] sorted such that A[0] ≤ A[1] ≤ A[2] ≤ ⋯ ≤ A[n − 1], find T."
        assertEquals(expectedArray, LearningResourceTextFormatter.cleanText(rawArray))
    }

    @Test
    fun testFormatResourceCleansAllFieldsAndPreservesUrl() {
        val raw = LearningResourceDto(
            id = 1,
            topicSlug = "binary_search",
            topic = "Binary Search",
            category = "Searching",
            title = "Binary search ",
            description = "Finds position in a sorted array .",
            headings = listOf("Algorithm ", "Performance ( O ( log n ) )"),
            content = listOf("Runs in O ( log \u2061 n ) time ."),
            importantPoints = listOf("If A m < T , set L to m + 1 ."),
            howItWorks = listOf("Compares target value to middle element ."),
            stepByStep = listOf("Set L to 0 and R to n − 1 ."),
            terminology = listOf("Binary search : search algorithm ."),
            pseudocode = "function binary_search(A, n, T)   \n   return -1   ",
            timeComplexity = "Worst : O ( log n ) | Best : O ( 1 )",
            spaceComplexity = "O ( 1 )",
            advantages = listOf("Fast search with O ( log n ) time ."),
            limitations = listOf("Requires sorted array ."),
            sourceName = "Wikipedia",
            sourceUrl = "https://en.wikipedia.org/wiki/Binary_search"
        )

        val formatted = LearningResourceTextFormatter.formatResource(raw)
        assertEquals("Binary search", formatted.title)
        assertEquals("Finds position in a sorted array.", formatted.description)
        assertEquals(listOf("Algorithm", "Performance (O(log n))"), formatted.headings)
        assertEquals(listOf("Runs in O(log n) time."), formatted.content)
        assertEquals(listOf("If A[m] < T, set L to m + 1."), formatted.importantPoints)
        assertEquals(listOf("Compares target value to middle element."), formatted.howItWorks)
        assertEquals(listOf("Set L to 0 and R to n − 1."), formatted.stepByStep)
        assertEquals(listOf("Binary search: search algorithm."), formatted.terminology)
        assertEquals("function binary_search(A, n, T)\n   return -1", formatted.pseudocode)
        assertEquals("Worst: O(log n) | Best: O(1)", formatted.timeComplexity)
        assertEquals("O(1)", formatted.spaceComplexity)
        assertEquals(listOf("Fast search with O(log n) time."), formatted.advantages)
        assertEquals(listOf("Requires sorted array."), formatted.limitations)
        assertEquals("https://en.wikipedia.org/wiki/Binary_search", formatted.sourceUrl)
    }

    @Test
    fun testGsonParsesFullStructuredLearningResourcePayload() {
        val json = """
            {
              "success": true,
              "message": "Learning resource retrieved successfully.",
              "data": {
                "cached": false,
                "resource": {
                  "id": 101,
                  "topic_slug": "linear_search",
                  "topic": "Linear Search",
                  "category": "Searching",
                  "title": "Linear search",
                  "description": "Linear search is a method for finding an element within a list.",
                  "headings": ["Algorithm", "Analysis"],
                  "content": ["Sequential check of every element."],
                  "important_points": ["Runs in O(n) worst-case time"],
                  "how_it_works": ["Checks each element sequentially until match is found."],
                  "step_by_step": ["Start from leftmost element", "Compare target with each element"],
                  "terminology": ["Sequential search: Alternative name for linear search."],
                  "pseudocode": "for each item in list:\n  if item == target: return index",
                  "time_complexity": "Worst: O(n) | Best: O(1)",
                  "space_complexity": "O(1)",
                  "advantages": ["Simple to implement", "Does not require sorted data"],
                  "limitations": ["Slow on large datasets with O(n) comparisons"],
                  "source_name": "Wikipedia",
                  "source_url": "https://en.wikipedia.org/wiki/Linear_search",
                  "scraped_at": "2026-11-19T00:00:00Z",
                  "from_cache": false
                }
              }
            }
        """.trimIndent()

        val type = object : TypeToken<ApiResponse<LearningResourceData>>() {}.type
        val parsed: ApiResponse<LearningResourceData> = Gson().fromJson(json, type)
        assertTrue(parsed.success)
        assertNotNull(parsed.data)
        val res = parsed.data!!.resource
        assertEquals("linear_search", res.topicSlug)
        assertEquals("Linear Search", res.topic)
        assertEquals(1, res.howItWorks.size)
        assertEquals(2, res.stepByStep.size)
        assertEquals("Worst: O(n) | Best: O(1)", res.timeComplexity)
        assertEquals("O(1)", res.spaceComplexity)
        assertEquals(2, res.advantages.size)
        assertEquals(1, res.limitations.size)
        assertTrue(res.pseudocode.contains("for each item"))
    }

    @Test
    fun testVerificationTopicsMatching() {
        // Verification requirement: Linear Search, Binary Search, Bubble Sort, Stack, Graph
        val topics = LearningResourceRepository.defaultSupportedTopics
        val linearSearch = topics.firstOrNull { it.slug == "linear_search" }
        val binarySearch = topics.firstOrNull { it.slug == "binary_search" }
        val bubbleSort = topics.firstOrNull { it.slug == "bubble_sort" }
        val stack = topics.firstOrNull { it.slug == "stack" }
        val graph = topics.firstOrNull { it.slug == "graph" }

        assertNotNull(linearSearch)
        assertEquals("Linear Search", linearSearch!!.name)
        assertEquals("Searching", linearSearch.category)

        assertNotNull(binarySearch)
        assertEquals("Binary Search", binarySearch!!.name)
        assertEquals("Searching", binarySearch.category)

        assertNotNull(bubbleSort)
        assertEquals("Bubble Sort", bubbleSort!!.name)
        assertEquals("Sorting", bubbleSort.category)

        assertNotNull(stack)
        assertEquals("Stack", stack!!.name)
        assertEquals("Data Structures", stack.category)

        assertNotNull(graph)
        assertEquals("Graph", graph!!.name)
        assertEquals("Data Structures", graph.category)
    }

    @Test
    fun testCuratedLessonDeserializationAllElevenSections() {
        val curatedFile = File("C:/xampp/htdocs/algoquest_backend/curated_content/binary_search.json")
        assertTrue("Curated binary_search.json should exist on disk", curatedFile.exists())
        val rawJson = curatedFile.readText()

        val type = object : TypeToken<ApiResponse<LearningResourceData>>() {}.type
        val apiEnvelopeJson = """
            {
              "success": true,
              "message": "Curated learning resource loaded.",
              "data": {
                "cached": false,
                "resource": $rawJson
              }
            }
        """.trimIndent()

        val parsed: ApiResponse<LearningResourceData> = Gson().fromJson(apiEnvelopeJson, type)
        assertTrue(parsed.success)
        assertNotNull(parsed.data)

        val res = parsed.data!!.resource
        assertEquals("binary_search", res.topicSlug)
        assertEquals("Binary Search", res.topic)
        assertEquals("Searching", res.category)
        assertFalse(res.fromCache)

        val curated = res.curatedLesson
        assertNotNull("curated_lesson field should not be null", curated)

        // Section 1: Introduction
        val intro = curated!!.introduction
        assertNotNull(intro)
        assertTrue(intro!!.definition.contains("efficient algorithm"))
        assertTrue(intro.whyUseful.contains("Linear Search"))
        assertTrue(intro.prerequisite.contains("sorted in ascending order"))

        // Section 2: Real-Life Analogy
        val analogy = curated.realLifeAnalogy
        assertNotNull(analogy)
        assertEquals("Finding a Word in a Printed Dictionary", analogy!!.title)
        assertTrue(analogy.scenario.contains("1,000-page printed dictionary"))
        assertTrue(analogy.explanation.contains("Pencil"))

        // Section 3: How It Works
        val howItWorks = curated.howItWorks
        assertNotNull(howItWorks)
        assertTrue(howItWorks!!.variables.containsKey("low"))
        assertTrue(howItWorks.variables.containsKey("high"))
        assertTrue(howItWorks.variables.containsKey("mid"))
        assertTrue(howItWorks.rangeHalving.contains("approximately half"))

        // Section 4: Step-by-Step Example
        val stepExample = curated.stepByStepExample
        assertNotNull(stepExample)
        assertEquals(listOf(10, 20, 30, 40, 50, 60, 70), stepExample!!.array)
        assertEquals(50, stepExample.target)
        assertEquals(3, stepExample.iterations.size)

        val it1 = stepExample.iterations[0]
        assertEquals(1, it1.iterationNumber)
        assertEquals(0, it1.low)
        assertEquals(6, it1.high)
        assertEquals(3, it1.mid)
        assertEquals(40, it1.middleValue)
        assertTrue(it1.comparison.contains("40 < 50"))
        assertTrue(it1.decision.contains("Eliminate indices 0 through 3"))

        val it3 = stepExample.iterations[2]
        assertEquals(3, it3.iterationNumber)
        assertEquals(4, it3.mid)
        assertEquals(50, it3.middleValue)
        assertTrue(it3.decision.contains("Target found"))
        assertTrue(stepExample.finalResult.contains("Target 50 found at index 4"))

        // Section 5: Pseudocode
        val pseudo = curated.pseudocode
        assertNotNull(pseudo)
        assertTrue(pseudo!!.code.contains("FUNCTION binary_search"))
        assertTrue(pseudo.explanation.contains("low <= high"))

        // Section 6: Python Implementation
        val py = curated.pythonImplementation
        assertNotNull(py)
        assertTrue(py!!.code.contains("def binary_search(arr, target):"))
        assertTrue(py.code.contains("mid = low + (high - low) // 2"))
        assertTrue(py.lineByLineExplanation.size >= 5)

        // Section 7: Example Output
        val exOut = curated.exampleOutput
        assertNotNull(exOut)
        assertTrue(exOut!!.demonstrationCode.contains("binary_search(numbers, 50)"))
        assertNotNull(exOut.targetFoundExample)
        assertEquals(50, exOut.targetFoundExample!!.target)
        assertEquals("Searching for 50: Index 4", exOut.targetFoundExample!!.output)
        assertNotNull(exOut.targetNotFoundExample)
        assertEquals(25, exOut.targetNotFoundExample!!.target)
        assertEquals("Searching for 25: Index -1", exOut.targetNotFoundExample!!.output)

        // Section 8: Complexity Analysis
        val comp = curated.complexityAnalysis
        assertNotNull(comp)
        val tc = comp!!.timeComplexity
        assertNotNull(tc)
        assertEquals("O(1)", tc!!.bestCase)
        assertEquals("O(log n)", tc.averageCase)
        assertEquals("O(log n)", tc.worstCase)
        assertTrue(tc.worstCaseExplanation.contains("floor(log2(n)) + 1"))
        assertTrue(tc.whyLogarithmic.contains("floor(log2(n)) + 1"))

        val sc = comp.spaceComplexity
        assertNotNull(sc)
        assertEquals("O(1)", sc!!.auxiliarySpace)
        assertTrue(sc.spaceExplanation.contains("pointer variables"))

        // Section 9: Advantages and Limitations
        val advLim = curated.advantagesAndLimitations
        assertNotNull(advLim)
        assertTrue(advLim!!.advantages.size >= 3)
        assertTrue(advLim.limitations.size >= 2)
        assertTrue(advLim.advantages.any { it.contains("O(log n)") })
        assertTrue(advLim.limitations.any { it.contains("no correctness guarantee") })

        // Section 10: Key Takeaways
        assertTrue(curated.keyTakeaways.size >= 5)
        assertTrue(curated.keyTakeaways.any { it.contains("approximately half") })
        assertTrue(curated.keyTakeaways.any { it.contains("floor(log2(n)) + 1") })

        // Section 11: Practice Questions
        val pq = curated.practiceQuestions
        assertNotNull(pq)
        assertEquals(2, pq!!.easy.size)
        assertEquals(2, pq.medium.size)
        assertEquals(1, pq.easy[0].questionNumber)
        assertEquals(2, pq.easy[1].questionNumber)
        assertTrue(pq.easy[1].question.contains("no correctness guarantee"))
        assertEquals(3, pq.medium[0].questionNumber)
        assertEquals(4, pq.medium[1].questionNumber)
    }

    @Test
    fun testExistingScrapedPayloadWithoutCuratedLessonStillDeserializes() {
        val legacyJson = """
            {
              "id": 99,
              "topic_slug": "bubble_sort",
              "topic": "Bubble Sort",
              "category": "Sorting",
              "title": "Bubble sort",
              "description": "Simple comparison sort.",
              "headings": ["Overview"],
              "content": ["Swaps adjacent elements."],
              "important_points": ["O(n^2) worst case"],
              "source_name": "Wikipedia",
              "source_url": "https://en.wikipedia.org/wiki/Bubble_sort",
              "from_cache": true
            }
        """.trimIndent()

        val parsed = Gson().fromJson(legacyJson, LearningResourceDto::class.java)
        assertEquals(99, parsed.id)
        assertEquals("bubble_sort", parsed.topicSlug)
        assertTrue(parsed.fromCache)
        assertNull("curated_lesson should safely be null for legacy scraped resources", parsed.curatedLesson)
    }

    @Test
    fun testFormatResourcePreservesCuratedLesson() {
        val curatedFile = File("C:/xampp/htdocs/algoquest_backend/curated_content/binary_search.json")
        val rawJson = curatedFile.readText()
        val original = Gson().fromJson(rawJson, LearningResourceDto::class.java)

        assertNotNull(original.curatedLesson)
        val formatted = LearningResourceTextFormatter.formatResource(original)

        assertNotNull("Text formatter must preserve curatedLesson", formatted.curatedLesson)
        assertEquals(original.curatedLesson!!.introduction!!.definition, formatted.curatedLesson!!.introduction!!.definition)
        assertEquals(3, formatted.curatedLesson!!.stepByStepExample!!.iterations.size)
        assertEquals(2, formatted.curatedLesson!!.practiceQuestions!!.easy.size)
    }
}
