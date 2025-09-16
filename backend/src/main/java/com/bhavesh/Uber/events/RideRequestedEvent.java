package com.bhavesh.Uber.events;

import com.bhavesh.Uber.entities.Driver;
import com.bhavesh.Uber.entities.Ride;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.util.List;

@Getter
public class RideRequestedEvent extends ApplicationEvent {
    private final Ride ride;
    private final List<Driver> drivers;

    public RideRequestedEvent(Object source, Ride ride, List<Driver> drivers) {
        super(source);
        this.ride = ride;
        this.drivers = drivers;
    }
}

