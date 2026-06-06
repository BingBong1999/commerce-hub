package com.commercehub.payment.repository;

import com.commercehub.payment.domain.PaymentCancel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentCancelRepository extends JpaRepository<PaymentCancel, Long> {
    List<PaymentCancel> findByPaymentId(Long paymentId);
}