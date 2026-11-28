package com.saadshafi.enterpriseai.prdgen.domain.port.out;

import com.saadshafi.enterpriseai.prdgen.domain.model.Prediction;
import com.saadshafi.enterpriseai.prdgen.domain.model.SpecRequest;

/** Outbound port (driven side): any model runtime (Python service, ONNX, DJL) can implement it. */
@FunctionalInterface
public interface ModelInferencePort {

    Prediction predict(SpecRequest request);
}
