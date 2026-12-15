package com.example.lagallens.presentation.feature.chatbot.adapter

import android.view.LayoutInflater
import android.widget.LinearLayout
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.core.view.isVisible
import androidx.core.content.ContextCompat
import com.example.lagallens.R
import com.example.lagallens.databinding.ItemChatbotAssistantMessageBinding
import com.example.lagallens.databinding.ItemChatbotAssistantCitationMessageBinding
import com.example.lagallens.databinding.ItemChatbotAssistantErrorMessageBinding
import com.example.lagallens.databinding.ItemChatbotAssistantGroundedMessageBinding
import com.example.lagallens.databinding.ItemChatbotAssistantNoEvidenceMessageBinding
import com.example.lagallens.databinding.ItemChatbotReferenceCardBinding
import com.example.lagallens.databinding.ItemChatbotUserMessageBinding
import com.example.lagallens.databinding.ItemChatbotDraftActionBinding
import com.example.lagallens.databinding.ItemChatbotDraftLoadingBinding
import com.example.lagallens.databinding.ItemChatbotAssistantTypingBinding
import com.example.lagallens.presentation.feature.chatbot.contract.ChatbotMessage
import com.example.lagallens.presentation.feature.chatbot.contract.ChatbotMessageAuthor

class ChatbotMessageAdapter(
    private val onCitationClicked: (String?) -> Unit,
    private val onRetryClicked: (Long) -> Unit,
    private val onReferenceClicked: (Long) -> Unit = {}
) : ListAdapter<ChatbotMessage, RecyclerView.ViewHolder>(DiffCallback) {
    override fun getItemViewType(position: Int): Int = when {
        getItem(position).isDraftAction -> VIEW_TYPE_DRAFT_ACTION
        getItem(position).isDraftLoading -> VIEW_TYPE_DRAFT_LOADING
        getItem(position).isTyping -> VIEW_TYPE_TYPING
        getItem(position).error != null -> VIEW_TYPE_ASSISTANT_ERROR
        getItem(position).noEvidence != null -> VIEW_TYPE_ASSISTANT_NO_EVIDENCE
        getItem(position).references.isNotEmpty() -> VIEW_TYPE_ASSISTANT_GROUNDED
        getItem(position).author == ChatbotMessageAuthor.ASSISTANT && getItem(position).citation != null -> VIEW_TYPE_ASSISTANT_CITATION
        getItem(position).author == ChatbotMessageAuthor.ASSISTANT -> VIEW_TYPE_ASSISTANT
        else -> VIEW_TYPE_USER
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder = when (viewType) {
        VIEW_TYPE_DRAFT_ACTION -> StaticViewHolder(ItemChatbotDraftActionBinding.inflate(LayoutInflater.from(parent.context), parent, false).root)
        VIEW_TYPE_DRAFT_LOADING -> StaticViewHolder(ItemChatbotDraftLoadingBinding.inflate(LayoutInflater.from(parent.context), parent, false).root)
        VIEW_TYPE_TYPING -> TypingViewHolder(ItemChatbotAssistantTypingBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        VIEW_TYPE_ASSISTANT -> AssistantMessageViewHolder(
            ItemChatbotAssistantMessageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
        VIEW_TYPE_ASSISTANT_CITATION -> AssistantCitationMessageViewHolder(
            ItemChatbotAssistantCitationMessageBinding.inflate(LayoutInflater.from(parent.context), parent, false),
            onCitationClicked
        )
        VIEW_TYPE_ASSISTANT_GROUNDED -> AssistantGroundedMessageViewHolder(
            ItemChatbotAssistantGroundedMessageBinding.inflate(LayoutInflater.from(parent.context), parent, false),
            onReferenceClicked
        )
        VIEW_TYPE_ASSISTANT_NO_EVIDENCE -> AssistantNoEvidenceMessageViewHolder(
            ItemChatbotAssistantNoEvidenceMessageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
        VIEW_TYPE_ASSISTANT_ERROR -> AssistantErrorMessageViewHolder(
            ItemChatbotAssistantErrorMessageBinding.inflate(LayoutInflater.from(parent.context), parent, false),
            onRetryClicked
        )
        else -> UserMessageViewHolder(
            ItemChatbotUserMessageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is AssistantMessageViewHolder -> holder.bind(getItem(position))
            is AssistantCitationMessageViewHolder -> holder.bind(getItem(position))
            is AssistantGroundedMessageViewHolder -> holder.bind(getItem(position))
            is AssistantNoEvidenceMessageViewHolder -> holder.bind(getItem(position))
            is AssistantErrorMessageViewHolder -> holder.bind(getItem(position))
            is UserMessageViewHolder -> holder.bind(getItem(position))
        }
    }

    private class AssistantMessageViewHolder(
        private val binding: ItemChatbotAssistantMessageBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ChatbotMessage) {
            binding.chatbotAssistantMessage.text = item.content
            binding.chatbotDraftNotice.isVisible = item.showDraftNotice
        }
    }

    override fun onViewAttachedToWindow(holder: RecyclerView.ViewHolder) {
        super.onViewAttachedToWindow(holder)
        (holder as? TypingViewHolder)?.start()
    }

    override fun onViewDetachedFromWindow(holder: RecyclerView.ViewHolder) {
        (holder as? TypingViewHolder)?.stop()
        super.onViewDetachedFromWindow(holder)
    }

    private class StaticViewHolder(view: android.view.View) : RecyclerView.ViewHolder(view)

    /** Three dots that rise in turn, so the user can see the assistant is still working on the answer. */
    private class TypingViewHolder(binding: ItemChatbotAssistantTypingBinding) : RecyclerView.ViewHolder(binding.root) {
        private val dots = listOf(binding.chatbotTypingDotFirst, binding.chatbotTypingDotSecond, binding.chatbotTypingDotThird)
        private var animators: List<android.animation.Animator> = emptyList()

        fun start() {
            if (animators.isNotEmpty()) return
            val lift = -itemView.resources.getDimension(R.dimen.dp_4)
            animators = dots.mapIndexed { index, dot ->
                android.animation.AnimatorSet().apply {
                    playTogether(
                        android.animation.ObjectAnimator.ofFloat(dot, android.view.View.TRANSLATION_Y, 0f, lift).repeating(),
                        android.animation.ObjectAnimator.ofFloat(dot, android.view.View.ALPHA, TYPING_DIM_ALPHA, 1f).repeating()
                    )
                    duration = TYPING_STEP_MS
                    startDelay = index * TYPING_STAGGER_MS
                    start()
                }
            }
        }

        fun stop() {
            animators.forEach { it.cancel() }
            animators = emptyList()
            dots.forEach { it.translationY = 0f; it.alpha = 1f }
        }

        private fun android.animation.ObjectAnimator.repeating() = apply {
            repeatCount = android.animation.ValueAnimator.INFINITE
            repeatMode = android.animation.ValueAnimator.REVERSE
        }
    }

    private class UserMessageViewHolder(
        private val binding: ItemChatbotUserMessageBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ChatbotMessage) {
            binding.chatbotUserMessage.text = item.content
        }
    }

    private class AssistantCitationMessageViewHolder(
        private val binding: ItemChatbotAssistantCitationMessageBinding,
        onCitationClicked: (String?) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        private var referenceId: String? = null

        init {
            binding.chatbotCitationCard.setOnClickListener { onCitationClicked(referenceId) }
        }

        fun bind(item: ChatbotMessage) = with(binding) {
            val citation = requireNotNull(item.citation)
            referenceId = citation.referenceId
            chatbotAssistantCitationMessage.text = item.content
            chatbotCitationTitle.text = citation.title
            chatbotCitationDescription.text = citation.description
            chatbotCitationAction.text = citation.actionLabel
        }
    }

    private class AssistantGroundedMessageViewHolder(
        private val binding: ItemChatbotAssistantGroundedMessageBinding,
        private val onReferenceClicked: (Long) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ChatbotMessage) {
            if (item.references.isEmpty()) return
            with(binding) {
                chatbotAssistantGroundedMessage.text = item.content
                chatbotReferenceSectionTitle.text = item.referenceSectionTitle
                val isSingleSource = item.referenceSectionTitle.isNullOrBlank()
                chatbotReferenceDivider.isVisible = !isSingleSource
                chatbotReferenceSectionTitle.isVisible = !isSingleSource
                chatbotReferenceList.removeAllViews()
                val inflater = LayoutInflater.from(root.context)
                item.references.forEachIndexed { index, reference ->
                    val card = ItemChatbotReferenceCardBinding.inflate(inflater, chatbotReferenceList, false)
                    val isLoneFirst = index == 0 && isSingleSource
                    (card.root.layoutParams as LinearLayout.LayoutParams).topMargin = root.resources.getDimensionPixelSize(
                        if (index == 0) R.dimen.chatbot_reference_card_margin_top else R.dimen.chatbot_reference_card_spacing
                    )
                    card.chatbotReferenceChevron.isVisible = !isLoneFirst
                    card.chatbotReferenceTitle.setTextColor(
                        ContextCompat.getColor(root.context, if (isLoneFirst) R.color.legal_lens_auth_accent else R.color.legal_lens_primary)
                    )
                    card.chatbotReferenceTitle.text = reference.title
                    card.chatbotReferenceExcerpt.text = reference.excerpt
                    // A source that names its article opens the full text; the arrow then points to the right.
                    bindReferenceOpen(card.root, card.chatbotReferenceChevron, reference.articleId)
                    chatbotReferenceList.addView(card.root)
                }
            }
        }

        private fun bindReferenceOpen(card: android.view.View, chevron: android.view.View, articleId: Long?) {
            chevron.rotation = if (articleId != null) -90f else 0f
            card.isClickable = articleId != null
            card.setOnClickListener(if (articleId == null) null else android.view.View.OnClickListener { onReferenceClicked(articleId) })
        }
    }

    private class AssistantNoEvidenceMessageViewHolder(
        private val binding: ItemChatbotAssistantNoEvidenceMessageBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ChatbotMessage) = with(binding) {
            val noEvidence = requireNotNull(item.noEvidence)
            chatbotNoEvidenceTitle.text = noEvidence.title
            chatbotNoEvidenceMessage.text = noEvidence.message
        }
    }

    private class AssistantErrorMessageViewHolder(
        private val binding: ItemChatbotAssistantErrorMessageBinding,
        private val onRetryClicked: (Long) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ChatbotMessage) = with(binding) {
            val error = requireNotNull(item.error)
            chatbotErrorTitle.text = error.titleRes?.let { root.context.getString(it) } ?: error.title.ifBlank { root.context.getString(R.string.operation_failed) }
            chatbotErrorRetryLabel.text = if (error.isRetrying) root.context.getString(R.string.chatbot_answer_checking)
                else error.retryLabel.ifBlank { root.context.getString(R.string.freeze_retry) }
            chatbotErrorRetry.isEnabled = !error.isRetrying
            chatbotErrorRetry.alpha = if (error.isRetrying) RETRYING_ALPHA else 1f
            chatbotErrorRetry.setOnClickListener { onRetryClicked(item.id) }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<ChatbotMessage>() {
        override fun areItemsTheSame(oldItem: ChatbotMessage, newItem: ChatbotMessage): Boolean = oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: ChatbotMessage, newItem: ChatbotMessage): Boolean = oldItem == newItem
    }

    private companion object {
        const val RETRYING_ALPHA = 0.5f
        const val VIEW_TYPE_ASSISTANT = 1
        const val VIEW_TYPE_USER = 2
        const val VIEW_TYPE_ASSISTANT_CITATION = 3
        const val VIEW_TYPE_ASSISTANT_GROUNDED = 4
        const val VIEW_TYPE_ASSISTANT_NO_EVIDENCE = 5
        const val VIEW_TYPE_ASSISTANT_ERROR = 6
        const val VIEW_TYPE_DRAFT_ACTION = 7
        const val VIEW_TYPE_DRAFT_LOADING = 8
        const val VIEW_TYPE_TYPING = 9
        const val TYPING_STEP_MS = 400L
        const val TYPING_STAGGER_MS = 150L
        const val TYPING_DIM_ALPHA = 0.35f
    }
}
