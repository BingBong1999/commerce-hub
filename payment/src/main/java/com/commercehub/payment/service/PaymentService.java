package com.commercehub.payment.service;

import com.commercehub.payment.domain.Payment;
import com.commercehub.payment.domain.PaymentCancel;
import com.commercehub.payment.dto.request.PaymentCancelRequest;
import com.commercehub.payment.dto.request.PaymentCreateRequest;
import com.commercehub.payment.dto.response.PaymentCancelResponse;
import com.commercehub.payment.dto.response.PaymentResponse;
import com.commercehub.payment.repository.PaymentCancelRepository;
import com.commercehub.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentCancelRepository paymentCancelRepository;

    public PaymentResponse createPayment(PaymentCreateRequest request) {
        Payment payment = Payment.builder()
                .orderId(request.getOrderId())
                .paymentKey(request.getPaymentKey())
                .method(request.getMethod())
                .amount(request.getAmount())
                .build();

        return PaymentResponse.from(paymentRepository.save(payment));
    }

    public PaymentResponse getPayment(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("결제를 찾을 수 없습니다."));

        return PaymentResponse.from(payment);
    }

    public PaymentCancelResponse cancelPayment(Long paymentId, PaymentCancelRequest request) {
        PaymentCancel cancel = PaymentCancel.builder()
                .paymentId(paymentId)
                .cancelAmount(request.getCancelAmount())
                .reason(request.getReason())
                .build();

        return PaymentCancelResponse.from(paymentCancelRepository.save(cancel));
    }

    public List<PaymentCancelResponse> getPaymentCancels(Long paymentId) {
        return paymentCancelRepository.findByPaymentId(paymentId)
                .stream()
                .map(PaymentCancelResponse::from)
                .toList();
    }
}