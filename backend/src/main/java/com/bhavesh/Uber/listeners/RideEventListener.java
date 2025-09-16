package com.bhavesh.Uber.listeners;

import com.bhavesh.Uber.dto.NotificationDto;
import com.bhavesh.Uber.entities.Driver;
import com.bhavesh.Uber.events.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@RequiredArgsConstructor
@Slf4j
public class RideEventListener {

    private final SimpMessagingTemplate messagingTemplate;

    @EventListener
    public void handleRideRequestedEvent(RideRequestedEvent event) {
        for (Driver driver : event.getDrivers()) {
            System.out.println("notification is sent");
            messagingTemplate.convertAndSend("/topic/driver/" + driver.getId(), 
                new NotificationDto("New ride request!", event.getRide()));
        }
    }

    @EventListener
    public void handleRideAcceptedEvent(RideAcceptedEvent event) {
        messagingTemplate.convertAndSend("/topic/rider/" + event.getRide().getRider().getId(),
            new NotificationDto("Ride accepted! OTP: " + event.getRide().getOtp(), event.getRide()));
    }

    @EventListener
    public void handleRideStartedEvent(RideStartedEvent event) {
        messagingTemplate.convertAndSend("/topic/rider/" + event.getRide().getRider().getId(),
            new NotificationDto("Your ride has started!", event.getRide()));
    }

    @EventListener
    public void handleRideEndedEvent(RideEndedEvent event) {
        messagingTemplate.convertAndSend("/topic/rider/" + event.getRide().getRider().getId(),
            new NotificationDto("Your ride has ended!", event.getRide()));
    }

    @EventListener
    public void handleRideCancelledEvent(RideCancelledEvent event) {
        String message = event.getCancelledBy() + " canceled the ride!";
        if("Driver".equals(event.getCancelledBy())) {
            messagingTemplate.convertAndSend("/topic/rider/" + event.getRide().getRider().getId(),
                    new NotificationDto(message, event.getRide()));
        }
        else {
            messagingTemplate.convertAndSend("/topic/driver/" + event.getRide().getDriver().getId(),
                    new NotificationDto(message, event.getRide()));
        }
    }
}
