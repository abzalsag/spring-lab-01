package kz.iitu.springlab.review;

import java.util.List;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReviewService {
    private final JdbcClient jdbc;

    public ReviewService(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public record ReviewDto(long id, long bookId, String body) {}

    @Cacheable(cacheNames = "reviews", key = "#p0")
    public List<ReviewDto> forBook(long bookId) {
        return List.copyOf(jdbc.sql("""
                SELECT id, book_id, body
                FROM reviews
                WHERE book_id = :bookId
                ORDER BY id
                """)
                .param("bookId", bookId)
                .query((rs, row) -> new ReviewDto(
                        rs.getLong("id"), rs.getLong("book_id"), rs.getString("body")))
                .list());
    }

    @CacheEvict(cacheNames = "reviews", key = "#p0")
    public void add(long bookId, String body) {
        jdbc.sql("INSERT INTO reviews (book_id, body) VALUES (:bookId, :body)")
                .param("bookId", bookId)
                .param("body", body)
                .update();
    }

    @CacheEvict(cacheNames = "reviews", key = "#p0")
    public void update(long bookId, long reviewId, String body) {
        int changed = jdbc.sql("""
                UPDATE reviews SET body = :body
                WHERE id = :reviewId AND book_id = :bookId
                """)
                .param("body", body)
                .param("reviewId", reviewId)
                .param("bookId", bookId)
                .update();
        requireReview(changed);
    }

    @CacheEvict(cacheNames = "reviews", key = "#p0")
    public void delete(long bookId, long reviewId) {
        int changed = jdbc.sql("""
                DELETE FROM reviews WHERE id = :reviewId AND book_id = :bookId
                """)
                .param("reviewId", reviewId)
                .param("bookId", bookId)
                .update();
        requireReview(changed);
    }

    private void requireReview(int changed) {
        if (changed == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Review not found");
        }
    }
}
