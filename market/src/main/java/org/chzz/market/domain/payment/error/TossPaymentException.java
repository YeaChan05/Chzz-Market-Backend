package org.chzz.market.domain.payment.error;

import org.chzz.common.error.exception.BusinessException;

public class TossPaymentException extends BusinessException {
    public TossPaymentException(TossPaymentErrorCode errorCode) {
        super(errorCode);
    }
}
