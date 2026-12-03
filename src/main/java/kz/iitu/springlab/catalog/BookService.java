package kz.iitu.springlab.catalog;

import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@CacheConfig(cacheNames = "books")
public class BookService {

    private final BookRepository repository;

    public BookService(BookRepository repository) {
        this.repository = repository;
    }

    public List<Book> findAll(String author) {
        if (author == null || author.isBlank()) {
            return repository.findAll();
        }
        String needle = author.toLowerCase();
        return repository.findAll().stream()
                .filter(b -> b.author().toLowerCase().contains(needle))
                .toList();
    }

    @Cacheable(key = "#id", unless = "#result == null")
    public Optional<Book> findById(long id) {
        return repository.findById(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public Book create(Book book) {
        return repository.save(new Book(null, book.title(), book.author(), book.year()));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @CacheEvict(key = "#id")
    public Optional<Book> replace(long id, Book book) {
        if (repository.findById(id).isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(repository.save(new Book(id, book.title(), book.author(), book.year())));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<Book> createAll(List<Book> books) {
        return books.stream().map(this::create).toList();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @CacheEvict(key = "#id")
    public boolean delete(long id) {
        return repository.deleteById(id);
    }
}
