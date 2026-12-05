package org.chzz.market.domain.payment.service;

import static org.chzz.market.domain.payment.error.PaymentErrorCode.APPROVAL_MISMATCH;
import static org.chzz.market.domain.payment.error.PaymentErrorCode.APPROVAL_PENDING;
import static org.chzz.market.domain.payment.entity.PaymentApprovalAttempt.CheckoutState.ISSUED;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.chzz.market.domain.order.repository.OrderRepository;
import org.chzz.market.domain.payment.dto.response.ApprovalResponse;
import org.chzz.market.domain.payment.dto.response.TossPaymentResponse;
import org.chzz.market.domain.payment.entity.Payment;
import org.chzz.market.domain.payment.entity.PaymentApprovalAttempt;
import org.chzz.market.domain.payment.entity.Status;
import org.chzz.market.domain.payment.error.PaymentException;
import org.chzz.market.domain.payment.repository.PaymentApprovalAttemptRepository;
import org.chzz.market.domain.payment.repository.PaymentRepository;
import org.chzz.market.domain.auction.repository.AuctionRepository;
import org.chzz.market.domain.user.repository.UserRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "chzz.payment", name = "enabled", havingValue = "true", matchIfMissing = true)
public class PaymentApprovalCompletion {
    private static final Duration APPROVAL_WINDOW_WITH_GRACE = Duration.ofMinutes(15);

    private final PaymentApprovalAttemptRepository attempts;
    private final PaymentRepository payments;
    private final OrderRepository orders;
    private final UserRepository users;
    private final AuctionRepository auctions;
    private final PaymentClient paymentClient;

    @Transactional
    public Optional<ApprovalResponse> complete(String orderNo, Long expectedBuyerId) {
        return attempts.findAuctionId(orderNo)
                .flatMap(auctions::findForPayment)
                .flatMap(auction -> attempts.findForCompletion(orderNo))
                .filter(attempt -> expectedBuyerId == null || attempt.getBuyerId().equals(expectedBuyerId))
                .filter(attempt -> attempt.getCheckoutState() != ISSUED)
                .map(attempt -> attempt.isTerminal() ? attempt.replay() : complete(attempt));
    }

    private ApprovalResponse complete(PaymentApprovalAttempt attempt) {
        TossPaymentResponse remote = paymentClient.findPayment(attempt.getPaymentKey()).orElse(null);
        if (remote != null) verify(attempt, remote);
        if (remote == null || remote.getStatus() == Status.READY || remote.getStatus() == Status.IN_PROGRESS) {
            if (Instant.now().isAfter(attempt.getCreatedAt().plus(APPROVAL_WINDOW_WITH_GRACE))) {
                throw new PaymentException(APPROVAL_PENDING);
            }
            remote = paymentClient.confirmPayment(attempt);
            verify(attempt, remote);
        }

        switch (remote.getStatus()) {
            case DONE -> {
                Payment payment = payments.save(Payment.of(users.getReferenceById(attempt.getBuyerId()), remote,
                        auctions.getReferenceById(attempt.getAuctionId())));
                orders.save(attempt.createOrder(payment));
                return attempt.finish(remote);
            }
            case CANCELED, ABORTED, EXPIRED -> {
                return attempt.finish(remote);
            }
            case PARTIAL_CANCELED -> throw new PaymentException(APPROVAL_PENDING);
            case READY, IN_PROGRESS, WAITING_FOR_DEPOSIT -> { }
        }
        return ApprovalResponse.of(remote);
    }

    private static void verify(PaymentApprovalAttempt attempt, TossPaymentResponse response) {
        if (response.getStatus() == null || !attempt.matches(response)) {
            throw new PaymentException(APPROVAL_MISMATCH);
        }
    }
}
