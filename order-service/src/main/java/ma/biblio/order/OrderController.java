package ma.biblio.order;

import feign.FeignException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    public record CreateOrderRequest(
            @NotNull Long bookId,
            @NotBlank String member) {
    }

    private final LoanOrderRepository repo;
    private final ProductClient productClient;
    private final PaymentClient paymentClient;
    private final CircuitBreakerFactory<?, ?> circuitBreakerFactory;

    public OrderController(
            LoanOrderRepository repo,
            ProductClient productClient,
            PaymentClient paymentClient,
            CircuitBreakerFactory<?, ?> circuitBreakerFactory) {
        this.repo = repo;
        this.productClient = productClient;
        this.paymentClient = paymentClient;
        this.circuitBreakerFactory = circuitBreakerFactory;
    }

    @GetMapping
    public List<LoanOrder> all() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public LoanOrder one(@PathVariable("id") Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Commande introuvable"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LoanOrder create(@Valid @RequestBody CreateOrderRequest req) {
        // 1. Recuperer les informations du livre (titre, prix)
        ProductClient.BookDto book;
        try {
            book = productClient.get(req.bookId());
        } catch (FeignException.NotFound ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Livre introuvable");
        } catch (FeignException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Service catalogue indisponible");
        }

        // 2. Reserver 1 exemplaire du livre (stock - 1)
        try {
            productClient.reserve(req.bookId());
        } catch (FeignException.NotFound ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Livre introuvable");
        } catch (FeignException.Conflict ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Stock epuise");
        } catch (FeignException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Service catalogue indisponible");
        }

        // 3. Creer la commande en base locale (statut PENDING)
        LoanOrder order = repo.save(new LoanOrder(book.id(), req.member(), book.price()));

        // 4. Appeler payment-service protege par Circuit Breaker + Timeout (Resilience4j)
        String paymentStatus = circuitBreakerFactory.create("payment").run(
                () -> paymentClient.pay(new PaymentClient.PaymentRequest(order.getId(), order.getAmount())).status(),
                throwable -> {
                    log.warn("Echec paiement pour commande {} : {}", order.getId(), throwable.getMessage());
                    return "UNAVAILABLE";
                });

        // 5. Finaliser ou compenser (Saga : liberer le stock en cas de refus ou panne)
        if ("ACCEPTED".equalsIgnoreCase(paymentStatus)) {
            order.finish("CONFIRMED", "Paiement accepte");
        } else {
            releaseStockSafely(book.id(), order.getId());
            if ("REFUSED".equalsIgnoreCase(paymentStatus)) {
                order.finish("CANCELLED", "Paiement refuse");
            } else {
                order.finish("CANCELLED", "Service paiement indisponible");
            }
        }

        return repo.save(order);
    }

    private void releaseStockSafely(Long bookId, Long orderId) {
        try {
            productClient.release(bookId);
        } catch (Exception ex) {
            log.error("Impossible de liberer le stock du livre {} pour la commande {} : {}",
                    bookId, orderId, ex.getMessage());
        }
    }
}
