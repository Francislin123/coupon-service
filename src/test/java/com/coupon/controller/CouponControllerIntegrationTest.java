package com.coupon.controller;

import com.coupon.dto.CreateCouponRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CouponControllerIntegrationTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @Test
  void fullCouponLifecycle() throws Exception {
    CreateCouponRequest request =
        new CreateCouponRequest("x@y#z1", new BigDecimal("25.00"), LocalDate.now().plusDays(15));

    String createResponse =
        mockMvc
            .perform(
                post("/api/v1/coupons")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.code").value("XYZ100"))
            .andReturn()
            .getResponse()
            .getContentAsString();

    Long id =
        objectMapper.readTree(createResponse).path("data").path("id").asLong();

    mockMvc
        .perform(get("/api/v1/coupons/{id}", id))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.discountPercent").value(25.00));

    mockMvc
        .perform(get("/api/v1/coupons"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data", hasSize(1)));

    mockMvc
        .perform(delete("/api/v1/coupons/{id}", id))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.message").value("Coupon deleted successfully"));

    mockMvc.perform(get("/api/v1/coupons/{id}", id)).andExpect(status().isBadRequest());

    mockMvc
        .perform(get("/api/v1/coupons"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data", hasSize(0)));
  }

  @Test
  void create_withInvalidPayloadReturns422() throws Exception {
    String body =
        objectMapper.writeValueAsString(
            new CreateCouponRequest("", BigDecimal.ZERO, null));

    mockMvc
        .perform(post("/api/v1/coupons").contentType(MediaType.APPLICATION_JSON).content(body))
        .andExpect(status().isUnprocessableEntity())
        .andExpect(jsonPath("$.success").value(false));
  }
}
