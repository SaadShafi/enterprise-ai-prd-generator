package com.saadshafi.enterpriseai.prdgen.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.saadshafi.enterpriseai.prdgen.domain.model.Prediction;
import com.saadshafi.enterpriseai.prdgen.domain.model.RiskLevel;
import com.saadshafi.enterpriseai.prdgen.domain.model.SpecRequest;
import com.saadshafi.enterpriseai.prdgen.domain.model.SpecResult;
import com.saadshafi.enterpriseai.prdgen.domain.policy.RiskPolicy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class SpecServiceTest {

    private final List<SpecResult> audited = new ArrayList<>();

    private SpecService serviceReturning(double score) {
        return new SpecService(
                request -> new Prediction(score, List.of("feature_a"), "test-1"),
                (request, result) -> audited.add(result),
                new RiskPolicy(0.5, 0.8));
    }

    @Test
    void classifiesHighScoresAsHighRiskAndAuditsTheDecision() {
        SpecResult result = serviceReturning(0.93).analyze(new SpecRequest("abc-123", Map.of("amount", 950.0)));

        assertThat(result.riskLevel()).isEqualTo(RiskLevel.HIGH);
        assertThat(result.modelVersion()).isEqualTo("test-1");
        assertThat(audited).containsExactly(result);
    }

    @Test
    void classifiesLowScoresAsLowRisk() {
        SpecResult result = serviceReturning(0.1).analyze(new SpecRequest("abc-123", Map.of()));

        assertThat(result.riskLevel()).isEqualTo(RiskLevel.LOW);
    }
}
