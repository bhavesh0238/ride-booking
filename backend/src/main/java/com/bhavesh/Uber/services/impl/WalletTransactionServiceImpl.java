package com.bhavesh.Uber.services.impl;

import com.bhavesh.Uber.entities.Ride;
import com.bhavesh.Uber.entities.Wallet;
import com.bhavesh.Uber.entities.WalletTransaction;
import com.bhavesh.Uber.entities.enums.TransactionMethod;
import com.bhavesh.Uber.entities.enums.TransactionType;
import com.bhavesh.Uber.repositories.WalletTransactionRepository;
import com.bhavesh.Uber.services.WalletTransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class WalletTransactionServiceImpl implements WalletTransactionService {

    private final WalletTransactionRepository walletTransactionRepository;

    @Override
    public WalletTransaction createNewWalletTransaction(Wallet wallet, Double transactionAmount, Ride ride,
                                                        TransactionType transactionType,
                                                        TransactionMethod transactionMethod) {

        WalletTransaction walletTransaction = WalletTransaction.builder()
                .transactionId(generateTransactionId())
                .ride(ride)
                .transactionType(transactionType)
                .transactionMethod(transactionMethod)
                .amount(transactionAmount)
                .build();
        return walletTransactionRepository.save(walletTransaction);
    }

    private String generateTransactionId() {
        return "TXN-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + "-" + (int) (Math.random() * 100000);
    }
}