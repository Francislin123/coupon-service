package com.coupon.exception;

import com.coupon.dto.ApiResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class GlobalExceptionHandlerTest {

  private GlobalExceptionHandler handler;

  @BeforeEach
  void setUp() {
    handler = new GlobalExceptionHandler();
  }

  @Test
  void handleBusiness_returnsBadRequest() {
    ResponseEntity<ApiResponse<Void>> response =
        handler.handleBusiness(new BusinessException("Invalid coupon"));

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertFalse(response.getBody().success());
    assertEquals("Invalid coupon", response.getBody().message());
  }

  @Test
  void handleValidation_returns422() throws NoSuchMethodException {
    Object target = new Object();
    BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(target, "target");
    bindingResult.addError(new FieldError("target", "code", "required"));
    MethodArgumentNotValidException ex =
        new MethodArgumentNotValidException(null, bindingResult);

    ResponseEntity<ApiResponse<Void>> response = handler.handleValidation(ex);

    assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, response.getStatusCode());
    assertFalse(response.getBody().success());
  }
}
