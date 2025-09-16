package com.bhavesh.Uber.strategies.impl;

import com.bhavesh.Uber.entities.Driver;
import com.bhavesh.Uber.entities.Ride;
import com.bhavesh.Uber.repositories.DriverRepository;
import com.bhavesh.Uber.strategies.DriverMatchingStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
@RequiredArgsConstructor
public class NearestDriverMatchingStrategy implements DriverMatchingStrategy {

    private final DriverRepository driverRepository;

    @Override
    public List<Driver> findMatchingDrivers(Ride ride) {
        return driverRepository.findTenNearestDrivers(ride.getPickupLocation());
    }
}
