package kz.iitu.springlab.review;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books/{bookId}/reviews")
public class ReviewController {
    private final ReviewService reviews;

    public ReviewController(ReviewService reviews) {
        this.reviews = reviews;
    }

    public record ReviewInput(@NotBlank @Size(max = 1000) String body) {}

    @GetMapping
    public List<ReviewService.ReviewDto> forBook(@PathVariable long bookId) {
        return reviews.forBook(bookId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void add(@PathVariable long bookId, @Valid @RequestBody ReviewInput input) {
        reviews.add(bookId, input.body());
    }

    @PutMapping("/{reviewId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@PathVariable long bookId, @PathVariable long reviewId,
                       @Valid @RequestBody ReviewInput input) {
        reviews.update(bookId, reviewId, input.body());
    }

    @DeleteMapping("/{reviewId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long bookId, @PathVariable long reviewId) {
        reviews.delete(bookId, reviewId);
    }
}
