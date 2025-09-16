package com.bhavesh.Uber.services;

import com.bhavesh.Uber.entities.Ride;

public interface FareCalculationService {
    double calculateFare(Ride ride);
}