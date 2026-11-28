package com.saadshafi.enterpriseai.prdgen.domain.port.in;

import com.saadshafi.enterpriseai.prdgen.domain.model.SpecRequest;
import com.saadshafi.enterpriseai.prdgen.domain.model.SpecResult;

/** Inbound port (driving side): what the outside world can ask this service to do. */
public interface AnalyzeSpecUseCase {

    SpecResult analyze(SpecRequest request);
}
