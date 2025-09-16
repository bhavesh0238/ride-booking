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
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;


@Service
@RequiredArgsConstructor
public class WalletPaymentStrategy implements PaymentStrategy {

    private final WalletService walletService;
    private final PaymentRepository paymentRepository;

    @Override
    @Transactional
    public void processPayment(Payment payment) {

        User rider = payment.getRide().getRider().getUser();
        walletService.deductMoneyFromWallet(rider, payment.getRide().getFare(), payment.getRide(), TransactionMethod.RIDE);

        User driver = payment.getRide().getDriver().getUser();
        Double driversCut = payment.getRide().getFare() * (1 - PLATFORM_COMMISSION);
        walletService.addMoneyToWallet(driver, driversCut, payment.getRide(), TransactionMethod.RIDE);

        payment.setPaymentStatus(PaymentStatus.CONFIRMED);
        payment.setPaymentTime(LocalDateTime.now());
        paymentRepository.save(payment);
    }
}
