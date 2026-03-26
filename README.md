Demonstrates a bug where auto-instrument spans are not finished or exported for a canceled request.

[TestController.java](src/main/java/com/example/otelwebfluxcancellation/TestController.java)
contains three endpoints:

- `/good`: returns `Mono.just("good")`
- `/bad`: returns `Mono.error(...)`
- `/never`: returns `Mono.never()`

Each endpoint uses the `Tracer` to record a custom span.

**Expected behaviour:** calling any endpoint always creates two spans: the auto-instrumented
`SERVER`
span, and the custom child span.

**Actual behaviour:** when I call the `/never` endpoint and then cancel the request, the custom
child span is recorded, but the auto-instrumented `SERVER` span is missing. The custom child span
points to a non-existent parent span.

## How to reproduce

Run:

```bash
./gradlew test
```

- PASS: `successfulRequestRecordsServerSpan`
- PASS: `failedRequestRecordsServerSpan`
- FAIL: `cancelledRequestRecordsServerSpan`