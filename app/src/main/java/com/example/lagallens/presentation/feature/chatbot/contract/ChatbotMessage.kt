package com.example.lagallens.presentation.feature.chatbot.contract

enum class ChatbotMessageAuthor {
    ASSISTANT,
    USER
}

data class ChatbotMessage(
    val id: Long,
    val author: ChatbotMessageAuthor,
    val content: String,
    val citation: ChatbotCitation? = null,
    val referenceSectionTitle: String? = null,
    val references: List<ChatbotReference> = emptyList(),
    val noEvidence: ChatbotNoEvidence? = null,
    val error: ChatbotError? = null,
    val showDraftNotice: Boolean = false,
    val isDraftAction: Boolean = false,
    val isDraftLoading: Boolean = false,
    /** Shown only while the assistant is writing a reply; never stored in the transcript. */
    val isTyping: Boolean = false,
    val createdAtEpochMillis: Long = System.currentTimeMillis()
)

data class ChatbotCitation(
    val title: String,
    val description: String,
    val actionLabel: String,
    val referenceId: String? = null
)

data class ChatbotReference(
    val title: String,
    val excerpt: String,
    val articleId: Long? = null
)

data class ChatbotNoEvidence(
    val title: String,
    val message: String
)

data class ChatbotError(
    val title: String,
    val retryLabel: String,
    val titleRes: Int? = null,
    val isRetrying: Boolean = false
)
