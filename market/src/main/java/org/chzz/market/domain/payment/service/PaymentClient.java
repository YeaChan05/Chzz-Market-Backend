package org.chzz.market.domain.payment.service;

import com.fasterxml.jackson.databind.JsonNode;
import java.lang.reflect.InvocationTargetException;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import org.chzz.market.domain.payment.dto.response.TossPaymentResponse;
import org.chzz.market.domain.payment.entity.PaymentApprovalAttempt;
import org.chzz.market.domain.payment.entity.Status;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@Component
@ConditionalOnProperty(prefix = "chzz.payment", name = "enabled", havingValue = "true", matchIfMissing = true)
public class PaymentClient {
    private static final String PAYMENTS_URL = "https://api.tosspayments.com/v1/payments";
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(5);
    private final WebClient webClient;
    private final String authorizationHeader;

    public PaymentClient(WebClient webClient, PaymentAuthorizationHeaderProvider.Factory providerFactory)
            throws InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        this.webClient = webClient;
        this.authorizationHeader = providerFactory.create(TossAuthorizationHeaderProvider.class).getAuthorizationHeader();
    }

    public TossPaymentResponse confirmPayment(PaymentApprovalAttempt attempt) {
        return webClient.post()
                .uri(PAYMENTS_URL + "/confirm")
                .header(HttpHeaders.AUTHORIZATION, authorizationHeader)
                .header("Idempotency-Key", attempt.getOrderNo())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("paymentKey", attempt.getPaymentKey(), "orderId", attempt.getOrderNo(),
                        "amount", attempt.getAmount()))
                .retrieve()
                .bodyToMono(TossPaymentResponse.class)
                .onErrorResume(WebClientResponseException.class, error -> declinedApproval(attempt, error))
                .blockOptional(REQUEST_TIMEOUT)
                .orElseThrow(() -> new IllegalStateException("결제 승인 응답이 비어 있습니다."));
    }

    private Mono<TossPaymentResponse> declinedApproval(PaymentApprovalAttempt attempt, WebClientResponseException error) {
        if (!error.getStatusCode().is4xxClientError()) return Mono.error(error);

        JsonNode body = error.getResponseBodyAs(JsonNode.class);
        String code = body == null ? "" : body.path("code").asText();
        Status status = switch (code) {
            case "REJECT_CARD_PAYMENT", "REJECT_CARD_COMPANY", "REJECT_ACCOUNT_PAYMENT" -> Status.ABORTED;
            case "NOT_FOUND_PAYMENT_SESSION" -> Status.EXPIRED;
            default -> null;
        };
        if (status == null) return Mono.error(error);

        TossPaymentResponse declined = new TossPaymentResponse();
        declined.setOrderId(attempt.getOrderNo());
        declined.setPaymentKey(attempt.getPaymentKey());
        declined.setTotalAmount(attempt.getAmount());
        declined.setCurrency("KRW");
        declined.setStatus(status);
        return Mono.just(declined);
    }

    public Optional<TossPaymentResponse> findPayment(String paymentKey) {
        return webClient.get()
                .uri(PAYMENTS_URL + "/{paymentKey}", paymentKey)
                .header(HttpHeaders.AUTHORIZATION, authorizationHeader)
                .retrieve()
                .bodyToMono(TossPaymentResponse.class)
                .onErrorResume(WebClientResponseException.NotFound.class, ignored -> Mono.empty())
                .blockOptional(REQUEST_TIMEOUT);
    }
}
