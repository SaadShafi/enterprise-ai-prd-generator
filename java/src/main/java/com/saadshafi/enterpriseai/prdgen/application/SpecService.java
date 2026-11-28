package com.saadshafi.enterpriseai.prdgen.application;

import com.saadshafi.enterpriseai.prdgen.domain.model.Prediction;
import com.saadshafi.enterpriseai.prdgen.domain.model.SpecRequest;
import com.saadshafi.enterpriseai.prdgen.domain.model.SpecResult;
import com.saadshafi.enterpriseai.prdgen.domain.policy.RiskPolicy;
import com.saadshafi.enterpriseai.prdgen.domain.port.in.AnalyzeSpecUseCase;
import com.saadshafi.enterpriseai.prdgen.domain.port.out.AuditPort;
import com.saadshafi.enterpriseai.prdgen.domain.port.out.ModelInferencePort;
import java.util.Objects;

/**
 * Application service (use case). Framework-free: it only knows ports, which keeps it
 * testable without Spring and lets adapters be swapped (Adapter + Strategy patterns).
 */
public final class SpecService implements AnalyzeSpecUseCase {

    private final ModelInferencePort inference;
    private final AuditPort audit;
    private final RiskPolicy policy;

    public SpecService(ModelInferencePort inference, AuditPort audit, RiskPolicy policy) {
        this.inference = Objects.requireNonNull(inference);
        this.audit = Objects.requireNonNull(audit);
        this.policy = Objects.requireNonNull(policy);
    }

    @Override
    public SpecResult analyze(SpecRequest request) {
        Prediction prediction = inference.predict(request);
        SpecResult result = new SpecResult(
                request.subjectId(),
                prediction.score(),
                policy.classify(prediction.score()),
                prediction.reasons(),
                prediction.modelVersion());
        audit.record(request, result);
        return result;
    }
}
