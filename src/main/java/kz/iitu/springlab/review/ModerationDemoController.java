package kz.iitu.springlab.review;

import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/lab13/moderation")
class ModerationDemoController {
    private static final Logger log =
            LoggerFactory.getLogger(ModerationDemoController.class);
    private final ReviewModerationService moderation;

    ModerationDemoController(ReviewModerationService moderation) {
        this.moderation = moderation;
    }

    @GetMapping("/{mode}/{reviewId}")
    Map<String, String> demo(@PathVariable String mode, @PathVariable long reviewId) {
        String requestThread = Thread.currentThread().getName();
        log.info("Moderation request {} for review {} on {}", mode, reviewId, requestThread);
        switch (mode) {
            case "sync" -> moderation.checkSynchronously(reviewId);
            case "async" -> moderation.checkAsync(reviewId);
            case "self" -> moderation.checkViaSelfInvocation(reviewId);
            default -> throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return Map.of("mode", mode, "requestThread", requestThread);
    }
}
