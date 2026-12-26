package ma.biblio.gateway;

import java.util.Map;
import org.springframework.cloud.client.loadbalancer.reactive.ReactorLoadBalancerExchangeFilterFunction;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

@RestController
public class AggregationController {
    private final WebClient client;

    public AggregationController(ReactorLoadBalancerExchangeFilterFunction loadBalancer) {
        this.client = WebClient.builder().filter(loadBalancer).build();
    }

    @GetMapping("/api/details/{orderId}")
    public Mono<Map<String, Object>> details(@PathVariable("orderId") Long orderId) {
        return get("http://order-service/api/orders/" + orderId)
                .flatMap(order -> get("http://product-service/api/books/" + order.get("bookId"))
                        .map(book -> Map.<String, Object>of("order", order, "book", book)));
    }

    @SuppressWarnings("unchecked")
    private Mono<Map<String, Object>> get(String url) {
        return client.get().uri(url).retrieve()
                .bodyToMono(Map.class)
                .map(m -> (Map<String, Object>) m)
                .onErrorMap(WebClientResponseException.class,
                        ex -> new ResponseStatusException(ex.getStatusCode(), ex.getResponseBodyAsString(), ex));
    }
}
