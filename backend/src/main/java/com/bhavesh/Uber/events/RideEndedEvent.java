package com.bhavesh.Uber.events;

import com.bhavesh.Uber.entities.Ride;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class RideEndedEvent extends ApplicationEvent {
    private final Ride ride;

    public RideEndedEvent(Object source, Ride ride) {
        super(source);
        this.ride = ride;
    }
}
