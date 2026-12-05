package org.chzz.market.domain.payment.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.chzz.market.domain.delivery.entity.Delivery;
import org.chzz.market.domain.order.entity.Order;
import org.chzz.market.domain.payment.dto.request.ApprovalRequest;
import org.chzz.market.domain.payment.dto.response.TossPaymentResponse;
import org.chzz.market.domain.payment.dto.response.ApprovalResponse;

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
    @Enumerated(EnumType.STRING)
    @Column(length = 16)
    private CheckoutState checkoutState;
    private Long deliveryId;
    private String responseStatus;
    private String responseType;
    private String responseOrderName;
    private String responseApprovedAt;

    public enum CheckoutState {
        ISSUED, PROCESSING, DONE, FAILED
    }
    private String deliveryMemo;
    private String roadAddress;
    private String jibun;
    private String zipcode;
    private String detailAddress;
    private String recipientName;
    private String phoneNumber;

    public PaymentApprovalAttempt(String orderNo, Long auctionId, Long buyerId, Long amount, Instant now) {
        this.orderNo = orderNo;
        this.auctionId = auctionId;
        this.buyerId = buyerId;
        this.amount = amount;
        this.createdAt = now;
        this.checkoutState = CheckoutState.ISSUED;
    }

    public void reserve(ApprovalRequest request, Delivery delivery, Instant now) {
        this.checkoutState = CheckoutState.PROCESSING;
        this.paymentKey = request.paymentKey();
        this.deliveryId = delivery.getId();
        this.nextCheckAt = now.plusSeconds(30);
        this.createdAt = now;
        this.deliveryMemo = request.shippingAddressRequest().memo();
        this.roadAddress = delivery.getRoadAddress();
        this.jibun = delivery.getJibun();
        this.zipcode = delivery.getZipcode();
        this.detailAddress = delivery.getDetailAddress();
        this.recipientName = delivery.getRecipientName();
        this.phoneNumber = delivery.getPhoneNumber();
    }

    public boolean matchesCheckout(Long buyerId, ApprovalRequest request) {
        return this.buyerId.equals(buyerId) && orderNo.equals(request.orderId())
                && auctionId.equals(request.auctionId()) && amount.equals(request.amount());
    }

    public boolean matchesApproval(ApprovalRequest request) {
        return Objects.equals(paymentKey, request.paymentKey())
                && (deliveryId == null || deliveryId.equals(request.shippingAddressRequest().addressId()))
                && Objects.equals(deliveryMemo, request.shippingAddressRequest().memo());
    }

    public boolean isTerminal() {
        return checkoutState == CheckoutState.DONE || checkoutState == CheckoutState.FAILED;
    }

    public ApprovalResponse finish(TossPaymentResponse response) {
        checkoutState = response.getStatus() == Status.DONE ? CheckoutState.DONE : CheckoutState.FAILED;
        nextCheckAt = null;
        responseStatus = response.getStatus().name();
        responseType = response.getType();
        responseOrderName = response.getOrderName();
        responseApprovedAt = response.getApprovedAt() == null ? null : response.getApprovedAt().toString();
        return replay();
    }

    public ApprovalResponse replay() {
        return ApprovalResponse.builder().orderId(orderNo).amount(amount).status(responseStatus)
                .payType(responseType).orderName(responseOrderName)
                .createDate(responseApprovedAt == null ? null : ZonedDateTime.parse(responseApprovedAt))
                .build();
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
