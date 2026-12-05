package org.chzz.market.domain.payment.dto.response;

import jakarta.validation.constraints.Email;
import java.time.ZonedDateTime;
import lombok.Builder;
import org.chzz.market.domain.payment.entity.Payment;

@Builder
public record ApprovalResponse(
        String payType,
        Long amount,
        String orderId,
        String orderName,
        @Email
        String customerEmail,
        String customerName,
        String successUrl,
        String failUrl,
        ZonedDateTime createDate,
        String status
) {
    public static ApprovalResponse of(Payment payment) {
        return ApprovalResponse.builder()
                .amount(payment.getAmount())
                .orderId(payment.getOrderNo())
                .orderName(payment.getAuction().getName())
                .status(payment.getStatus().name())
                .build();
    }

    public static ApprovalResponse of(TossPaymentResponse tossPaymentResponse) {
        return ApprovalResponse.builder()
                .payType(tossPaymentResponse.getType())
                .amount(tossPaymentResponse.getTotalAmount())
                .orderId(tossPaymentResponse.getOrderId())
                .orderName(tossPaymentResponse.getOrderName())
                .createDate(tossPaymentResponse.getApprovedAt())
                .status(tossPaymentResponse.getStatus().name())
                .build();
    }
}
