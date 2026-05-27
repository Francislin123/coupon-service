package com.coupon.service;

import com.coupon.domain.Coupon;
import com.coupon.dto.CouponResponse;
import com.coupon.dto.CreateCouponRequest;
import com.coupon.exception.BusinessException;
import com.coupon.repository.CouponRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CouponService {

  private final CouponRepository couponRepository;

  public CouponService(CouponRepository couponRepository) {
    this.couponRepository = couponRepository;
  }

  @Transactional
  public CouponResponse create(CreateCouponRequest request) {
    Coupon coupon = Coupon.create(
        request.code(),
        request.discountPercent(),
        request.expirationDate()
    );
    if (couponRepository.existsByCode(coupon.getCode())) {
      throw new BusinessException("Coupon code already exists: " + coupon.getCode());
    }
    Coupon saved = couponRepository.save(coupon);
    return CouponResponse.from(saved);
  }

  @Transactional(readOnly = true)
  public CouponResponse findById(Long id) {
    Coupon coupon = couponRepository
        .findById(id)
        .orElseThrow(() -> new BusinessException("Coupon not found: " + id));
    return CouponResponse.from(coupon);
  }

  @Transactional(readOnly = true)
  public CouponResponse findByCode(String code) {
    String sanitized = Coupon.sanitizeCode(code);
    Coupon coupon = couponRepository
        .findByCode(sanitized)
        .orElseThrow(() -> new BusinessException("Coupon not found: " + sanitized));
    return CouponResponse.from(coupon);
  }

  @Transactional(readOnly = true)
  public List<CouponResponse> findAll() {
    return couponRepository.findAll().stream().map(CouponResponse::from).toList();
  }

  @Transactional
  public void delete(Long id) {
    Coupon coupon = couponRepository
        .findById(id)
        .orElseThrow(() -> new BusinessException("Coupon not found: " + id));
    coupon.delete();
    couponRepository.save(coupon);
  }
}
