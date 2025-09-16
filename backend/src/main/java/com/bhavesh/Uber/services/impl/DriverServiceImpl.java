package com.bhavesh.Uber.services.impl;

import com.bhavesh.Uber.dto.DriverDto;
import com.bhavesh.Uber.dto.PointDto;
import com.bhavesh.Uber.dto.RideDto;
import com.bhavesh.Uber.dto.RiderDto;
import com.bhavesh.Uber.entities.Driver;
import com.bhavesh.Uber.entities.Ride;
import com.bhavesh.Uber.entities.User;
import com.bhavesh.Uber.entities.enums.RideStatus;
import com.bhavesh.Uber.events.RideAcceptedEvent;
import com.bhavesh.Uber.events.RideCancelledEvent;
import com.bhavesh.Uber.events.RideEndedEvent;
import com.bhavesh.Uber.events.RideStartedEvent;
import com.bhavesh.Uber.exceptions.ResourceNotFoundException;
import com.bhavesh.Uber.repositories.DriverRepository;
import com.bhavesh.Uber.repositories.RideRepository;
import com.bhavesh.Uber.repositories.UserRepository;
import com.bhavesh.Uber.services.*;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.modelmapper.ModelMapper;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class DriverServiceImpl implements DriverService {

    private final DriverRepository driverRepository;
    private final RideService rideService;
    private final ModelMapper modelMapper;
    private final PaymentService paymentService;
    private final RatingService ratingService;
    private final RideRepository rideRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public RideDto acceptRide(Long rideId) {
        Ride ride = rideService.getRideById(rideId);

        if (!ride.getRideStatus().equals(RideStatus.PENDING)) {
            throw new RuntimeException("RideRequest cannot be accepted, status is "+ ride.getRideStatus());
        }

        Driver driver = getCurrentDriver();
        ride.setDriver(driver);
        driver.getUser().setAvailable(false);
        userRepository.save(driver.getUser());
        ride.setRideStatus(RideStatus.CONFIRMED);
        ride.setOtp(generateRandomOTP());
        Ride savedRide = rideRepository.save(ride);

        eventPublisher.publishEvent(new RideAcceptedEvent(this, savedRide));
        return modelMapper.map(savedRide, RideDto.class);
    }

    @Override
    public RideDto cancelRide(Long rideId) {
        Ride ride = rideService.getRideById(rideId);

        Driver driver = getCurrentDriver();
        if(!driver.equals(ride.getDriver())) {
            throw new RuntimeException("Driver cannot cancel a ride as he has not accepted it earlier");
        }

        if(!ride.getRideStatus().equals(RideStatus.CONFIRMED)) {
            throw new RuntimeException("Ride cannot be cancelled, invalid status: "+ride.getRideStatus());
        }

        driver.getUser().setAvailable(true);
        userRepository.save(driver.getUser());
        ride.setRideStatus(RideStatus.CANCELLED);
        Ride savedRide = rideRepository.save(ride);

        eventPublisher.publishEvent(new RideCancelledEvent(this, savedRide, "Driver"));
        return modelMapper.map(savedRide, RideDto.class);
    }

    @Override
    public RideDto startRide(Long rideId, String otp) {
        Ride ride = rideService.getRideById(rideId);

        Driver driver = getCurrentDriver();
        if(!driver.equals(ride.getDriver())) {
            throw new RuntimeException("Driver cannot start a ride as he has not accepted it earlier");
        }

        if(!ride.getRideStatus().equals(RideStatus.CONFIRMED)) {
            throw new RuntimeException("Ride status is not CONFIRMED hence cannot be started, status: "+ride.getRideStatus());
        }

        if(!otp.equals(ride.getOtp())) {
            throw new RuntimeException("Otp is not valid, otp: "+otp);
        }

        ride.setStartedAt(LocalDateTime.now());
        ride.setRideStatus(RideStatus.ONGOING);
        Ride savedRide = rideRepository.save(ride);

        eventPublisher.publishEvent(new RideStartedEvent(this, savedRide));

        paymentService.createNewPayment(savedRide);
        ratingService.createNewRating(savedRide);

        return modelMapper.map(savedRide, RideDto.class);
    }

    @Override
    @Transactional
    public RideDto endRide(Long rideId) {
        Ride ride = rideService.getRideById(rideId);

        Driver driver = getCurrentDriver();
        if(!driver.equals(ride.getDriver())) {
            throw new RuntimeException("Driver cannot end a ride as he has not accepted it earlier");
        }

        if(!ride.getRideStatus().equals(RideStatus.ONGOING)) {
            throw new RuntimeException("Ride status is not ONGOING hence cannot be ended, status: "+ride.getRideStatus());
        }

        driver.getUser().setAvailable(true);
        userRepository.save(driver.getUser());
        ride.setEndedAt(LocalDateTime.now());
        ride.setRideStatus(RideStatus.ENDED);
        Ride savedRide = rideRepository.save(ride);

        eventPublisher.publishEvent(new RideEndedEvent(this, savedRide));

        paymentService.processPayment(ride);

        return modelMapper.map(savedRide, RideDto.class);
    }

    @Override
    public RiderDto rateRider(Long rideId, Integer rating) {
        Ride ride = rideService.getRideById(rideId);
        Driver driver = getCurrentDriver();

        if(!driver.equals(ride.getDriver())) {
            throw new RuntimeException("Driver is not the owner of this Ride");
        }

        if(!ride.getRideStatus().equals(RideStatus.ENDED)) {
            throw new RuntimeException("Ride status is not Ended hence cannot start rating, status: "+ride.getRideStatus());
        }

        return ratingService.rateRider(ride, rating);
    }

    @Override
    public Page<RideDto> getAllMyRides(PageRequest pageRequest) {
        Driver currentDriver = getCurrentDriver();
        return rideService.getAllRidesOfDriver(currentDriver, pageRequest).map(
                ride -> modelMapper.map(ride, RideDto.class)
        );
    }

    @Override
    public Driver getCurrentDriver() {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return driverRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not associated with user with " +
                        "id "+user.getId()));
    }

    @Override
    public Driver createNewDriver(User user, String vehicleId) {
        Driver driver = Driver.builder()
                .user(user)
                .rating(0.0)
                .build();
        return driverRepository.save(driver);
    }

    private String generateRandomOTP() {
        Random random = new Random();
        int otpInt = random.nextInt(10000);  //0 to 9999
        return String.format("%04d", otpInt);
    }
}