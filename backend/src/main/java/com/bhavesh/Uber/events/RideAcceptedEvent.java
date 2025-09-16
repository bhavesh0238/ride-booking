package com.bhavesh.Uber.events;

import com.bhavesh.Uber.entities.Driver;
import com.bhavesh.Uber.entities.Ride;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class RideAcceptedEvent extends ApplicationEvent {
    private final Ride ride;

    public RideAcceptedEvent(Object source, Ride ride) {
        super(source);
        this.ride = ride;
    }
}
