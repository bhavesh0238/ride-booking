package com.bhavesh.Uber.services;

import com.bhavesh.Uber.entities.Driver;
import com.bhavesh.Uber.entities.Ride;
import com.bhavesh.Uber.entities.Rider;
import com.bhavesh.Uber.entities.enums.RideStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

public interface RideService {
    Ride getRideById(Long rideId);

    Page<Ride> getAllRidesOfRider(Rider rider, PageRequest pageRequest);

    Page<Ride> getAllRidesOfDriver(Driver driver, PageRequest pageRequest);
}
