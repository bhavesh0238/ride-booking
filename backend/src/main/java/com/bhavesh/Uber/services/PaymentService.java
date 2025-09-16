package com.bhavesh.Uber.services;

import com.bhavesh.Uber.entities.Payment;
import com.bhavesh.Uber.entities.Ride;
import com.bhavesh.Uber.entities.enums.PaymentStatus;

public interface PaymentService {

    void processPayment(Ride ride);

    Payment createNewPayment(Ride ride);

}