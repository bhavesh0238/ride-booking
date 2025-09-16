package com.bhavesh.Uber.strategies;

import com.bhavesh.Uber.entities.Driver;
import com.bhavesh.Uber.entities.Ride;

import java.util.List;

public interface DriverMatchingStrategy {
    List<Driver> findMatchingDrivers(Ride ride);
}
