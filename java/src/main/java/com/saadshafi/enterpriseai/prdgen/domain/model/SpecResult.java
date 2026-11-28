package com.saadshafi.enterpriseai.prdgen.domain.model;

import java.util.List;

/** Outcome returned to callers and written to the audit trail. */
public record SpecResult(
        String subjectId,
        double score,
        RiskLevel riskLevel,
        List<String> reasons,
        String modelVersion) {

    public SpecResult {
        reasons = reasons == null ? List.of() : List.copyOf(reasons);
    }
}
