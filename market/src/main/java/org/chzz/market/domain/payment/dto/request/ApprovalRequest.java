package org.chzz.market.domain.payment.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.chzz.market.common.validation.annotation.ThousandMultiple;

public record ApprovalRequest(@NotBlank @Pattern(regexp = "[a-zA-Z0-9_=-]{6,64}") String orderId,
                              @NotBlank @Size(max = 200) String paymentKey,
                              @NotNull @Positive
                              @ThousandMultiple
                              @Max(value = 2_000_000, message = "결제금액은 200만원을 넘을 수 없습니다")
                              Long amount,
                              @NotNull @Positive Long auctionId,
                              @NotNull @Valid ShippingAddressRequest shippingAddressRequest) {
}
