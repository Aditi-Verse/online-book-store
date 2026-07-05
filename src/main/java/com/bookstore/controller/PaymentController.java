package com.bookstore.controller;

import com.bookstore.dto.request.PaymentRequest;
import com.bookstore.dto.response.PaymentResponse;
import com.bookstore.enums.PaymentStatus;
import com.bookstore.service.PaymentService;
import com.bookstore.util.ApiResponse;
import com.bookstore.util.AuthUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
@Tag(name = "Payment Management", description = "Endpoints to initiate and process payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final AuthUtil authUtil;

    @PostMapping
    @Operation(summary = "Initiate mock payment", description = "Simulates payment and updates order status to CONFIRMED. Customer owner only.")
    public ResponseEntity<ApiResponse<PaymentResponse>> initiatePayment(
            @Valid @RequestBody PaymentRequest paymentRequest,
            @RequestHeader(value = AuthUtil.USER_ID_HEADER, required = false) String headerUserId,
            @RequestHeader(value = AuthUtil.USER_ROLE_HEADER, required = false) String headerUserRole) {

        authUtil.validateCustomer(headerUserRole);
        Long userId = authUtil.getRequiredUserId(headerUserId);

        PaymentResponse response = paymentService.initiatePayment(userId, paymentRequest);
        return ResponseEntity.ok(ApiResponse.success("Payment successful", response));
    }

    @GetMapping("/order/{orderId}")
    @Operation(summary = "Get payment details by order ID", description = "Retrieve payment transaction details. Owner customer or Admin only.")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentByOrderId(
            @PathVariable Long orderId,
            @RequestHeader(value = AuthUtil.USER_ID_HEADER, required = false) String headerUserId,
            @RequestHeader(value = AuthUtil.USER_ROLE_HEADER, required = false) String headerUserRole) {

        PaymentResponse response = paymentService.getPaymentDetailsByOrderId(orderId);
        // Owner or admin validation check
        authUtil.validateOwnerOrAdmin(response.getOrderId(), headerUserId, headerUserRole);

        return ResponseEntity.ok(ApiResponse.success("Payment details retrieved", response));
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Update payment status manually", description = "Admin utility to simulate payment state transitions (refunds, corrections). Admin only.")
    public ResponseEntity<ApiResponse<PaymentResponse>> updatePaymentStatus(
            @PathVariable Long id,
            @RequestParam PaymentStatus status,
            @RequestHeader(value = AuthUtil.USER_ROLE_HEADER, required = false) String headerUserRole) {

        authUtil.validateAdmin(headerUserRole);
        PaymentResponse response = paymentService.updatePaymentStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("Payment status updated", response));
    }
}
