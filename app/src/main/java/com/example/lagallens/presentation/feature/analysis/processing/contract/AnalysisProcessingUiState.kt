package com.example.lagallens.presentation.feature.analysis.processing.contract

import com.example.lagallens.R
import com.example.lagallens.presentation.common.model.ProcessingTimelineStep
import com.example.lagallens.presentation.common.model.ProcessingTimelineStepStatus

data class AnalysisProcessingUiState(
    val documentName: String = "",
    val documentMetadata: String = "",
    val completion: AnalysisProcessingUiEffect? = null,
    val activeStepId: Int = 2,
    val steps: List<ProcessingTimelineStep> = processingSteps(activeStepId)
) {
    fun withActiveStep(activeStepId: Int): AnalysisProcessingUiState = copy(
        activeStepId = activeStepId,
        steps = processingSteps(activeStepId)
    )

    companion object {
        /** An active step past this one means every step is done. */
        const val LAST_STEP_ID = 6
    }
}

private fun processingSteps(activeStepId: Int): List<ProcessingTimelineStep> = listOf(
    ProcessingTimelineStep(
        id = 1,
        titleRes = R.string.analysis_processing_read_contract_title,
        descriptionRes = R.string.analysis_processing_read_contract_description,
        status = stepStatus(id = 1, activeStepId = activeStepId),
        hasConnector = true,
        connectorColorRes = connectorColor(id = 1, activeStepId = activeStepId)
    ),
    ProcessingTimelineStep(
        id = 2,
        titleRes = R.string.analysis_processing_extract_clauses_title,
        descriptionRes = R.string.analysis_processing_extract_clauses_description,
        status = stepStatus(id = 2, activeStepId = activeStepId),
        hasConnector = true,
        connectorColorRes = connectorColor(id = 2, activeStepId = activeStepId)
    ),
    ProcessingTimelineStep(
        id = 3,
        titleRes = R.string.analysis_processing_find_information_title,
        descriptionRes = R.string.analysis_processing_find_information_description,
        status = stepStatus(id = 3, activeStepId = activeStepId),
        hasConnector = true,
        connectorColorRes = connectorColor(id = 3, activeStepId = activeStepId)
    ),
    ProcessingTimelineStep(
        id = 4,
        titleRes = R.string.analysis_processing_check_risks_title,
        descriptionRes = R.string.analysis_processing_check_risks_description,
        status = stepStatus(id = 4, activeStepId = activeStepId),
        hasConnector = true,
        connectorColorRes = connectorColor(id = 4, activeStepId = activeStepId)
    ),
    ProcessingTimelineStep(
        id = 5,
        titleRes = R.string.analysis_processing_find_legal_basis_title,
        descriptionRes = R.string.analysis_processing_find_legal_basis_description,
        status = stepStatus(id = 5, activeStepId = activeStepId),
        hasConnector = true,
        connectorColorRes = connectorColor(id = 5, activeStepId = activeStepId)
    ),
    ProcessingTimelineStep(
        id = 6,
        titleRes = R.string.analysis_processing_create_summary_title,
        descriptionRes = R.string.analysis_processing_create_summary_description,
        status = stepStatus(id = 6, activeStepId = activeStepId),
        hasConnector = false,
        connectorColorRes = R.color.ocr_saved_border
    )
)

private fun stepStatus(id: Int, activeStepId: Int): ProcessingTimelineStepStatus = when {
    id < activeStepId -> ProcessingTimelineStepStatus.COMPLETED
    id == activeStepId -> ProcessingTimelineStepStatus.ACTIVE
    else -> ProcessingTimelineStepStatus.PENDING
}

private fun connectorColor(id: Int, activeStepId: Int): Int = if (id < activeStepId) {
    R.color.ocr_saved_teal
} else {
    R.color.ocr_saved_border
}
