package ma.biblio.order;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "payment-service")
public interface PaymentClient {
    record PaymentRequest(Long orderId, double amount) {
    }

    record PaymentResponse(String status) {
    }

    @PostMapping("/api/payments")
    PaymentResponse pay(@RequestBody PaymentRequest request);
}