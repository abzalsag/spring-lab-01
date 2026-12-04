# Laboratory work 13 — Performance evidence

Variant 7. Delay: 300 ms. MVC platform pool: 25 threads. All measurements used oha locally with 2,000 requests at concurrency 200, after a warm-up of 500 requests at concurrency 50. MVC used port 8088 and WebFlux used port 8089.

Theoretical MVC platform-thread ceiling: 25 / 0.300 s ≈ **83.33 req/s**.

| Configuration | Concurrency | req/s | p50, ms | p99, ms | Errors |
| --- | ---: | ---: | ---: | ---: | ---: |
| MVC, platform threads (25) | 200 | 81.96 | 2430.90 | 2451.80 | 0 |
| MVC, virtual threads | 200 | 641.12 | 308.97 | 336.53 | 0 |
| WebFlux, Mono.delay | 200 | 651.72 | 304.28 | 339.54 | 0 |
| WebFlux, Thread.sleep on the event loop | 200 | 32.92 | 5466.00 | 34334.40 | 8 |
| WebFlux, sleep on boundedElastic | 200 | 313.96 | 605.10 | 1212.30 | 0 |

The platform-thread run reached 81.96 req/s, about 98% of the 83.33 req/s ceiling predicted by Little’s law for 25 threads occupied for 300 ms each, and excess requests waited for a free thread. With 200 concurrent requests and an ideal response time of 300 ms, Little’s law gives a reference rate of about 666.67 req/s, and virtual threads reached 641.12 req/s. WebFlux with Mono.delay reached 651.72 req/s because pending timers let requests wait without holding a worker thread for the whole delay. Sleeping on the event loop reduced throughput to 32.92 req/s because each blocked worker stopped handling other connections, raising p99 to 34.33 s and producing eight errors. Moving the sleep to boundedElastic raised throughput to 313.96 req/s because the event loop could keep serving connections, while the blocking worker pool still limited how many sleeps could run at once.
