package com.bhavesh.Uber.events;

import com.bhavesh.Uber.entities.Ride;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class RideCancelledEvent extends ApplicationEvent {
    private final Ride ride;
    private final String cancelledBy;

    public RideCancelledEvent(Object source, Ride ride, String cancelledBy) {
        super(source);
        this.ride = ride;
        this.cancelledBy = cancelledBy;
    }
}
