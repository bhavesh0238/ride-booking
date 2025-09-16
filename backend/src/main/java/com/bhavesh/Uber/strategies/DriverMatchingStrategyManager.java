package com.bhavesh.Uber.strategies;

import com.bhavesh.Uber.strategies.impl.HybridDriverMatchingStrategy;
import com.bhavesh.Uber.strategies.impl.NearestDriverMatchingStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DriverMatchingStrategyManager {

    private final HybridDriverMatchingStrategy hybridDriverMatchingStrategy;
    private final NearestDriverMatchingStrategy nearestDriverMatchingStrategy;

    public DriverMatchingStrategy driverMatchingStrategy(double riderRating) {
        if(riderRating >= 4.0) {
            return hybridDriverMatchingStrategy;
        } else {
            return nearestDriverMatchingStrategy;
        }
    }
}
