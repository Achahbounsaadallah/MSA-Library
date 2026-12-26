package ma.biblio.payment;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    public record PaymentRequest(Long orderId, double amount) {
    }

    public record PaymentResponse(String status) {
    }

    private volatile String mode = "OK";

    @PostMapping("/mode/{mode}")
    public String mode(@PathVariable("mode") String mode) {
        String normalized = mode.toUpperCase();
        if (!normalized.equals("OK") && !normalized.equals("FAIL") && !normalized.equals("SLOW")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Mode invalide. Valeurs autorisees : OK, FAIL, SLOW");
        }
        this.mode = normalized;
        return "mode=" + this.mode;
    }

    @PostMapping
    public PaymentResponse pay(@RequestBody PaymentRequest req) throws InterruptedException {
        if (mode.equals("FAIL"))
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR);
        if (mode.equals("SLOW"))
            Thread.sleep(5000);
        return new PaymentResponse(req.amount() > 100 ? "REFUSED" : "ACCEPTED");
    }
}