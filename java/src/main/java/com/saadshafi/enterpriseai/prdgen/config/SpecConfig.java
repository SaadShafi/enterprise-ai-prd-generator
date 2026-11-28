package com.saadshafi.enterpriseai.prdgen.config;

import com.saadshafi.enterpriseai.prdgen.application.SpecService;
import com.saadshafi.enterpriseai.prdgen.domain.spec.TrackerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SpecConfig {

    @Bean
    SpecService specService(TrackerPort tracker) {
        return new SpecService(tracker);
    }
}
