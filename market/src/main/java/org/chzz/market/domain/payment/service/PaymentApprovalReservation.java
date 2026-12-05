package org.chzz.market.domain.payment.service;

import static org.chzz.market.domain.auction.error.AuctionErrorCode.AUCTION_NOT_FOUND;
import static org.chzz.market.domain.auction.error.AuctionErrorCode.NOT_WINNER;
import static org.chzz.market.domain.delivery.error.DeliveryErrorCode.ADDRESS_NOT_FOUND;
import static org.chzz.market.domain.payment.error.PaymentErrorCode.AMOUNT_MISMATCH;
import static org.chzz.market.domain.payment.error.PaymentErrorCode.DUPLICATED_REQUEST;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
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

    @Transactional
    public Optional<ApprovalResponse> reserve(Long userId, ApprovalRequest request) {
        Auction auction = auctionRepository.findForPayment(request.auctionId())
                .orElseThrow(() -> new AuctionException(AUCTION_NOT_FOUND));
        auction.validateAuctionEnded();
        if (!auction.isWinner(userId)) {
            throw new AuctionException(NOT_WINNER);
        }

        Optional<Payment> existing = paymentRepository.findByOrderNo(request.orderId());
        if (existing.isPresent()) {
            Payment payment = existing.get();
            if (!payment.getPayer().getId().equals(userId) || !payment.getAuction().getId().equals(auction.getId())
                    || !payment.getOrderNo().equals(request.orderId())
                    || !payment.getPaymentKey().equals(request.paymentKey())
                    || !payment.getAmount().equals(request.amount()) || !payment.isPaymentDone()) {
                throw new PaymentException(DUPLICATED_REQUEST);
            }
            return Optional.of(ApprovalResponse.of(payment));
        }

        Optional<PaymentApprovalAttempt> active = attemptRepository.findByAuctionId(auction.getId());
        if (active.isPresent()) {
            if (!active.get().matches(userId, request)) {
                throw new PaymentException(DUPLICATED_REQUEST);
            }
            return Optional.empty();
        }

        if (paymentRepository.findByPayerIdAndAuctionId(userId, auction.getId()).stream()
                .anyMatch(Payment::isPaymentDone)) {
            throw new PaymentException(DUPLICATED_REQUEST);
        }

        Long winningAmount = auctionQueryRepository.findWinningBidById(auction.getId())
                .map(winningBid -> winningBid.winningAmount())
                .orElse(null);
        if (!Objects.equals(winningAmount, request.amount())) {
            throw new PaymentException(AMOUNT_MISMATCH);
        }

        Delivery delivery = deliveryRepository.findById(request.shippingAddressRequest().addressId())
                .filter(address -> address.isOwner(userId))
                .orElseThrow(() -> new DeliveryException(ADDRESS_NOT_FOUND));
        attemptRepository.save(new PaymentApprovalAttempt(userId, request, delivery, Instant.now()));
        return Optional.empty();
    }
}
