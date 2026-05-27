package com.coupon.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateCouponRequest(
    @NotBlank(message = "Code is required")
    @Size(min = 1, max = 32, message = "Code must be between 1 and 32 characters")
    String code,

    @NotNull(message = "Discount is required")
    @DecimalMin(value = "0.01", message = "Discount must be greater than zero")
    @DecimalMax(value = "100.00", message = "Discount cannot exceed 100")
    BigDecimal discountPercent,

    @NotNull(message = "Expiration date is required")
    LocalDate expirationDate
) {}
