package com.bhavesh.Uber.services;

import com.bhavesh.Uber.entities.Payment;
import com.bhavesh.Uber.entities.Ride;
import com.bhavesh.Uber.entities.User;
import com.bhavesh.Uber.entities.Wallet;
import com.bhavesh.Uber.entities.enums.TransactionMethod;

public interface WalletService {

    Wallet addMoneyToWallet(User user, Double amount, Ride ride,
                            TransactionMethod transactionMethod);

    Wallet deductMoneyFromWallet(User user, Double amount, Ride ride,
                                 TransactionMethod transactionMethod);

    Wallet createNewWallet(User user);

    Wallet findByUser(User user);

}