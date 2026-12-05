package org.chzz.market.domain.payment.repository;

import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.chzz.market.domain.payment.entity.PaymentApprovalAttempt;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

public interface PaymentApprovalAttemptRepository extends JpaRepository<PaymentApprovalAttempt, String> {
    @Query("select attempt.auctionId from PaymentApprovalAttempt attempt where attempt.orderNo = :orderNo")
    Optional<Long> findAuctionId(String orderNo);

    Optional<PaymentApprovalAttempt> findByAuctionIdAndCheckoutStateIn(Long auctionId,
            List<PaymentApprovalAttempt.CheckoutState> states);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select attempt from PaymentApprovalAttempt attempt where attempt.orderNo = :orderNo")
    Optional<PaymentApprovalAttempt> findForCompletion(String orderNo);

    @Query("""
            select attempt.orderNo from PaymentApprovalAttempt attempt
            where attempt.checkoutState = :state
            and attempt.nextCheckAt <= :now
            order by attempt.nextCheckAt
            """)
    List<String> findDueApprovals(PaymentApprovalAttempt.CheckoutState state, Instant now, Pageable pageable);

    @Modifying
    @Transactional
    @Query("update PaymentApprovalAttempt attempt set attempt.nextCheckAt = :nextCheckAt where attempt.orderNo = :orderNo and attempt.nextCheckAt is not null")
    void defer(String orderNo, Instant nextCheckAt);
}
