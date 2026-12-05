package org.chzz.market.domain.payment.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.chzz.market.common.CustomSpringBootTest;
import org.chzz.market.domain.auction.entity.Auction;
import org.chzz.market.domain.auction.entity.AuctionStatus;
import org.chzz.market.domain.auction.entity.Category;
import org.chzz.market.domain.auction.error.AuctionException;
import org.chzz.market.domain.auction.repository.AuctionRepository;
import org.chzz.market.domain.bid.entity.Bid;
import org.chzz.market.domain.bid.repository.BidRepository;
import org.chzz.market.domain.delivery.entity.Delivery;
import org.chzz.market.domain.delivery.error.DeliveryException;
import org.chzz.market.domain.delivery.repository.DeliveryRepository;
import org.chzz.market.domain.order.entity.Order;
import org.chzz.market.domain.order.repository.OrderRepository;
import org.chzz.market.domain.payment.dto.request.ApprovalRequest;
import org.chzz.market.domain.payment.dto.request.ShippingAddressRequest;
import org.chzz.market.domain.payment.dto.response.TossPaymentResponse;
import org.chzz.market.domain.payment.entity.Payment.PaymentMethod;
import org.chzz.market.domain.payment.entity.Status;
import org.chzz.market.domain.payment.error.PaymentException;
import org.chzz.market.domain.payment.repository.PaymentApprovalAttemptRepository;
import org.chzz.market.domain.payment.repository.PaymentRepository;
import org.chzz.market.domain.user.entity.User;
import org.chzz.market.domain.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

@CustomSpringBootTest
@ActiveProfiles("test")
class PaymentServiceTest {
    @Autowired private PaymentService service;
    @Autowired private PaymentApprovalRecovery recovery;
    @Autowired private PaymentApprovalAttemptRepository attempts;
    @Autowired private PaymentRepository payments;
    @Autowired private AuctionRepository auctions;
    @Autowired private BidRepository bids;
    @Autowired private UserRepository users;
    @Autowired private DeliveryRepository deliveries;
    @MockBean private PaymentClient gateway;
    @SpyBean private OrderRepository orders;

    private User buyer;
    private User seller;
    private Auction auction;
    private ApprovalRequest request;

    @BeforeEach
    void setUp() {
        buyer = newUser();
        seller = newUser();
        auction = auctions.save(Auction.builder()
                .seller(seller).name("카메라").description("낙찰 상품").category(Category.ELECTRONICS)
                .winnerId(buyer.getId()).status(AuctionStatus.ENDED).minPrice(1000).build());
        bids.save(Bid.builder().auctionId(auction.getId()).bidderId(buyer.getId())
                .amount(2000L).status(Bid.BidStatus.ACTIVE).build());
        request = new ApprovalRequest(UUID.randomUUID().toString(), UUID.randomUUID().toString(),
                2000L, auction.getId(), new ShippingAddressRequest(newAddress(buyer).getId(), "문 앞"));
    }

    @Test
    void 낙찰자와_금액과_배송지를_승인_전에_검증한다() {
        assertThatThrownBy(() -> service.approval(seller.getId(), request))
                .isInstanceOf(AuctionException.class);
        ApprovalRequest wrongAmount = new ApprovalRequest(request.orderId(), request.paymentKey(),
                1000L, auction.getId(), request.shippingAddressRequest());
        assertThatThrownBy(() -> service.approval(buyer.getId(), wrongAmount))
                .isInstanceOf(PaymentException.class);
        ApprovalRequest wrongAddress = new ApprovalRequest(request.orderId(), request.paymentKey(),
                2000L, auction.getId(), new ShippingAddressRequest(newAddress(seller).getId(), null));
        assertThatThrownBy(() -> service.approval(buyer.getId(), wrongAddress))
                .isInstanceOf(DeliveryException.class);

        verifyNoInteractions(gateway);
        assertThat(attempts.findByAuctionId(auction.getId())).isEmpty();
    }

    @Test
    void 주문_저장이_실패하면_승인된_결제를_복구하고_같은_요청은_중복_승인하지_않는다() {
        TossPaymentResponse approved = new TossPaymentResponse();
        approved.setOrderId(request.orderId());
        approved.setPaymentKey(request.paymentKey());
        approved.setTotalAmount(request.amount());
        approved.setCurrency("KRW");
        approved.setStatus(Status.DONE);
        approved.setMethod(PaymentMethod.CARD);
        when(gateway.findPayment(request.paymentKey())).thenReturn(Optional.empty(), Optional.of(approved));
        when(gateway.confirmPayment(any())).thenReturn(approved);
        doThrow(new DataIntegrityViolationException("order write failed")).when(orders).save(any(Order.class));

        assertThatThrownBy(() -> service.approval(buyer.getId(), request))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThat(payments.findByOrderNo(request.orderId())).isEmpty();
        assertThat(attempts.findById(request.orderId())).isPresent();

        reset(orders);
        attempts.defer(request.orderId(), Instant.EPOCH);
        recovery.reconcile();

        assertThat(service.approval(buyer.getId(), request).status()).isEqualTo(Status.DONE.name());
        assertThat(attempts.findById(request.orderId())).isEmpty();
        assertThat(orders.findAll().stream().filter(order -> order.getOrderNo().equals(request.orderId())))
                .singleElement().satisfies(order -> {
                    assertThat(order.getAmount()).isEqualTo(2000L);
                    assertThat(order.getBuyerId()).isEqualTo(buyer.getId());
                    assertThat(order.getDeliveryMemo()).isEqualTo("문 앞");
                });
        verify(gateway, times(1)).confirmPayment(any());
    }

    private User newUser() {
        String reference = UUID.randomUUID().toString();
        return users.save(User.builder().email(reference + "@example.test")
                .providerId(reference).providerType(User.ProviderType.KAKAO).build());
    }

    private Delivery newAddress(User user) {
        return deliveries.save(Delivery.builder().user(user).recipientName("구매자")
                .phoneNumber("01012345678").roadAddress("테스트로 1").jibun("테스트동 1")
                .detailAddress("101호").zipcode("12345").build());
    }
}
