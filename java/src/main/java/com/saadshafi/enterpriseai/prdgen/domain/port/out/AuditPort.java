package com.saadshafi.enterpriseai.prdgen.domain.port.out;

import com.saadshafi.enterpriseai.prdgen.domain.model.SpecRequest;
import com.saadshafi.enterpriseai.prdgen.domain.model.SpecResult;

/** Outbound port for the audit trail (log, database or event store). */
@FunctionalInterface
public interface AuditPort {

    void record(SpecRequest request, SpecResult result);
}
