package com.coupon.dto;

import com.coupon.domain.Coupon;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CouponResponse(
    Long id,
    String code,
    BigDecimal discountPercent,
    LocalDate expirationDate,
    boolean expired
) {

  public static CouponResponse from(Coupon coupon) {
    boolean expired = coupon.isExpired(LocalDate.now());
    return new CouponResponse(
        coupon.getId(),
        coupon.getCode(),
        coupon.getDiscountPercent(),
        coupon.getExpirationDate(),
        expired
    );
  }
}
