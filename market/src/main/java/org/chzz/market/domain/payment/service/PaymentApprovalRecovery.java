package org.chzz.market.domain.payment.service;

import static org.chzz.market.domain.payment.entity.PaymentApprovalAttempt.CheckoutState.PROCESSING;

import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.chzz.market.domain.payment.repository.PaymentApprovalAttemptRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "chzz.payment", name = "enabled", havingValue = "true", matchIfMissing = true)
public class PaymentApprovalRecovery {
    private final PaymentApprovalCompletion completion;
    private final PaymentApprovalAttemptRepository attempts;

    @Scheduled(fixedDelay = 30_000, scheduler = "paymentRecoveryScheduler")
    public void reconcile() {
        for (String orderNo : attempts.findDueApprovals(PROCESSING, Instant.now(), PageRequest.of(0, 10))) {
            try {
                completion.complete(orderNo, null);
            } catch (RuntimeException error) {
                log.warn("결제 승인 복구 재시도 예정. 주문번호 {}, 오류 {}", orderNo, error.getClass().getSimpleName());
            }
            attempts.defer(orderNo, Instant.now().plusSeconds(60));
        }
    }
}
