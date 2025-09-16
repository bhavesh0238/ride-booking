package com.bhavesh.Uber.services.impl;

import com.bhavesh.Uber.entities.Ride;
import com.bhavesh.Uber.repositories.DriverRepository;
import com.bhavesh.Uber.repositories.RideRepository;
import com.bhavesh.Uber.services.DistanceService;
import com.bhavesh.Uber.services.FareCalculationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class FareCalculationServiceImpl implements FareCalculationService {

    private final DistanceService distanceService;
    private final RideRepository rideRepository;
    private final DriverRepository driverRepository;

    // PSO parameters
    private static final int SWARM_SIZE = 30;
    private static final double INERTIA_WEIGHT = 0.7;
    private static final double COGNITIVE_COEFFICIENT = 1.5;
    private static final double SOCIAL_COEFFICIENT = 1.5;
    private static final int MAX_ITERATIONS = 50;

    // Bounds for variable parameters
    private static final double MIN_BASE_FARE = 25.0;
    private static final double MAX_BASE_FARE = 40.0;
    private static final double MIN_PER_KM_RATE = 5.0;
    private static final double MAX_PER_KM_RATE = 15.0;
    private static final double MIN_PER_MINUTE_RATE = 0.5;
    private static final double MAX_PER_MINUTE_RATE = 1.0;

    // Fixed parameters
    private static final double PLATFORM_COMMISSION = 0.20; // 20% commission
    private static final double PEAK_HOUR_MULTIPLIER = 1.5;
    private static final double OFF_PEAK_HOUR_MULTIPLIER = 1.0;
    private static final double MIN_DRIVER_EARNINGS = 25.0;

    @Override
    public double calculateFare(Ride ride) {
        validateRide(ride);

        // Calculate distance and time using service
        double distance = distanceService.calculateDistance(ride.getPickupLocation(), ride.getDropOffLocation());
        double timeEstimate = distanceService.calculateTimeEstimate(ride.getPickupLocation(), ride.getDropOffLocation());

        // Determine if it's peak hour
        boolean isPeakHour = isPeakHour();

        // Calculate demand-supply ratio
        int availableDrivers = driverRepository.findAllAvailableDrivers(ride.getPickupLocation()).size();
        int rideRequests = rideRepository.findAllRideRequests(ride.getPickupLocation()).size();
        double demandSupplyRatio = calculateDemandRatio(rideRequests, availableDrivers);

        // Create RideRequest object with constant parameters
        RideRequest rideRequest = new RideRequest(
                distance,
                timeEstimate,
                isPeakHour,
                demandSupplyRatio
        );

        // Run PSO algorithm to optimize fare parameters
        OptimalFareResult result = runPSO(rideRequest);

        // Return the optimal fare
        return result.getFare();
    }

    private OptimalFareResult runPSO(RideRequest rideRequest) {
        // Initialize particles
        Particle[] swarm = new Particle[SWARM_SIZE];
        for (int i = 0; i < SWARM_SIZE; i++) {
            swarm[i] = new Particle();
            swarm[i].initialize();
            swarm[i].currentFitness = calculateFitness(swarm[i], rideRequest);
            swarm[i].pBestFitness = swarm[i].currentFitness;
        }

        // Initialize global best
        Particle gBest = findGlobalBest(swarm);
        double gBestFitness = gBest.pBestFitness;

        // Main PSO loop
        for (int iteration = 0; iteration < MAX_ITERATIONS; iteration++) {
            for (int i = 0; i < SWARM_SIZE; i++) {
                // Update velocities
                swarm[i].baseFareVelocity = (INERTIA_WEIGHT * swarm[i].baseFareVelocity) +
                        (COGNITIVE_COEFFICIENT * Math.random() * (swarm[i].pBestBaseFare - swarm[i].baseFare)) +
                        (SOCIAL_COEFFICIENT * Math.random() * (gBest.baseFare - swarm[i].baseFare));

                swarm[i].perKmRateVelocity = (INERTIA_WEIGHT * swarm[i].perKmRateVelocity) +
                        (COGNITIVE_COEFFICIENT * Math.random() * (swarm[i].pBestPerKmRate - swarm[i].perKmRate)) +
                        (SOCIAL_COEFFICIENT * Math.random() * (gBest.perKmRate - swarm[i].perKmRate));

                swarm[i].perMinRateVelocity = (INERTIA_WEIGHT * swarm[i].perMinRateVelocity) +
                        (COGNITIVE_COEFFICIENT * Math.random() * (swarm[i].pBestPerMinRate - swarm[i].perMinRate)) +
                        (SOCIAL_COEFFICIENT * Math.random() * (gBest.perMinRate - swarm[i].perMinRate));

                // Update positions
                swarm[i].baseFare += swarm[i].baseFareVelocity;
                swarm[i].perKmRate += swarm[i].perKmRateVelocity;
                swarm[i].perMinRate += swarm[i].perMinRateVelocity;

                // Enforce bounds
                swarm[i].baseFare = clamp(swarm[i].baseFare, MIN_BASE_FARE, MAX_BASE_FARE);
                swarm[i].perKmRate = clamp(swarm[i].perKmRate, MIN_PER_KM_RATE, MAX_PER_KM_RATE);
                swarm[i].perMinRate = clamp(swarm[i].perMinRate, MIN_PER_MINUTE_RATE, MAX_PER_MINUTE_RATE);

                // Evaluate fitness
                swarm[i].currentFitness = calculateFitness(swarm[i], rideRequest);

                // Update personal best
                if (swarm[i].currentFitness > swarm[i].pBestFitness) {
                    swarm[i].pBestFitness = swarm[i].currentFitness;
                    swarm[i].pBestBaseFare = swarm[i].baseFare;
                    swarm[i].pBestPerKmRate = swarm[i].perKmRate;
                    swarm[i].pBestPerMinRate = swarm[i].perMinRate;
                }
            }

            // Update global best
            Particle iterationBest = findGlobalBest(swarm);
            if (iterationBest.pBestFitness > gBestFitness) {
                gBest = iterationBest;
                gBestFitness = gBest.pBestFitness;
            }
        }

        // Calculate optimal fare using global best particle
        double optimalFare = calculateFare(gBest, rideRequest);

        return new OptimalFareResult(
                gBest.baseFare,
                gBest.perKmRate,
                gBest.perMinRate,
                optimalFare
        );
    }

    private double calculateFare(Particle p, RideRequest ride) {
        double timeMultiplier = ride.isPeakHour ? PEAK_HOUR_MULTIPLIER : OFF_PEAK_HOUR_MULTIPLIER;
        double demandMultiplier = 1.0 + 0.5 * (ride.demandSupplyRatio - 1.0);

        // Base fare calculation
        double baseFare = p.baseFare;
        double distanceFare = p.perKmRate * ride.distance;
        double timeFare = p.perMinRate * ride.estimatedTime;

        // Apply multipliers
        double totalFare = (baseFare + distanceFare + timeFare) * timeMultiplier * demandMultiplier;

        return totalFare;
    }

    private double calculateFitness(Particle p, RideRequest ride) {
        // Weights for different objectives
        final double RIDER_SATISFACTION_WEIGHT = 0.4;
        final double DRIVER_SATISFACTION_WEIGHT = 0.4;
        final double PLATFORM_SATISFACTION_WEIGHT = 0.2;
        final double PENALTY_WEIGHT = 10.0; // High to enforce constraints

        double fare = calculateFare(p, ride);
        double driverEarnings = fare * (1 - PLATFORM_COMMISSION);
        double platformRevenue = fare * PLATFORM_COMMISSION;

        // Calculate optimal fare for rider based on distance and time
        // This is a simplified estimation, can be adjusted based on market research
        final double OPTIMAL_FARE_FOR_RIDER =
                (30.0 + (ride.distance * 8.0) + (ride.estimatedTime * 1.0)) *
                        (ride.isPeakHour ? 1.2 : 1.0);

        // Calculate rider satisfaction (higher when fare is closer to optimal)
        double riderSatisfaction = Math.max(0, 1 - Math.abs(fare - OPTIMAL_FARE_FOR_RIDER) / OPTIMAL_FARE_FOR_RIDER);

        // Calculate driver earnings satisfaction
        double driverSatisfaction = Math.min(1.0, driverEarnings / MIN_DRIVER_EARNINGS);

        // Calculate platform revenue satisfaction
        double platformSatisfaction = Math.min(1.0, platformRevenue / (OPTIMAL_FARE_FOR_RIDER * PLATFORM_COMMISSION));

        // Calculate penalties
        double penalties = 0.0;
        if (driverEarnings < MIN_DRIVER_EARNINGS) {
            penalties += (MIN_DRIVER_EARNINGS - driverEarnings) / MIN_DRIVER_EARNINGS;
        }

        // Final fitness calculation
        double fitness = (RIDER_SATISFACTION_WEIGHT * riderSatisfaction) +
                (DRIVER_SATISFACTION_WEIGHT * driverSatisfaction) +
                (PLATFORM_SATISFACTION_WEIGHT * platformSatisfaction) -
                (PENALTY_WEIGHT * penalties);

        return fitness;
    }

    private Particle findGlobalBest(Particle[] swarm) {
        Particle best = swarm[0];
        for (int i = 1; i < swarm.length; i++) {
            if (swarm[i].pBestFitness > best.pBestFitness) {
                best = swarm[i];
            }
        }
        return best;
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private boolean isPeakHour() {
        LocalTime now = LocalTime.now();
        return (now.isAfter(LocalTime.of(7, 0)) && now.isBefore(LocalTime.of(10, 0))) ||
                (now.isAfter(LocalTime.of(17, 0)) && now.isBefore(LocalTime.of(20, 0)));
    }

    private double calculateDemandRatio(int rideRequests, int availableDrivers) {
        if (availableDrivers == 0) return 5.0; // Cap at a reasonable maximum
        return (double) rideRequests / availableDrivers;
    }

    private void validateRide(Ride ride) {
        if (ride.getPickupLocation() == null || ride.getDropOffLocation() == null) {
            throw new IllegalArgumentException("Invalid pickup or dropoff locations");
        }
    }

    private class Particle {
        // Current position (solution)
        double baseFare;
        double perKmRate;
        double perMinRate;

        // Velocity components
        double baseFareVelocity;
        double perKmRateVelocity;
        double perMinRateVelocity;

        // Personal best position
        double pBestBaseFare;
        double pBestPerKmRate;
        double pBestPerMinRate;

        // Fitness values
        double currentFitness;
        double pBestFitness;

        // Initialize with random values within bounds
        public void initialize() {
            // Random initialization within bounds
            baseFare = MIN_BASE_FARE + Math.random() * (MAX_BASE_FARE - MIN_BASE_FARE);
            perKmRate = MIN_PER_KM_RATE + Math.random() * (MAX_PER_KM_RATE - MIN_PER_KM_RATE);
            perMinRate = MIN_PER_MINUTE_RATE + Math.random() * (MAX_PER_MINUTE_RATE - MIN_PER_MINUTE_RATE);

            // Initialize velocities to zero
            baseFareVelocity = 0;
            perKmRateVelocity = 0;
            perMinRateVelocity = 0;

            // Initialize personal best to current position
            pBestBaseFare = baseFare;
            pBestPerKmRate = perKmRate;
            pBestPerMinRate = perMinRate;

            // Initialize fitness values
            currentFitness = Double.NEGATIVE_INFINITY;
            pBestFitness = Double.NEGATIVE_INFINITY;
        }
    }

    // Class to represent a ride request with all constant parameters
    private class RideRequest {
        final double distance;
        final double estimatedTime;
        final boolean isPeakHour;
        final double demandSupplyRatio;

        public RideRequest(double distance, double estimatedTime, boolean isPeakHour, double demandSupplyRatio) {
            this.distance = distance;
            this.estimatedTime = estimatedTime;
            this.isPeakHour = isPeakHour;
            this.demandSupplyRatio = demandSupplyRatio;
        }
    }

    // Class to represent the optimal fare result
    private class OptimalFareResult {
        private final double baseFare;
        private final double perKmRate;
        private final double perMinRate;
        private final double fare;

        public OptimalFareResult(double baseFare, double perKmRate, double perMinRate, double fare) {
            this.baseFare = baseFare;
            this.perKmRate = perKmRate;
            this.perMinRate = perMinRate;
            this.fare = fare;
        }

        public double getBaseFare() {
            return baseFare;
        }

        public double getPerKmRate() {
            return perKmRate;
        }

        public double getPerMinRate() {
            return perMinRate;
        }

        public double getFare() {
            return fare;
        }
    }
}