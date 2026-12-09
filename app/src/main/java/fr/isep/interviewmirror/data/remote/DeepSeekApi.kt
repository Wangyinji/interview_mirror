package fr.isep.interviewmirror.data.remote

import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.POST

// DeepSeek uses the same format as the OpenAI chat API
interface DeepSeekApi {
    @POST("chat/completions")
    suspend fun chat(@Body request: ChatRequest): ChatResponse
}

@Serializable
data class ChatMessage(val role: String, val content: String)

@Serializable
data class ChatRequest(
    val model: String,
    val messages: List<ChatMessage>,
    val temperature: Double = 0.7
)

@Serializable
data class Choice(val message: ChatMessage)

@Serializable
data class ChatResponse(val choices: List<Choice> = emptyList()) {
    fun firstText(): String {
        if (choices.isEmpty()) return ""
        return choices[0].message.content
    }
}
