package org.chzz.market.domain.auction.error;

import org.chzz.common.error.ErrorCode;
import org.chzz.common.error.exception.BusinessException;

public class AuctionException extends BusinessException {
    public AuctionException(final ErrorCode errorCode) {
        super(errorCode);
    }
}
