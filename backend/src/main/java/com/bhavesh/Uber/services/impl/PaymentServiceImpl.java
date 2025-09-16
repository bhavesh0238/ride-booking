package com.bhavesh.Uber.services.impl;

import com.bhavesh.Uber.entities.Payment;
import com.bhavesh.Uber.entities.Ride;
import com.bhavesh.Uber.entities.enums.PaymentStatus;
import com.bhavesh.Uber.exceptions.ResourceNotFoundException;
import com.bhavesh.Uber.repositories.PaymentRepository;
import com.bhavesh.Uber.services.PaymentService;
import com.bhavesh.Uber.strategies.PaymentStrategyManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentStrategyManager paymentStrategyManager;

    @Override
    public void processPayment(Ride ride) {
        Payment payment = paymentRepository.findByRide(ride)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for ride with id: "+ride.getId()));
        paymentStrategyManager.paymentStrategy(ride.getPaymentMethod()).processPayment(payment);
    }

    @Override
    public Payment createNewPayment(Ride ride) {
        Payment payment = Payment.builder()
                .ride(ride)
                .paymentStatus(PaymentStatus.PENDING)
                .build();
        return paymentRepository.save(payment);
    }
}

