package kz.iitu.springlab.review;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
class WeeklyReviewDigest {
    private static final Logger log = LoggerFactory.getLogger(WeeklyReviewDigest.class);
    private final JdbcClient jdbc;

    WeeklyReviewDigest(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Scheduled(
            cron = "${lab13.digest.cron:0 0 9 * * MON}",
            zone = "Asia/Almaty",
            scheduler = "reviewDigestScheduler"
    )
    void publishDigest() {
        var totals = jdbc.sql("""
                SELECT book_id, COUNT(*) AS review_count
                FROM reviews
                GROUP BY book_id
                ORDER BY book_id
                """)
                .query((rs, row) -> "%d=%d".formatted(
                        rs.getLong("book_id"), rs.getLong("review_count")))
                .list();

        log.info("Weekly review digest on {} | reviews per book: {}",
                Thread.currentThread().getName(), totals);
    }
}
