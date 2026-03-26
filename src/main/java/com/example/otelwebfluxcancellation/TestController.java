package com.example.otelwebfluxcancellation;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.trace.Tracer;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
public class TestController {
    public static final String INNER_SPAN_NAME = "custom_span";

    private final Tracer tracer;

    public TestController(OpenTelemetry otel) {
        tracer = otel.getTracer(getClass().getName());
    }

    @GetMapping("/good")
    public Mono<String> good() {
        return Mono.defer(() -> {
            tracer.spanBuilder(INNER_SPAN_NAME).startSpan().end();
            return Mono.just("good");
        });
    }

    @GetMapping("/bad")
    public Mono<String> bad() {
        return Mono.defer(() -> {
            tracer.spanBuilder(INNER_SPAN_NAME).startSpan().end();
            return Mono.error(new IllegalStateException("bad"));
        });
    }

    @GetMapping("/never")
    public Mono<String> never() {
        return Mono.defer(() -> {
            tracer.spanBuilder(INNER_SPAN_NAME).startSpan().end();
            return Mono.never();
        });
    }
}
