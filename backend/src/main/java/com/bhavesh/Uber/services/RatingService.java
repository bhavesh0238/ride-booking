package com.bhavesh.Uber.services;

import com.bhavesh.Uber.dto.DriverDto;
import com.bhavesh.Uber.dto.RiderDto;
import com.bhavesh.Uber.entities.Ride;

public interface RatingService {

    DriverDto rateDriver(Ride ride, Integer rating);
    RiderDto rateRider(Ride ride, Integer rating);

    void createNewRating(Ride ride);
}