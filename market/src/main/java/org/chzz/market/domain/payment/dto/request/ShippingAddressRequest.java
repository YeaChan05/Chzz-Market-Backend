package org.chzz.market.domain.payment.dto.request;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ShippingAddressRequest(@NotNull @Positive Long addressId,
                                     @Nullable
                                     @Size(max = 255) String memo) {
}
