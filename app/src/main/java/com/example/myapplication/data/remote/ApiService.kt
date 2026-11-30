package com.example.myapplication.data.remote

import com.example.myapplication.data.model.request.AiChatRequest
import com.example.myapplication.data.model.request.ForgotPasswordRequest
import com.example.myapplication.data.model.request.GoogleLoginRequest
import com.example.myapplication.data.model.request.LoginRequest
import com.example.myapplication.data.model.request.PersonalizeRequest
import com.example.myapplication.data.model.request.ProfileUpdateRequest
import com.example.myapplication.data.model.request.QuizSubmitRequest
import com.example.myapplication.data.model.request.RegisterRequest
import com.example.myapplication.data.model.request.ResetPasswordRequest
import com.example.myapplication.data.model.response.AiChatData
import com.example.myapplication.data.model.response.AiHistoryData
import com.example.myapplication.data.model.response.AlgorithmsData
import com.example.myapplication.data.model.response.ApiResponse
import com.example.myapplication.data.model.response.AuthData
import com.example.myapplication.data.model.response.CatalogueProgressData
import com.example.myapplication.data.model.response.CompleteCatalogueLessonRequest
import com.example.myapplication.data.model.response.DashboardData
import com.example.myapplication.data.model.response.LearningResourceData
import com.example.myapplication.data.model.response.LearningResourceTopicsData
import com.example.myapplication.data.model.response.LessonCompleteData
import com.example.myapplication.data.model.response.ProfileData
import com.example.myapplication.data.model.response.QuizData
import com.example.myapplication.data.model.response.QuizResultData
import com.example.myapplication.data.model.response.TopicQuizTopicsData
import com.example.myapplication.data.model.response.TopicDetailData
import com.example.myapplication.data.model.response.TopicsData
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @POST("auth/register")
    suspend fun register(@Body req: RegisterRequest): Response<ApiResponse<AuthData>>

    @POST("auth/login")
    suspend fun login(@Body req: LoginRequest): Response<ApiResponse<AuthData>>

    @POST("auth/google")
    suspend fun loginWithGoogle(@Body req: GoogleLoginRequest): Response<ApiResponse<AuthData>>

    @POST("auth/forgot-password")
    suspend fun forgotPassword(@Body req: ForgotPasswordRequest): Response<ApiResponse<Map<String, Any>>>

    @POST("auth/reset-password")
    suspend fun resetPassword(@Body req: ResetPasswordRequest): Response<ApiResponse<Map<String, Any>>>

    @POST("auth/logout")
    suspend fun logout(): Response<ApiResponse<Unit>>

    @GET("auth/me")
    suspend fun getMe(): Response<ApiResponse<Map<String, Any>>>

    @POST("user/personalize")
    suspend fun personalize(@Body req: PersonalizeRequest): Response<ApiResponse<Map<String, Any>>>

    @GET("dashboard")
    suspend fun getDashboard(): Response<ApiResponse<DashboardData>>

    @GET("topics")
    suspend fun getTopics(): Response<ApiResponse<TopicsData>>

    @GET("topics/{id}")
    suspend fun getTopicDetail(@Path("id") topicId: Int): Response<ApiResponse<TopicDetailData>>

    @POST("lessons/{id}/complete")
    suspend fun completeLesson(@Path("id") lessonId: Int): Response<ApiResponse<LessonCompleteData>>

    @GET("catalogue/progress")
    suspend fun getCatalogueProgress(): Response<ApiResponse<CatalogueProgressData>>

    @POST("catalogue/lessons/complete")
    suspend fun completeCatalogueLesson(@Body req: CompleteCatalogueLessonRequest): Response<ApiResponse<LessonCompleteData>>

    @GET("algorithms")
    suspend fun getAlgorithms(): Response<ApiResponse<AlgorithmsData>>

    @GET("quizzes/lesson/{lessonId}")
    suspend fun getQuiz(@Path("lessonId") lessonId: Int): Response<ApiResponse<QuizData>>

    @POST("quizzes/{id}/submit")
    suspend fun submitQuiz(
        @Path("id") quizId: Int,
        @Body req: QuizSubmitRequest
    ): Response<ApiResponse<QuizResultData>>

    @GET("quizzes/topics")
    suspend fun getQuizTopics(): Response<ApiResponse<TopicQuizTopicsData>>

    @GET("quizzes/topic/{topicSlug}")
    suspend fun getTopicQuiz(
        @Path("topicSlug") topicSlug: String,
        @Query("difficulty") difficulty: String
    ): Response<ApiResponse<QuizData>>

    @POST("quizzes/topic/{id}/submit")
    suspend fun submitTopicQuiz(
        @Path("id") quizId: Int,
        @Body req: QuizSubmitRequest
    ): Response<ApiResponse<QuizResultData>>

    @GET("profile")
    suspend fun getProfile(): Response<ApiResponse<ProfileData>>

    @PUT("profile")
    suspend fun updateProfile(@Body req: ProfileUpdateRequest): Response<ApiResponse<Map<String, Any>>>

    @POST("ai/chat")
    suspend fun sendAiChat(@Body req: AiChatRequest): Response<ApiResponse<AiChatData>>

    @GET("ai/history")
    suspend fun getAiHistory(): Response<ApiResponse<AiHistoryData>>

    @GET("ai/sessions")
    suspend fun getAiSessions(): Response<ApiResponse<com.example.myapplication.data.model.response.ChatSessionsData>>

    @POST("ai/sessions")
    suspend fun createAiSession(
        @Body req: com.example.myapplication.data.model.response.CreateChatSessionRequest
    ): Response<ApiResponse<com.example.myapplication.data.model.response.CreateChatSessionData>>

    @PUT("ai/sessions/{id}")
    suspend fun updateAiSession(
        @Path("id") sessionId: Int,
        @Body req: com.example.myapplication.data.model.response.CreateChatSessionRequest
    ): Response<ApiResponse<com.example.myapplication.data.model.response.CreateChatSessionData>>

    @DELETE("ai/sessions/{id}")
    suspend fun deleteAiSession(
        @Path("id") sessionId: Int
    ): Response<ApiResponse<Map<String, Any>>>

    @GET("ai/sessions/{id}/messages")
    suspend fun getAiSessionMessages(
        @Path("id") sessionId: Int
    ): Response<ApiResponse<com.example.myapplication.data.model.response.ChatSessionMessagesData>>

    @POST("ai/sessions/{id}/messages")
    suspend fun saveAiChatMessage(
        @Path("id") sessionId: Int,
        @Body req: com.example.myapplication.data.model.response.SaveChatMessageRequest
    ): Response<ApiResponse<com.example.myapplication.data.model.response.SaveChatMessageData>>

    @POST("ai/visualizer-explain")
    suspend fun explainVisualizer(@Body req: com.example.myapplication.data.model.request.VisualizerAiRequest): Response<ApiResponse<com.example.myapplication.data.model.response.VisualizerAiData>>

    @GET("learning-resources/topics")
    suspend fun getLearningResourceTopics(): Response<ApiResponse<LearningResourceTopicsData>>

    @GET("learning-resources")
    suspend fun getLearningResource(
        @Query("topic") topic: String,
        @Query("refresh") refresh: Int? = null
    ): Response<ApiResponse<LearningResourceData>>
}

