package com.bhavesh.Uber.services.impl;

import com.bhavesh.Uber.dto.DriverDto;
import com.bhavesh.Uber.dto.RideDto;
import com.bhavesh.Uber.dto.RideRequestDto;
import com.bhavesh.Uber.entities.*;
import com.bhavesh.Uber.entities.enums.RideStatus;
import com.bhavesh.Uber.entities.enums.Role;
import com.bhavesh.Uber.events.RideCancelledEvent;
import com.bhavesh.Uber.events.RideRequestedEvent;
import com.bhavesh.Uber.exceptions.ResourceNotFoundException;
import com.bhavesh.Uber.repositories.RideRepository;
import com.bhavesh.Uber.repositories.RiderRepository;
import com.bhavesh.Uber.repositories.UserRepository;
import com.bhavesh.Uber.services.*;
import com.bhavesh.Uber.strategies.DriverMatchingStrategyManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RiderServiceImpl implements RiderService {

    private final ModelMapper modelMapper;
    private final DriverMatchingStrategyManager driverMatchingStrategyManager;
    private final RiderRepository riderRepository;
    private final RideService rideService;
    private final RatingService ratingService;
    private final RideRepository rideRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final FareCalculationService fareCalculationService;

    @Override
    @Transactional
    public RideDto requestRide(RideRequestDto rideRequestDto) {
        Ride ride = modelMapper.map(rideRequestDto, Ride.class);

        Rider rider = getCurrentRider();
        ride.setRider(rider);
        ride.setRideStatus(RideStatus.PENDING);
        Double fare = fareCalculationService.calculateFare(ride);
        ride.setFare(fare);
        if (rider.getUser().getRoles().contains(Role.DRIVER))
        {
            rider.getUser().setAvailable(false);
            userRepository.save(rider.getUser());
        }
        Ride savedRide = rideRepository.save(ride);

        List<Driver> drivers = driverMatchingStrategyManager.driverMatchingStrategy(rider.getRating()).findMatchingDrivers(ride);

        eventPublisher.publishEvent(new RideRequestedEvent(this, savedRide, drivers));
        return modelMapper.map(savedRide, RideDto.class);
    }

    @Override
    public RideDto cancelRide(Long rideId) {
        Ride ride = rideService.getRideById(rideId);

        Rider rider = getCurrentRider();
        if(!rider.equals(ride.getRider())) {
            throw new RuntimeException(("Rider does not own this ride with id: "+rideId));
        }

        if(!ride.getRideStatus().equals(RideStatus.CONFIRMED)) {
            throw new RuntimeException("Ride cannot be cancelled, invalid status: "+ride.getRideStatus());
        }

        if (rider.getUser().getRoles().contains(Role.DRIVER))
        {
            rider.getUser().setAvailable(true);
            userRepository.save(rider.getUser());
        }
        ride.setRideStatus(RideStatus.CANCELLED);
        Ride savedRide = rideRepository.save(ride);

        eventPublisher.publishEvent(new RideCancelledEvent(this, savedRide, "Rider"));
        return modelMapper.map(savedRide, RideDto.class);
    }

    @Override
    public DriverDto rateDriver(Long rideId, Integer rating) {
        Ride ride = rideService.getRideById(rideId);
        Rider rider = getCurrentRider();

        if(!rider.equals(ride.getRider())) {
            throw new RuntimeException("Rider is not the owner of this Ride");
        }

        if(!ride.getRideStatus().equals(RideStatus.ENDED)) {
            throw new RuntimeException("Ride status is not Ended hence cannot start rating, status: "+ride.getRideStatus());
        }

        return ratingService.rateDriver(ride, rating);
    }

    @Override
    public Page<RideDto> getAllMyRides(PageRequest pageRequest) {
        Rider currentRider = getCurrentRider();
        return rideService.getAllRidesOfRider(currentRider, pageRequest).map(
                ride -> modelMapper.map(ride, RideDto.class)
        );
    }

    @Override
    public Rider getCurrentRider() {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return riderRepository.findByUser(user).orElseThrow(() -> new ResourceNotFoundException(
                "Rider not associated with user with id: "+user.getId()));
    }

    @Override
    public Rider createNewRider(User user) {
        Rider rider = Rider
                .builder()
                .user(user)
                .rating(0.0)
                .build();
        return riderRepository.save(rider);
    }
}