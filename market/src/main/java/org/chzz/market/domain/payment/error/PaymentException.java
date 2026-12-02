package org.chzz.market.domain.payment.error;

import org.chzz.common.error.exception.BusinessException;
import org.chzz.common.error.ErrorCode;

public class PaymentException extends BusinessException {

    public PaymentException(ErrorCode errorCode) {
        super(errorCode);
    }
}
