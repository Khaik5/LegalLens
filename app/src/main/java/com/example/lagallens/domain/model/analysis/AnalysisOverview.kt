package com.example.lagallens.domain.model.analysis

data class AnalysisOverview(
    val score: Int,
    val keyFactsCount: Int,
    val riskCount: Int,
    val referenceCount: Int,
    val severity: AnalysisSeverity? = null,
    /** The backend level is VERY_LOW; [severity] stays LOW because findings only use three levels. */
    val isVeryLow: Boolean = false
)
