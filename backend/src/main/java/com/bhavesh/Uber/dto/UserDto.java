package com.bhavesh.Uber.dto;

import com.bhavesh.Uber.entities.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDto {
    private Long id;
    private String name;
    private String email;
    private Set<Role> roles;
    private Boolean available;
    private String vehicleId;
    private Double overallRating;
}
