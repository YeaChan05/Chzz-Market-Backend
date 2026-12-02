package org.chzz.market.domain.image.error.exception;

import org.chzz.common.error.ErrorCode;
import org.chzz.common.error.exception.BusinessException;

public class ImageException extends BusinessException {
    public ImageException(final ErrorCode errorCode) {
        super(errorCode);
    }
}
