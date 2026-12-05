package org.chzz.market.domain.payment.service;

import static org.chzz.market.domain.auction.error.AuctionErrorCode.AUCTION_NOT_FOUND;
import static org.chzz.market.domain.auction.error.AuctionErrorCode.NOT_WINNER;
import static org.chzz.market.domain.delivery.error.DeliveryErrorCode.ADDRESS_NOT_FOUND;
import static org.chzz.market.domain.payment.entity.PaymentApprovalAttempt.CheckoutState.DONE;
import static org.chzz.market.domain.payment.entity.PaymentApprovalAttempt.CheckoutState.ISSUED;
import static org.chzz.market.domain.payment.entity.PaymentApprovalAttempt.CheckoutState.PROCESSING;
import static org.chzz.market.domain.payment.error.PaymentErrorCode.AMOUNT_MISMATCH;
import static org.chzz.market.domain.payment.error.PaymentErrorCode.APPROVAL_MISMATCH;
import static org.chzz.market.domain.payment.error.PaymentErrorCode.DUPLICATED_REQUEST;

import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.chzz.market.domain.auction.entity.Auction;
import org.chzz.market.domain.auction.error.AuctionException;
import org.chzz.market.domain.auction.repository.AuctionQueryRepository;
import org.chzz.market.domain.auction.repository.AuctionRepository;
import org.chzz.market.domain.delivery.entity.Delivery;
import org.chzz.market.domain.delivery.error.DeliveryException;
import org.chzz.market.domain.delivery.repository.DeliveryRepository;
import org.chzz.market.domain.payment.dto.request.ApprovalRequest;
import org.chzz.market.domain.payment.dto.response.ApprovalResponse;
import org.chzz.market.domain.payment.entity.Payment;
import org.chzz.market.domain.payment.entity.PaymentApprovalAttempt;
import org.chzz.market.domain.payment.error.PaymentException;
import org.chzz.market.domain.payment.repository.PaymentApprovalAttemptRepository;
import org.chzz.market.domain.payment.repository.PaymentRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "chzz.payment", name = "enabled", havingValue = "true", matchIfMissing = true)
public class PaymentApprovalReservation {
    private final AuctionRepository auctionRepository;
    private final AuctionQueryRepository auctionQueryRepository;
    private final DeliveryRepository deliveryRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentApprovalAttemptRepository attemptRepository;
    private final EntityManager entityManager;

    @Transactional
    public String issueOrder(Long userId, Long auctionId) {
        lockWonAuction(userId, auctionId);
        requireNewPayment(userId, auctionId);
        String orderNo = UUID.randomUUID().toString();
        entityManager.persist(new PaymentApprovalAttempt(orderNo, auctionId, userId, winningAmount(auctionId), Instant.now()));
        return orderNo;
    }

    @Transactional
    public Optional<ApprovalResponse> reserve(Long userId, ApprovalRequest request) {
        lockWonAuction(userId, request.auctionId());
        Optional<PaymentApprovalAttempt> registered = attemptRepository.findForCompletion(request.orderId());
        if (registered.isEmpty()) {
            return Optional.of(replayLegacyPayment(userId, request));
        }

        PaymentApprovalAttempt attempt = registered.get();
        if (!attempt.matchesCheckout(userId, request)) {
            throw new PaymentException(APPROVAL_MISMATCH);
        }
        if (attempt.getCheckoutState() != ISSUED) {
            if (!attempt.matchesApproval(request)) throw new PaymentException(APPROVAL_MISMATCH);
            return attempt.isTerminal() ? Optional.of(attempt.replay()) : Optional.empty();
        }

        requireNewPayment(userId, request.auctionId());
        if (!Objects.equals(winningAmount(request.auctionId()), request.amount())) {
            throw new PaymentException(AMOUNT_MISMATCH);
        }
        Delivery delivery = deliveryRepository.findById(request.shippingAddressRequest().addressId())
                .filter(address -> address.isOwner(userId))
                .orElseThrow(() -> new DeliveryException(ADDRESS_NOT_FOUND));
        attempt.reserve(request, delivery, Instant.now());
        return Optional.empty();
    }

    private void lockWonAuction(Long userId, Long auctionId) {
        Auction auction = auctionRepository.findForPayment(auctionId)
                .orElseThrow(() -> new AuctionException(AUCTION_NOT_FOUND));
        auction.validateAuctionEnded();
        if (!auction.isWinner(userId)) throw new AuctionException(NOT_WINNER);
    }

    private Long winningAmount(Long auctionId) {
        return auctionQueryRepository.findWinningBidById(auctionId).map(bid -> bid.winningAmount())
                .filter(amount -> amount > 0)
                .orElseThrow(() -> new PaymentException(AMOUNT_MISMATCH));
    }

    private void requireNewPayment(Long userId, Long auctionId) {
        if (attemptRepository.findByAuctionIdAndCheckoutStateIn(auctionId, List.of(PROCESSING, DONE)).isPresent()
                || paymentRepository.findByPayerIdAndAuctionId(userId, auctionId).stream().anyMatch(Payment::isPaymentDone)) {
            throw new PaymentException(DUPLICATED_REQUEST);
        }
    }

    private ApprovalResponse replayLegacyPayment(Long userId, ApprovalRequest request) {
        return paymentRepository.findByOrderNo(request.orderId())
                .filter(Payment::isPaymentDone)
                .filter(payment -> payment.getPayer().getId().equals(userId))
                .filter(payment -> payment.getAuction().getId().equals(request.auctionId()))
                .filter(payment -> payment.getOrderNo().equals(request.orderId()))
                .filter(payment -> payment.getPaymentKey().equals(request.paymentKey()))
                .filter(payment -> payment.getAmount().equals(request.amount()))
                .map(ApprovalResponse::of)
                .orElseThrow(() -> new PaymentException(APPROVAL_MISMATCH));
    }
}
