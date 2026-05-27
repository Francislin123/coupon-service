package com.coupon.domain;

import com.coupon.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CouponTest {

  @Test
  void create_sanitizesCodeAndPersistsRules() {
    Coupon coupon =
        Coupon.create("ab@#12", new BigDecimal("15.5"), LocalDate.now().plusDays(10));

    assertEquals("AB1200", coupon.getCode());
    assertEquals(new BigDecimal("15.5"), coupon.getDiscountPercent());
    assertFalse(coupon.isDeleted());
  }

  @ParameterizedTest
  @CsvSource({
    "abc, ABC000",
    "abcdefgh, ABCDEF",
    "12-34-56, 123456"
  })
  void sanitizeCode_normalizesToSixCharacters(String input, String expected) {
    assertEquals(expected, Coupon.sanitizeCode(input));
  }

  @Test
  void create_rejectsPastExpirationDate() {
    BusinessException ex =
        assertThrows(
            BusinessException.class,
            () -> Coupon.create("SAVE10", new BigDecimal("10"), LocalDate.now().minusDays(1)));
    assertEquals("Expiration date cannot be in the past", ex.getMessage());
  }

  @Test
  void create_rejectsZeroDiscount() {
    assertThrows(
        BusinessException.class,
        () -> Coupon.create("SAVE10", BigDecimal.ZERO, LocalDate.now().plusDays(1)));
  }

  @Test
  void create_rejectsDiscountAbove100() {
    assertThrows(
        BusinessException.class,
        () -> Coupon.create("SAVE10", new BigDecimal("101"), LocalDate.now().plusDays(1)));
  }

  @Test
  void delete_marksAsDeleted() {
    Coupon coupon = Coupon.create("DEL001", new BigDecimal("5"), LocalDate.now().plusDays(5));
    coupon.delete();
    assertTrue(coupon.isDeleted());
  }

  @Test
  void delete_twiceThrowsBusinessException() {
    Coupon coupon = Coupon.create("DEL002", new BigDecimal("5"), LocalDate.now().plusDays(5));
    coupon.delete();
    BusinessException ex = assertThrows(BusinessException.class, coupon::delete);
    assertEquals("Coupon already deleted", ex.getMessage());
  }

  @Test
  void isExpired_whenDateBeforeToday() {
    Coupon coupon = Coupon.create("EXP001", new BigDecimal("10"), LocalDate.now().plusDays(30));
    assertFalse(coupon.isExpired(LocalDate.now()));
    assertTrue(coupon.isExpired(LocalDate.now().plusDays(31)));
  }
}
