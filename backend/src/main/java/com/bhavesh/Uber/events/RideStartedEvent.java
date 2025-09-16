package com.bhavesh.Uber.events;

import com.bhavesh.Uber.entities.Ride;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class RideStartedEvent extends ApplicationEvent {
    private final Ride ride;

    public RideStartedEvent(Object source, Ride ride) {
        super(source);
        this.ride = ride;
    }
}
