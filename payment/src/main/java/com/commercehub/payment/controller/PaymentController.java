package com.commercehub.payment.controller;

import com.commercehub.payment.dto.request.PaymentCancelRequest;
import com.commercehub.payment.dto.request.PaymentCreateRequest;
import com.commercehub.payment.dto.response.PaymentCancelResponse;
import com.commercehub.payment.dto.response.PaymentResponse;
import com.commercehub.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/payments")
    public PaymentResponse createPayment(@RequestBody PaymentCreateRequest request) {
        return paymentService.createPayment(request);
    }

    @GetMapping("/payments/{paymentId}")
    public PaymentResponse getPayment(@PathVariable Long paymentId) {
        return paymentService.getPayment(paymentId);
    }

    @PostMapping("/payments/{paymentId}/cancels")
    public PaymentCancelResponse cancelPayment(
            @PathVariable Long paymentId,
            @RequestBody PaymentCancelRequest request
    ) {
        return paymentService.cancelPayment(paymentId, request);
    }

    @GetMapping("/payments/{paymentId}/cancels")
    public List<PaymentCancelResponse> getPaymentCancels(@PathVariable Long paymentId) {
        return paymentService.getPaymentCancels(paymentId);
    }
}