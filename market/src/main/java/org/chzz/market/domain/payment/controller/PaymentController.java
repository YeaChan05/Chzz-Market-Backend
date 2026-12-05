package org.chzz.market.domain.payment.controller;

import jakarta.validation.Valid;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.chzz.market.common.config.LoginUser;
import org.chzz.market.domain.payment.dto.request.ApprovalRequest;
import org.chzz.market.domain.payment.dto.response.ApprovalResponse;
import org.chzz.market.domain.payment.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.RestController;

@RestController
@ConditionalOnProperty(prefix = "chzz.payment", name = "enabled", havingValue = "true", matchIfMissing = true)
@RequiredArgsConstructor
@RequestMapping("/v1/payments")
public class PaymentController implements PaymentApi {
    private final PaymentService paymentService;

    @Override
    @PostMapping("/approval")
    public ResponseEntity<ApprovalResponse> approvePayment(@LoginUser Long userId, @Valid @RequestBody ApprovalRequest request) {
        ApprovalResponse approval = paymentService.approval(userId, request);
        return ResponseEntity.status(HttpStatus.OK).body(approval); // TODO: redirect to payment page
    }

    @Override
    @PostMapping("/order-id")
    public ResponseEntity<Map<String, String>> createOrderId(@LoginUser Long userId, @RequestParam Long auctionId) {
        String orderId = paymentService.createOrderId(userId, auctionId);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("orderId", orderId));
    }
}
