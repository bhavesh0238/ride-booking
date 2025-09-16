package com.bhavesh.Uber.repositories;

import com.bhavesh.Uber.entities.Driver;
import com.bhavesh.Uber.entities.Ride;
import com.bhavesh.Uber.entities.Rider;
import org.locationtech.jts.geom.Point;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RideRepository extends JpaRepository<Ride,Long> {
    Page<Ride> findByRider(Rider rider, PageRequest pageRequest);

    Page<Ride> findByDriver(Driver driver, PageRequest pageRequest);

    @Query(value = "SELECT r.* " +
            "FROM ride r " +
            "WHERE r.ride_status = 'PENDING' " +  // Only count active ride requests waiting for a driver
            "AND ST_DWithin(r.pickup_location::geography, CAST(:currentLocation AS geography), 1000)",  // Within 10km
            nativeQuery = true)
    List<Ride> findAllRideRequests(Point currentLocation);

}
