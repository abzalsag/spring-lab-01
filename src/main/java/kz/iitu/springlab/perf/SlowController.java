package kz.iitu.springlab.perf;

import java.util.Map;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@Profile("perf")
@RestController
class SlowController {
    @GetMapping("/api/slow")
    Map<String, Object> slow() throws InterruptedException {
        Thread.sleep(300);
        Thread thread = Thread.currentThread();
        return Map.of("virtual", thread.isVirtual(), "thread", thread.toString());
    }
}
