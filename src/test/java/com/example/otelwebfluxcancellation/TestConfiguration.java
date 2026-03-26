package com.example.otelwebfluxcancellation;

import io.opentelemetry.sdk.autoconfigure.spi.AutoConfigurationCustomizerProvider;
import io.opentelemetry.sdk.testing.exporter.InMemorySpanExporter;
import io.opentelemetry.sdk.trace.export.SimpleSpanProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TestConfiguration {
    @Bean
    InMemorySpanExporter inMemorySpanExporter() {
        return InMemorySpanExporter.create();
    }

    @Bean
    AutoConfigurationCustomizerProvider otelCustomizer(InMemorySpanExporter exporter) {
        return customizer -> customizer.addTracerProviderCustomizer((tpb, config) ->
                tpb.addSpanProcessor(SimpleSpanProcessor.create(exporter)));
    }
}
