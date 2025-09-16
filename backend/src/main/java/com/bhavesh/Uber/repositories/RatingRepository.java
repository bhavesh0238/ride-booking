package com.bhavesh.Uber.repositories;

import com.bhavesh.Uber.entities.Driver;
import com.bhavesh.Uber.entities.Rating;
import com.bhavesh.Uber.entities.Ride;
import com.bhavesh.Uber.entities.Rider;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RatingRepository extends JpaRepository<Rating, Long> {
    List<Rating> findByRider(Rider rider);
    List<Rating> findByDriver(Driver driver);

    Optional<Rating> findByRide(Ride ride);
}