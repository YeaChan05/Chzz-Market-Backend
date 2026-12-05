package org.chzz.market.domain.payment.service;

import lombok.RequiredArgsConstructor;
import org.chzz.market.domain.payment.dto.request.ApprovalRequest;
import org.chzz.market.domain.payment.dto.response.ApprovalResponse;
import org.chzz.market.domain.payment.error.PaymentErrorCode;
import org.chzz.market.domain.payment.error.PaymentException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "chzz.payment", name = "enabled", havingValue = "true", matchIfMissing = true)
public class PaymentService {
    private final PaymentApprovalReservation reservation;
    private final PaymentApprovalCompletion completion;

    public ApprovalResponse approval(Long userId, ApprovalRequest request) {
        return reservation.reserve(userId, request).orElseGet(() -> {
            try {
                return completion.complete(request.orderId(), userId)
                        .orElseThrow(() -> new PaymentException(PaymentErrorCode.APPROVAL_PENDING));
            } catch (WebClientResponseException | IllegalStateException exception) {
                throw new PaymentException(PaymentErrorCode.APPROVAL_PENDING);
            }
        });
    }

    public String createOrderId(Long userId, Long auctionId) {
        return reservation.issueOrder(userId, auctionId);
    }
}
