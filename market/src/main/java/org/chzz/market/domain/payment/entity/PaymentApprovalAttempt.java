package org.chzz.market.domain.payment.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.chzz.market.domain.delivery.entity.Delivery;
import org.chzz.market.domain.order.entity.Order;
import org.chzz.market.domain.payment.dto.request.ApprovalRequest;
import org.chzz.market.domain.payment.dto.response.TossPaymentResponse;

@Entity
@Table(name = "payment_approval_attempt")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PaymentApprovalAttempt {
    @Id
    @Column(length = 64)
    private String orderNo;
    private Long auctionId;
    private Long buyerId;
    @Column(length = 200)
    private String paymentKey;
    private Long amount;
    private Instant createdAt;
    private Instant nextCheckAt;
    private String deliveryMemo;
    private String roadAddress;
    private String jibun;
    private String zipcode;
    private String detailAddress;
    private String recipientName;
    private String phoneNumber;

    public PaymentApprovalAttempt(Long buyerId, ApprovalRequest request, Delivery delivery, Instant now) {
        this.orderNo = request.orderId();
        this.auctionId = request.auctionId();
        this.buyerId = buyerId;
        this.paymentKey = request.paymentKey();
        this.amount = request.amount();
        this.createdAt = now;
        this.nextCheckAt = now.plusSeconds(30);
        this.deliveryMemo = request.shippingAddressRequest().memo();
        this.roadAddress = delivery.getRoadAddress();
        this.jibun = delivery.getJibun();
        this.zipcode = delivery.getZipcode();
        this.detailAddress = delivery.getDetailAddress();
        this.recipientName = delivery.getRecipientName();
        this.phoneNumber = delivery.getPhoneNumber();
    }

    public boolean matches(Long buyerId, ApprovalRequest request) {
        return this.buyerId.equals(buyerId) && orderNo.equals(request.orderId())
                && paymentKey.equals(request.paymentKey()) && amount.equals(request.amount());
    }

    public boolean matches(TossPaymentResponse response) {
        return orderNo.equals(response.getOrderId())
                && paymentKey.equals(response.getPaymentKey())
                && amount.equals(response.getTotalAmount())
                && Objects.equals("KRW", response.getCurrency());
    }

    public Order createOrder(Payment payment) {
        return Order.builder()
                .buyerId(buyerId)
                .auction(payment.getAuction())
                .paymentId(payment.getId())
                .orderNo(orderNo)
                .amount(amount)
                .method(payment.getMethod())
                .roadAddress(roadAddress)
                .jibun(jibun)
                .zipcode(zipcode)
                .detailAddress(detailAddress)
                .recipientName(recipientName)
                .phoneNumber(phoneNumber)
                .deliveryMemo(deliveryMemo)
                .build();
    }
}
