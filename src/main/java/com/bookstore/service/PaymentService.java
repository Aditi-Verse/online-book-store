package com.bookstore.service;

import com.bookstore.dto.request.PaymentRequest;
import com.bookstore.dto.response.PaymentResponse;
import com.bookstore.enums.PaymentStatus;

public interface PaymentService {
    PaymentResponse initiatePayment(Long userId, PaymentRequest paymentRequest);
    PaymentResponse getPaymentDetailsByOrderId(Long orderId);
    PaymentResponse updatePaymentStatus(Long paymentId, PaymentStatus status);
}
