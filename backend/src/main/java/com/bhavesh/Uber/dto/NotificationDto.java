package com.bhavesh.Uber.dto;

import com.bhavesh.Uber.entities.Ride;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class NotificationDto {

    private String message;
    private Ride ride;
}
