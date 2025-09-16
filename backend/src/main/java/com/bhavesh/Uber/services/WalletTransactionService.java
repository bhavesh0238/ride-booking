package com.bhavesh.Uber.services;

import com.bhavesh.Uber.entities.Ride;
import com.bhavesh.Uber.entities.Wallet;
import com.bhavesh.Uber.entities.WalletTransaction;
import com.bhavesh.Uber.entities.enums.TransactionMethod;
import com.bhavesh.Uber.entities.enums.TransactionType;

public interface WalletTransactionService {

    WalletTransaction createNewWalletTransaction(Wallet wallet, Double transactionAmount, Ride ride,
                                                 TransactionType transactionType,
                                                 TransactionMethod transactionMethod);

}