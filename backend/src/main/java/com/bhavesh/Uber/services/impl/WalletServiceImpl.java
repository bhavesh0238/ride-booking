package com.bhavesh.Uber.services.impl;

import com.bhavesh.Uber.entities.*;
import com.bhavesh.Uber.entities.enums.TransactionMethod;
import com.bhavesh.Uber.entities.enums.TransactionType;
import com.bhavesh.Uber.exceptions.ResourceNotFoundException;
import com.bhavesh.Uber.repositories.WalletRepository;
import com.bhavesh.Uber.services.WalletService;
import com.bhavesh.Uber.services.WalletTransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WalletServiceImpl implements WalletService {

    private final WalletRepository walletRepository;
    private final WalletTransactionService walletTransactionService;

    @Override
    @Transactional
    public Wallet addMoneyToWallet(User user, Double amount, Ride ride,
                                   TransactionMethod transactionMethod) {
        Wallet wallet = findByUser(user);
        wallet.setBalance(wallet.getBalance()+amount);

        WalletTransaction walletTransaction = walletTransactionService.createNewWalletTransaction(wallet, amount, ride,
                TransactionType.CREDIT, transactionMethod);

        wallet.getTransactions().add(walletTransaction);

        return walletRepository.save(wallet);
    }

    @Override
    @Transactional
    public Wallet deductMoneyFromWallet(User user, Double amount, Ride ride,
                                        TransactionMethod transactionMethod) {
        Wallet wallet = findByUser(user);
        wallet.setBalance(wallet.getBalance()-amount);

        WalletTransaction walletTransaction = walletTransactionService.createNewWalletTransaction(wallet, amount, ride,
                TransactionType.DEBIT, transactionMethod);

        wallet.getTransactions().add(walletTransaction);

        return walletRepository.save(wallet);
    }

    @Override
    public Wallet findByUser(User user) {
        return walletRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found for user with id: "+user.getId()));
    }

    @Override
    public Wallet createNewWallet(User user) {
        Wallet wallet = Wallet
                .builder()
                .user(user)
                .balance(0.0)
                .build();
        return walletRepository.save(wallet);
    }
}
