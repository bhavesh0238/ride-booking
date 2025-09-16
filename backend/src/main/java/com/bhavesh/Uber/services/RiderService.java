package com.bhavesh.Uber.services;

import com.bhavesh.Uber.dto.DriverDto;
import com.bhavesh.Uber.dto.RideDto;
import com.bhavesh.Uber.dto.RideRequestDto;
import com.bhavesh.Uber.dto.RiderDto;
import com.bhavesh.Uber.entities.Rider;
import com.bhavesh.Uber.entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.List;

public interface RiderService {
    RideDto requestRide(RideRequestDto rideRequestDto);
    RideDto cancelRide(Long rideId);
    DriverDto rateDriver(Long rideId, Integer rating);
    Page<RideDto> getAllMyRides(PageRequest pageRequest);
    Rider getCurrentRider();
    Rider createNewRider(User user);
}
