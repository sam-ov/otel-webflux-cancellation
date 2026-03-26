package com.example.otelwebfluxcancellation;

import io.opentelemetry.sdk.testing.exporter.InMemorySpanExporter;
import io.opentelemetry.sdk.trace.data.SpanData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestConfiguration.class)
class RequestSpanTests {
    @LocalServerPort
    private int port;

    @Autowired
    private InMemorySpanExporter inMemorySpanExporter;

    private WebClient webClient;

    @BeforeEach
    void setUp() {
        inMemorySpanExporter.reset();
        webClient = WebClient.builder()
                .baseUrl("http://localhost:" + port)
                .build();
    }

    @Test
    void successfulRequestRecordsServerSpan() {
        Mono<String> exchange = webClient.get()
                .uri("/good")
                .retrieve()
                .bodyToMono(String.class)
                .onErrorComplete();

        exchange.timeout(Duration.ofSeconds(1), Mono.empty()).blockOptional();

        assertThat(inMemorySpanExporter.getFinishedSpanItems()).extracting(SpanData::getName)
                .containsExactlyInAnyOrder("GET /good", TestController.INNER_SPAN_NAME);
    }

    @Test
    void failedRequestRecordsServerSpan() {
        Mono<String> exchange = webClient.get()
                .uri("/bad")
                .retrieve()
                .bodyToMono(String.class)
                .onErrorComplete();

        exchange.timeout(Duration.ofSeconds(1), Mono.empty()).blockOptional();

        assertThat(inMemorySpanExporter.getFinishedSpanItems()).extracting(SpanData::getName)
                .containsExactlyInAnyOrder("GET /bad", TestController.INNER_SPAN_NAME);
    }

    @Test
    void cancelledRequestRecordsServerSpan() {
        Mono<String> exchange = webClient.get()
                .uri("/never")
                .retrieve()
                .bodyToMono(String.class)
                .onErrorComplete();

        exchange.timeout(Duration.ofSeconds(1), Mono.empty()).blockOptional();

        assertThat(inMemorySpanExporter.getFinishedSpanItems()).extracting(SpanData::getName)
                .containsExactlyInAnyOrder("GET /never", TestController.INNER_SPAN_NAME);
    }
}
