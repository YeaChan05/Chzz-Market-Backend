package org.chzz.market.domain.payment.error;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.chzz.common.error.ErrorCode;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum PaymentErrorCode implements ErrorCode {
    INVALID_METHOD(HttpStatus.BAD_REQUEST, "결제 수단이 옳지 않습니다."),
    ALREADY_EXIST(HttpStatus.INTERNAL_SERVER_ERROR, "이미 존재하는 orderId 입니다."),
    CREATION_FAILURE(HttpStatus.INTERNAL_SERVER_ERROR, "orderId 생성에 실패했습니다. 다시 시도해주세요."),
    DUPLICATED_REQUEST(HttpStatus.CONFLICT, "이미 결제했거나 처리 중인 요청이 있습니다."),
    AMOUNT_MISMATCH(HttpStatus.BAD_REQUEST, "결제 금액이 낙찰 금액과 일치하지 않습니다."),
    APPROVAL_MISMATCH(HttpStatus.CONFLICT, "결제 승인 정보가 요청과 일치하지 않습니다."),
    APPROVAL_PENDING(HttpStatus.SERVICE_UNAVAILABLE, "결제 처리 상태를 확인 중입니다.");

    private final HttpStatus httpStatus;
    private final String message;

    public static class Const {
        public static final String INVALID_METHOD = "INVALID_METHOD";
        public static final String ALREADY_EXIST = "ALREADY_EXIST";
        public static final String CREATION_FAILURE = "CREATION_FAILURE";
        public static final String DUPLICATED_REQUEST = "DUPLICATED_REQUEST";
    }
}
