package kz.iitu.springlab.review;

import java.util.concurrent.CompletableFuture;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class ReviewModerationService {
    private static final Logger log =
            LoggerFactory.getLogger(ReviewModerationService.class);

    public void checkSynchronously(long reviewId) {
        log.info("Moderation started for review {} on {}", reviewId,
                Thread.currentThread().getName());
        try {
            Thread.sleep(2000);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Moderation interrupted", ex);
        }
        log.info("Moderation finished for review {}", reviewId);
    }

    @Async("reviewModerationExecutor")
    public CompletableFuture<Void> checkAsync(long reviewId) {
        checkSynchronously(reviewId);
        return CompletableFuture.completedFuture(null);
    }

    public void checkViaSelfInvocation(long reviewId) {
        checkAsync(reviewId);
    }
}
