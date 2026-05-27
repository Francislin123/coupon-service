package com.coupon.service;

import com.coupon.domain.Coupon;
import com.coupon.dto.CreateCouponRequest;
import com.coupon.dto.CouponResponse;
import com.coupon.exception.BusinessException;
import com.coupon.repository.CouponRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CouponServiceTest {

  @Mock
  private CouponRepository couponRepository;

  @InjectMocks
  private CouponService couponService;

  @Test
  void create_persistsWhenCodeIsUnique() {
    CreateCouponRequest request =
        new CreateCouponRequest("PROMO1", new BigDecimal("20"), LocalDate.now().plusDays(7));
    when(couponRepository.existsByCode("PROMO1")).thenReturn(false);
    when(couponRepository.save(any(Coupon.class)))
        .thenAnswer(
            invocation -> {
              Coupon c = invocation.getArgument(0);
              return c;
            });

    CouponResponse response = couponService.create(request);

    assertEquals("PROMO1", response.code());
    verify(couponRepository).save(any(Coupon.class));
  }

  @Test
  void create_rejectsDuplicateCode() {
    CreateCouponRequest request =
        new CreateCouponRequest("DUP001", new BigDecimal("10"), LocalDate.now().plusDays(3));
    when(couponRepository.existsByCode("DUP001")).thenReturn(true);

    assertThrows(BusinessException.class, () -> couponService.create(request));
    verify(couponRepository, never()).save(any());
  }

  @Test
  void findById_notFound() {
    when(couponRepository.findById(99L)).thenReturn(Optional.empty());
    assertThrows(BusinessException.class, () -> couponService.findById(99L));
  }
}
