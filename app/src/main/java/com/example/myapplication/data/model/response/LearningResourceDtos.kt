package com.example.myapplication.data.model.response

import com.google.gson.annotations.SerializedName

data class LearningResourceTopicDto(
    @SerializedName("slug") val slug: String,
    @SerializedName("name") val name: String,
    @SerializedName("category") val category: String
)

data class LearningResourceTopicsData(
    @SerializedName("count") val count: Int = 0,
    @SerializedName("categories") val categories: List<String> = emptyList(),
    @SerializedName("topics") val topics: List<LearningResourceTopicDto> = emptyList()
)

data class CuratedIntroductionDto(
    @SerializedName("definition") val definition: String = "",
    @SerializedName("why_useful") val whyUseful: String = "",
    @SerializedName("prerequisite") val prerequisite: String = ""
)

data class CuratedRealLifeAnalogyDto(
    @SerializedName("title") val title: String = "",
    @SerializedName("scenario") val scenario: String = "",
    @SerializedName("explanation") val explanation: String = ""
)

data class CuratedHowItWorksDto(
    @SerializedName("variables") val variables: Map<String, String> = emptyMap(),
    @SerializedName("range_halving") val rangeHalving: String = "",
    @SerializedName("core_idea") val coreIdea: String = "",
    @SerializedName("process") val process: List<String> = emptyList()
)

data class CuratedStepIterationDto(
    @SerializedName("iteration_number") val iterationNumber: Int = 0,
    @SerializedName("low") val low: Int = 0,
    @SerializedName("high") val high: Int = 0,
    @SerializedName("mid") val mid: Int = 0,
    @SerializedName("middle_value") val middleValue: Int = 0,
    @SerializedName("comparison") val comparison: String = "",
    @SerializedName("decision") val decision: String = "",
    @SerializedName("next_range") val nextRange: String = ""
)

data class CuratedStepByStepExampleDto(
    @SerializedName("array") val array: List<Int> = emptyList(),
    @SerializedName("target") val target: Int = 0,
    @SerializedName("iterations") val iterations: List<CuratedStepIterationDto> = emptyList(),
    @SerializedName("final_result") val finalResult: String = ""
)

data class CuratedPseudocodeDto(
    @SerializedName("code") val code: String = "",
    @SerializedName("explanation") val explanation: String = ""
)

data class CuratedPythonImplementationDto(
    @SerializedName("code") val code: String = "",
    @SerializedName("line_by_line_explanation") val lineByLineExplanation: List<String> = emptyList()
)

data class CuratedOutputTestCaseDto(
    @SerializedName("target") val target: Int = 0,
    @SerializedName("output") val output: String = ""
)

data class CuratedExampleOutputDto(
    @SerializedName("demonstration_code") val demonstrationCode: String = "",
    @SerializedName("target_found_example") val targetFoundExample: CuratedOutputTestCaseDto? = null,
    @SerializedName("target_not_found_example") val targetNotFoundExample: CuratedOutputTestCaseDto? = null
)

data class CuratedTimeComplexityDto(
    @SerializedName("best_case") val bestCase: String = "",
    @SerializedName("best_case_explanation") val bestCaseExplanation: String = "",
    @SerializedName("average_case") val averageCase: String = "",
    @SerializedName("average_case_explanation") val averageCaseExplanation: String = "",
    @SerializedName("worst_case") val worstCase: String = "",
    @SerializedName("worst_case_explanation") val worstCaseExplanation: String = "",
    @SerializedName("why_logarithmic") val whyLogarithmic: String = ""
)

data class CuratedSpaceComplexityDto(
    @SerializedName("auxiliary_space") val auxiliarySpace: String = "",
    @SerializedName("space_explanation") val spaceExplanation: String = ""
)

data class CuratedComplexityAnalysisDto(
    @SerializedName("time_complexity") val timeComplexity: CuratedTimeComplexityDto? = null,
    @SerializedName("space_complexity") val spaceComplexity: CuratedSpaceComplexityDto? = null
)

data class CuratedAdvantagesAndLimitationsDto(
    @SerializedName("advantages") val advantages: List<String> = emptyList(),
    @SerializedName("limitations") val limitations: List<String> = emptyList()
)

data class CuratedQuestionDto(
    @SerializedName("question_number") val questionNumber: Int = 0,
    @SerializedName("question") val question: String = ""
)

data class CuratedPracticeQuestionsDto(
    @SerializedName("note") val note: String = "",
    @SerializedName("easy") val easy: List<CuratedQuestionDto> = emptyList(),
    @SerializedName("medium") val medium: List<CuratedQuestionDto> = emptyList()
)

data class CuratedLessonDto(
    @SerializedName("section_1_introduction")
    val introduction: CuratedIntroductionDto? = null,

    @SerializedName("section_2_real_life_analogy")
    val realLifeAnalogy: CuratedRealLifeAnalogyDto? = null,

    @SerializedName("section_3_how_it_works")
    val howItWorks: CuratedHowItWorksDto? = null,

    @SerializedName("section_4_step_by_step_example")
    val stepByStepExample: CuratedStepByStepExampleDto? = null,

    @SerializedName("section_5_pseudocode")
    val pseudocode: CuratedPseudocodeDto? = null,

    @SerializedName("section_6_python_implementation")
    val pythonImplementation: CuratedPythonImplementationDto? = null,

    @SerializedName("section_7_example_output")
    val exampleOutput: CuratedExampleOutputDto? = null,

    @SerializedName("section_8_complexity_analysis")
    val complexityAnalysis: CuratedComplexityAnalysisDto? = null,

    @SerializedName("section_9_advantages_and_limitations")
    val advantagesAndLimitations: CuratedAdvantagesAndLimitationsDto? = null,

    @SerializedName("section_10_key_takeaways")
    val keyTakeaways: List<String> = emptyList(),

    @SerializedName("section_11_practice_questions")
    val practiceQuestions: CuratedPracticeQuestionsDto? = null
)

data class LearningResourceDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("topic_slug") val topicSlug: String = "",
    @SerializedName("topic") val topic: String = "",
    @SerializedName("category") val category: String = "",
    @SerializedName("title") val title: String = "",
    @SerializedName("description") val description: String = "",
    @SerializedName("headings") val headings: List<String> = emptyList(),
    @SerializedName("content") val content: List<String> = emptyList(),
    @SerializedName("important_points") val importantPoints: List<String> = emptyList(),
    @SerializedName("how_it_works") val howItWorks: List<String> = emptyList(),
    @SerializedName("step_by_step") val stepByStep: List<String> = emptyList(),
    @SerializedName("terminology") val terminology: List<String> = emptyList(),
    @SerializedName("pseudocode") val pseudocode: String = "",
    @SerializedName("time_complexity") val timeComplexity: String = "",
    @SerializedName("space_complexity") val spaceComplexity: String = "",
    @SerializedName("advantages") val advantages: List<String> = emptyList(),
    @SerializedName("limitations") val limitations: List<String> = emptyList(),
    @SerializedName("source_name") val sourceName: String = "",
    @SerializedName("source_url") val sourceUrl: String = "",
    @SerializedName("scraped_at") val scrapedAt: String? = null,
    @SerializedName("from_cache") val fromCache: Boolean = false,
    @SerializedName("curated_lesson") val curatedLesson: CuratedLessonDto? = null
)

data class LearningResourceData(
    @SerializedName("cached") val cached: Boolean = false,
    @SerializedName("resource") val resource: LearningResourceDto
)
