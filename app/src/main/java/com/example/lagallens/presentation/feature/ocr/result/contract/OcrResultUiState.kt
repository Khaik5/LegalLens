package com.example.lagallens.presentation.feature.ocr.result.contract

data class OcrResultUiState(
    val confidenceLabel: String = "",
    @androidx.annotation.StringRes val confidenceLabelRes: Int? = null,
    val confidencePercentage: String = "",
    val documentText: String = "",
    val documentName: String = "",
    val documentDetails: String = "",
    val documentId: String = "",
    val contractId: String? = null,
    val documentUri: String? = null,
    val mimeType: String = "",
    val warnings: List<com.example.lagallens.domain.model.ocr.OcrWarning> = emptyList(),
    val isSampleContent: Boolean = false,
    val isReviewConfirmed: Boolean = false,
    /** The recognized text was read from the backend, so an empty [documentText] really is empty. */
    val isTextLoaded: Boolean = false,
    /** The text was copied from the file itself (a PDF text layer or a saved draft), not recognised from an image. */
    val isTextLayer: Boolean = false,
    val errorMessageRes: Int? = null
)
