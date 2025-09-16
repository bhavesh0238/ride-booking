package com.bhavesh.Uber.strategies.impl;

import com.bhavesh.Uber.entities.Payment;
import com.bhavesh.Uber.entities.User;
import com.bhavesh.Uber.entities.enums.PaymentStatus;
import com.bhavesh.Uber.entities.enums.TransactionMethod;
import com.bhavesh.Uber.repositories.PaymentRepository;
import com.bhavesh.Uber.services.WalletService;
import com.bhavesh.Uber.strategies.PaymentStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;


@Service
@RequiredArgsConstructor
public class CashPaymentStrategy implements PaymentStrategy {

    private final WalletService walletService;
    private final PaymentRepository paymentRepository;

    @Override
    public void processPayment(Payment payment) {
        User user = payment.getRide().getDriver().getUser();
        Double platformCommission = payment.getRide().getFare() * PLATFORM_COMMISSION;
        walletService.deductMoneyFromWallet(user, platformCommission, payment.getRide(), TransactionMethod.RIDE);

        payment.setPaymentStatus(PaymentStatus.CONFIRMED);
        payment.setPaymentTime(LocalDateTime.now());
        paymentRepository.save(payment);
    }
}