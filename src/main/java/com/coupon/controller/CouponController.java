package com.coupon.controller;

import com.coupon.dto.ApiResponse;
import com.coupon.dto.CouponResponse;
import com.coupon.dto.CreateCouponRequest;
import com.coupon.service.CouponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/coupons")
@Tag(name = "Coupons", description = "Gestão de cupons de desconto")
public class CouponController {

  private final CouponService couponService;

  public CouponController(CouponService couponService) {
    this.couponService = couponService;
  }

  @PostMapping
  @Operation(summary = "Criar cupom")
  public ResponseEntity<ApiResponse<CouponResponse>> create(
      @Valid @RequestBody CreateCouponRequest request) {
    CouponResponse created = couponService.create(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
  }

  @GetMapping
  @Operation(summary = "Listar cupons ativos")
  public ResponseEntity<ApiResponse<List<CouponResponse>>> list() {
    return ResponseEntity.ok(ApiResponse.ok(couponService.findAll()));
  }

  @GetMapping("/{id}")
  @Operation(summary = "Buscar cupom por ID")
  public ResponseEntity<ApiResponse<CouponResponse>> getById(@PathVariable Long id) {
    return ResponseEntity.ok(ApiResponse.ok(couponService.findById(id)));
  }

  @GetMapping("/code/{code}")
  @Operation(summary = "Buscar cupom por código")
  public ResponseEntity<ApiResponse<CouponResponse>> getByCode(@PathVariable String code) {
    return ResponseEntity.ok(ApiResponse.ok(couponService.findByCode(code)));
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Excluir cupom (soft delete)")
  public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
    couponService.delete(id);
    return ResponseEntity.ok(ApiResponse.okMessage("Coupon deleted successfully"));
  }
}
