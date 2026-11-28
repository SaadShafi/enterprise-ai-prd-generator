package com.saadshafi.enterpriseai.prdgen.domain.spec;

import java.util.List;

/** Outbound port to an issue tracker (JIRA, Linear, Azure DevOps). Returns created issue keys. */
public interface TrackerPort {

    List<String> publish(Spec spec);
}
