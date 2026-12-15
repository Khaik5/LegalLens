package com.example.lagallens.presentation.feature.contracts.contract

import androidx.annotation.StringRes
import com.example.lagallens.R
import com.example.lagallens.domain.model.EmploymentContract
import com.example.lagallens.domain.model.EmploymentContractSource
import com.example.lagallens.domain.model.EmploymentContractRisk
import com.example.lagallens.domain.model.EmploymentContractStatus
import com.example.lagallens.domain.model.EmploymentContractType

/** Display name of the contract type, used as the subtitle wherever a contract is listed. */
@StringRes
fun EmploymentContractType.labelRes(): Int = when (this) {
    EmploymentContractType.EMPLOYMENT -> R.string.contract_detail_type_employment
    EmploymentContractType.SERVICE -> R.string.contract_detail_type_service
    EmploymentContractType.COMMERCIAL -> R.string.contract_detail_type_commercial
}

/** Every displayed value comes from the contract, so any stored or backend contract renders the same way. */
fun EmploymentContract.toContractListItem(subtitle: String): ContractListItem {
    val processingStatus = when (status) {
        EmploymentContractStatus.COMPLETE -> ContractProcessingStatus.COMPLETE
        EmploymentContractStatus.PROCESSING -> ContractProcessingStatus.PROCESSING
        EmploymentContractStatus.DRAFT -> ContractProcessingStatus.DRAFT
        EmploymentContractStatus.PENDING_REVIEW -> ContractProcessingStatus.PENDING_REVIEW
    }
    val riskLevel = when (risk) {
        // The list filter keeps three levels; VERY_LOW only changes the label below.
        EmploymentContractRisk.VERY_LOW, EmploymentContractRisk.LOW -> ContractRiskLevel.LOW
        EmploymentContractRisk.MEDIUM -> ContractRiskLevel.MEDIUM
        EmploymentContractRisk.HIGH -> ContractRiskLevel.HIGH
        EmploymentContractRisk.CRITICAL -> ContractRiskLevel.CRITICAL
        EmploymentContractRisk.NOT_ANALYZED -> ContractRiskLevel.NOT_ANALYZED
    }
    val statusRes = when (processingStatus) {
        ContractProcessingStatus.COMPLETE -> R.string.contract_complete_status
        ContractProcessingStatus.PROCESSING -> R.string.contract_processing_status
        ContractProcessingStatus.DRAFT -> R.string.contract_draft_status
        ContractProcessingStatus.PENDING_REVIEW -> R.string.contract_pending_review_status
    }
    val riskRes = when (riskLevel) {
        ContractRiskLevel.LOW -> if (risk == EmploymentContractRisk.VERY_LOW) R.string.contract_very_low_risk else R.string.contract_low_risk
        ContractRiskLevel.MEDIUM -> R.string.contract_medium_risk
        ContractRiskLevel.HIGH, ContractRiskLevel.CRITICAL -> R.string.contract_high_risk
        ContractRiskLevel.NOT_ANALYZED -> R.string.contract_not_analyzed_risk
    }
    val (statusBackgroundRes, statusTextColorRes) = when (processingStatus) {
        ContractProcessingStatus.COMPLETE -> R.drawable.bg_contract_status_complete to R.color.contract_complete
        ContractProcessingStatus.PROCESSING -> R.drawable.bg_contract_status_processing to R.color.contract_pending
        ContractProcessingStatus.DRAFT -> R.drawable.bg_contract_status_draft to R.color.legal_lens_auth_accent
        ContractProcessingStatus.PENDING_REVIEW -> R.drawable.bg_contract_status_processing to R.color.contract_pending
    }
    val isHighRisk = riskLevel == ContractRiskLevel.HIGH || riskLevel == ContractRiskLevel.CRITICAL
    val riskIconRes = when {
        isHighRisk -> R.drawable.ic_dashboard_risk_high
        riskLevel == ContractRiskLevel.NOT_ANALYZED -> R.drawable.ic_contract_risk_pending
        // A medium risk is a warning, not the green check of a safe contract.
        riskLevel == ContractRiskLevel.MEDIUM -> R.drawable.ic_contract_risk_medium
        else -> R.drawable.ic_dashboard_risk_low
    }
    val riskTextColorRes = when {
        isHighRisk -> R.color.contract_risk_high
        riskLevel == ContractRiskLevel.NOT_ANALYZED -> R.color.legal_lens_secondary_text
        riskLevel == ContractRiskLevel.MEDIUM -> R.color.contract_pending
        else -> R.color.contract_complete
    }
    val contractType = when (type) {
        EmploymentContractType.EMPLOYMENT -> ContractType.EMPLOYMENT
        EmploymentContractType.SERVICE -> ContractType.SERVICE
        EmploymentContractType.COMMERCIAL -> ContractType.COMMERCIAL
    }
    val detailTypeRes = type.labelRes()
    return ContractListItem(
        id = id,
        statusRes = statusRes,
        riskRes = riskRes,
        detailTypeRes = detailTypeRes,
        contractType = contractType,
        processingStatus = processingStatus,
        riskLevel = riskLevel,
        statusBackgroundRes = statusBackgroundRes,
        statusTextColorRes = statusTextColorRes,
        contractIconBackgroundRes = if (isHighRisk) R.drawable.bg_contract_document_alert else R.drawable.bg_contract_document_normal,
        contractIconTintRes = if (isHighRisk) R.color.contract_risk_high else R.color.legal_lens_auth_accent,
        riskIconRes = riskIconRes,
        riskTextColorRes = riskTextColorRes,
        titleOverride = title,
        subtitleOverride = subtitle,
        documentId = documentId,
        content = content
    )
}

/** The type label, plus where the contract came from and whether it still needs the user's review. */
fun contractTypeLabel(context: android.content.Context, @StringRes typeRes: Int, isAiGenerated: Boolean, needsReview: Boolean): String =
    buildList {
        add(context.getString(typeRes))
        if (isAiGenerated) add(context.getString(R.string.contract_source_ai_generated))
        if (needsReview) add(context.getString(R.string.contract_needs_review))
    }.joinToString(" · ")

fun EmploymentContract.typeLabel(context: android.content.Context): String =
    contractTypeLabel(context, type.labelRes(), source == EmploymentContractSource.AI_GENERATED, reviewRequired == true)
