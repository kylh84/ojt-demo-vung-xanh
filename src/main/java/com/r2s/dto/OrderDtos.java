package com.r2s.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public final class OrderDtos {
    private OrderDtos() {}

    public record CustomerProfileResponse(Long id, String fullName, String maskedPhone) {}

    public record SafeCheckoutRequest(
            @NotNull @Positive Long productId,
            @NotNull @Min(1) @Max(50) Integer quantity,
            @Pattern(regexp = "^[A-Z0-9]{0,20}$") String voucherCode
    ) {}
}
