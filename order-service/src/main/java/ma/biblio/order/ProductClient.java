package ma.biblio.order;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "product-service")
public interface ProductClient {
    record BookDto(Long id, String title, double price, int stock) {
    }

    @GetMapping("/api/books/{id}")
    BookDto get(@PathVariable("id") Long id);

    @PostMapping("/api/books/{id}/reserve")
    void reserve(@PathVariable("id") Long id);

    @PostMapping("/api/books/{id}/release")
    void release(@PathVariable("id") Long id);
}