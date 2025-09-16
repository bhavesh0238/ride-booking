package com.bhavesh.Uber.services.impl;

import com.bhavesh.Uber.dto.DriverDto;
import com.bhavesh.Uber.dto.RiderDto;
import com.bhavesh.Uber.entities.*;
import com.bhavesh.Uber.exceptions.ResourceNotFoundException;
import com.bhavesh.Uber.exceptions.RuntimeConflictException;
import com.bhavesh.Uber.repositories.DriverRepository;
import com.bhavesh.Uber.repositories.RatingRepository;
import com.bhavesh.Uber.repositories.RiderRepository;
import com.bhavesh.Uber.repositories.UserRepository;
import com.bhavesh.Uber.services.RatingService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RatingServiceImpl implements RatingService {

    private final RatingRepository ratingRepository;
    private final DriverRepository driverRepository;
    private final RiderRepository riderRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

//    @Override
//    public DriverDto rateDriver(Ride ride, Integer rating) {
//        Driver driver = ride.getDriver();
//        Rating ratingObj = ratingRepository.findByRide(ride)
//                .orElseThrow(() -> new ResourceNotFoundException("Rating not found for ride with id: "+ride.getId()));
//
//        if(ratingObj.getDriverRating() != null)
//            throw new RuntimeConflictException("Driver has already been rated, cannot rate again");
//
//        ratingObj.setDriverRating(rating);
//        ratingRepository.save(ratingObj);
//
//        Double r = driver.getUser().getOverallRating() - driver.getRating();
//        Double newRating = ratingRepository.findByDriver(driver)
//                .stream()
//                .mapToDouble(Rating::getDriverRating)
//                .average().orElse(0.0);
//
//        driver.getUser().setOverallRating(r+newRating);
//        driver.setRating(newRating);
//        Driver savedDriver = driverRepository.save(driver);
//
//        return modelMapper.map(savedDriver, DriverDto.class);
//    }
//
//    @Override
//    public RiderDto rateRider(Ride ride, Integer rating) {
//        Rider rider = ride.getRider();
//        Rating ratingObj = ratingRepository.findByRide(ride)
//                .orElseThrow(() -> new ResourceNotFoundException("Rating not found for ride with id: "+ride.getId()));
//
//        if(ratingObj.getRiderRating() != null)
//            throw new RuntimeConflictException("Rider has already been rated, cannot rate again");
//
//        ratingObj.setRiderRating(rating);
//        ratingRepository.save(ratingObj);
//
//        Double r = rider.getUser().getOverallRating() - rider.getRating();
//        Double newRating = ratingRepository.findByRider(rider)
//                .stream()
//                .mapToDouble(Rating::getRiderRating)
//                .average().orElse(0.0);
//
//        rider.getUser().setOverallRating(r+newRating);
//        rider.setRating(newRating);
//        Rider savedRider = riderRepository.save(rider);
//
//        return modelMapper.map(savedRider, RiderDto.class);
//    }


    @Override
    public DriverDto rateDriver(Ride ride, Integer rating) {
        Driver driver = ride.getDriver();
        Rating ratingObj = ratingRepository.findByRide(ride)
                .orElseThrow(() -> new ResourceNotFoundException("Rating not found for ride with id: "+ride.getId()));

        if(ratingObj.getDriverRating() != null)
            throw new RuntimeConflictException("Driver has already been rated, cannot rate again");

        ratingObj.setDriverRating(rating);
        ratingRepository.save(ratingObj);

        int numberOfRatings = driver.getNumberOfRatings() != null ? driver.getNumberOfRatings() : 0;

        // Calculate new driver rating using the weighted average formula
        double newDriverRating = calculateNewRating(driver.getRating(), rating, numberOfRatings);

        // Update the driver's rating and number of ratings
        driver.setRating(newDriverRating);
        driver.setNumberOfRatings(numberOfRatings + 1);
        driverRepository.save(driver);

        // Update the user's overall rating
        User user = driver.getUser();
        updateUserOverallRating(user);

        return modelMapper.map(driver, DriverDto.class);
    }

    @Override
    public RiderDto rateRider(Ride ride, Integer rating) {
        Rider rider = ride.getRider();
        Rating ratingObj = ratingRepository.findByRide(ride)
                .orElseThrow(() -> new ResourceNotFoundException("Rating not found for ride with id: "+ride.getId()));

        if(ratingObj.getRiderRating() != null)
            throw new RuntimeConflictException("Rider has already been rated, cannot rate again");

        ratingObj.setRiderRating(rating);
        ratingRepository.save(ratingObj);

        int numberOfRatings = rider.getNumberOfRatings() != null ? rider.getNumberOfRatings() : 0;

        // Calculate new rider rating using the weighted average formula
        double newRiderRating = calculateNewRating(rider.getRating(), rating, numberOfRatings);

        // Update the rider's rating and number of ratings
        rider.setRating(newRiderRating);
        rider.setNumberOfRatings(numberOfRatings + 1);
        riderRepository.save(rider);

        // Update the user's overall rating
        User user = rider.getUser();
        updateUserOverallRating(user);

        return modelMapper.map(rider, RiderDto.class);
    }

    private double calculateNewRating(Double currentRating, Integer newRating, int numberOfRatings) {
        if (currentRating == null) {
            return newRating; // If no previous ratings, use the new rating as the initial rating
        }
        // Weighted average formula
        return (currentRating * numberOfRatings + newRating) / (numberOfRatings + 1);
    }

    private void updateUserOverallRating(User user) {
        Double driverRating = user.getDriver() != null ? user.getDriver().getRating() : null;
        int driverRatingCount = user.getDriver() != null ? user.getDriver().getNumberOfRatings() : 0;

        Double riderRating = user.getRider() != null ? user.getRider().getRating() : null;
        int riderRatingCount = user.getRider() != null ? user.getRider().getNumberOfRatings() : 0;

        double sum = 0.0;
        int totalRatings = 0;

        if (driverRating != null) {
            sum += driverRating * driverRatingCount; // Weighted sum for driver ratings
            totalRatings += driverRatingCount;
        }
        if (riderRating != null) {
            sum += riderRating * riderRatingCount; // Weighted sum for rider ratings
            totalRatings += riderRatingCount;
        }

        Double overallRating = totalRatings > 0 ? sum / totalRatings : null;
        user.setOverallRating(overallRating);
        userRepository.save(user);
    }

    @Override
    public void createNewRating(Ride ride) {
        Rating rating = Rating.builder()
                .rider(ride.getRider())
                .driver(ride.getDriver())
                .ride(ride)
                .build();
        ratingRepository.save(rating);
    }
}
