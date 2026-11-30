package com.example.lagallens.data.mapper

import com.example.lagallens.data.model.response.AnalysisOverviewResponse
import com.example.lagallens.data.model.response.AnalysisResultResponse
import com.example.lagallens.data.model.response.ContractResponse
import com.example.lagallens.domain.model.EmploymentContractRisk
import com.example.lagallens.domain.model.analysis.AnalysisSeverity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VeryLowRiskMappingTest {
    private fun contract(level: String?) = ContractResponse(
        id = 1, title = "A", status = "DRAFT", description = null,
        createdAt = "2026-11-10T09:30:00.000Z", updatedAt = "2026-11-10T09:30:00.000Z",
        latestRiskLevel = level
    )

    private fun result(level: String?) = AnalysisResultResponse(
        jobId = "job", contractId = 1, documentId = 1,
        overview = AnalysisOverviewResponse(15, level, 3, 0, 0),
        summarySections = null, keyFacts = null, parties = null, obligations = null,
        findings = null, citations = null, access = null
    )

    @Test fun aVeryLowContractKeepsItsOwnLevel() {
        assertEquals(EmploymentContractRisk.VERY_LOW, contract("VERY_LOW").toContract().risk)
        assertEquals(EmploymentContractRisk.LOW, contract("LOW").toContract().risk)
    }

    @Test fun aVeryLowAnalysisIsFlaggedWhileItsSeverityStaysLow() {
        val veryLow = AnalysisResultMapper.toOverview(result("VERY_LOW"))
        assertEquals(AnalysisSeverity.LOW, veryLow.severity)
        assertTrue(veryLow.isVeryLow)
        assertFalse(AnalysisResultMapper.toOverview(result("LOW")).isVeryLow)
    }
}
