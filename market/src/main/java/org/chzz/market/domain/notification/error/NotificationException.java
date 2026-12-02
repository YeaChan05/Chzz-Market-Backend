package org.chzz.market.domain.notification.error;

import org.chzz.common.error.ErrorCode;
import org.chzz.common.error.exception.BusinessException;

public class NotificationException extends BusinessException {
    public NotificationException(ErrorCode errorCode) {
        super(errorCode);
    }
}
