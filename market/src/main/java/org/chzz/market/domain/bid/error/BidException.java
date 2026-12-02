package org.chzz.market.domain.bid.error;

import org.chzz.common.error.exception.BusinessException;
import org.chzz.common.error.ErrorCode;

public class BidException extends BusinessException {
    public BidException(ErrorCode errorCode) {
        super(errorCode);
    }
}
