package com.bhavesh.Uber.services;

import com.bhavesh.Uber.dto.DriverDto;
import com.bhavesh.Uber.dto.RideDto;
import com.bhavesh.Uber.dto.RiderDto;
import com.bhavesh.Uber.entities.Driver;
import com.bhavesh.Uber.entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.List;

public interface DriverService {

    RideDto acceptRide(Long rideId);

    RideDto cancelRide(Long rideId);

    RideDto startRide(Long rideId, String otp);

    RideDto endRide(Long rideId);

    RiderDto rateRider(Long rideId, Integer rating);

    Page<RideDto> getAllMyRides(PageRequest pageRequest);

    Driver getCurrentDriver();

    Driver createNewDriver(User user, String vehicleId);
}
