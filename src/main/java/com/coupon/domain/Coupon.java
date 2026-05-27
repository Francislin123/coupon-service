package com.coupon.domain;

import com.coupon.exception.BusinessException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "coupons")
@SQLRestriction("deleted = false")
public class Coupon {

  private static final int CODE_LENGTH = 6;
  private static final BigDecimal MIN_DISCOUNT = BigDecimal.ZERO;
  private static final BigDecimal MAX_DISCOUNT = new BigDecimal("100");

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true, length = 6)
  private String code;

  @Column(nullable = false)
  private BigDecimal discountPercent;

  @Column(nullable = false)
  private LocalDate expirationDate;

  @Column(nullable = false)
  private boolean deleted = false;

  protected Coupon() {}

  private Coupon(String code, BigDecimal discountPercent, LocalDate expirationDate) {
    this.code = code;
    this.discountPercent = discountPercent;
    this.expirationDate = expirationDate;
  }

  public static Coupon create(String rawCode, BigDecimal discountPercent, LocalDate expirationDate) {
    String code = sanitizeCode(rawCode);
    validateExpirationDate(expirationDate);
    validateDiscountValue(discountPercent);
    return new Coupon(code, discountPercent, expirationDate);
  }

  public void delete() {
    if (this.deleted) {
      throw new BusinessException("Coupon already deleted");
    }
    this.deleted = true;
  }

  public boolean isExpired(LocalDate referenceDate) {
    return expirationDate.isBefore(referenceDate);
  }

  public static String sanitizeCode(String rawCode) {
    if (rawCode == null || rawCode.isBlank()) {
      throw new BusinessException("Coupon code is required");
    }
    String alphanumeric = rawCode.replaceAll("[^a-zA-Z0-9]", "");
    if (alphanumeric.isEmpty()) {
      throw new BusinessException("Coupon code must contain alphanumeric characters");
    }
    if (alphanumeric.length() < CODE_LENGTH) {
      alphanumeric = String.format("%-" + CODE_LENGTH + "s", alphanumeric).replace(' ', '0');
    } else if (alphanumeric.length() > CODE_LENGTH) {
      alphanumeric = alphanumeric.substring(0, CODE_LENGTH);
    }
    return alphanumeric.toUpperCase();
  }

  static void validateExpirationDate(LocalDate expirationDate) {
    if (expirationDate == null) {
      throw new BusinessException("Expiration date is required");
    }
    if (expirationDate.isBefore(LocalDate.now())) {
      throw new BusinessException("Expiration date cannot be in the past");
    }
  }

  static void validateDiscountValue(BigDecimal discountPercent) {
    if (discountPercent == null) {
      throw new BusinessException("Discount value is required");
    }
    if (discountPercent.compareTo(MIN_DISCOUNT) <= 0) {
      throw new BusinessException("Discount must be greater than zero");
    }
    if (discountPercent.compareTo(MAX_DISCOUNT) > 0) {
      throw new BusinessException("Discount cannot exceed 100%");
    }
  }

  public Long getId() {
    return id;
  }

  public String getCode() {
    return code;
  }

  public BigDecimal getDiscountPercent() {
    return discountPercent;
  }

  public LocalDate getExpirationDate() {
    return expirationDate;
  }

  public boolean isDeleted() {
    return deleted;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof Coupon other)) {
      return false;
    }
    return Objects.equals(id, other.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }
}
