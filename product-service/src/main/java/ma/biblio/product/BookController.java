package ma.biblio.product;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/books")
public class BookController {
    private final BookRepository repo;

    public BookController(BookRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Book> all() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public Book one(@PathVariable("id") Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Book create(@Valid @RequestBody Book book) {
        book.setId(null);
        return repo.save(book);
    }

    @PostMapping("/{id}/reserve")
    public void reserve(@PathVariable("id") Long id) {
        if (!repo.existsById(id))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Livre introuvable");
        if (repo.reserve(id) == 0)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Stock epuise");
    }

    @PostMapping("/{id}/release")
    public void release(@PathVariable("id") Long id) {
        repo.release(id);
    }
}