package com.bhavesh.Uber.entities;

import com.bhavesh.Uber.entities.enums.Role;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

//@Entity(name = "users")
//@Getter
//@Setter
//@Builder
//@NoArgsConstructor
//@AllArgsConstructor
//public class User implements UserDetails {
//        @Id
//        @GeneratedValue(strategy = GenerationType.IDENTITY)
//        private Long id;
//
//        private String name;
//
//        @Column(unique = true)
//        private String email;
//        private String password;
//
//        @ElementCollection(fetch = FetchType.EAGER)
//        @Enumerated(EnumType.STRING)
//        private Set<Role> roles;
//
//        private Boolean available;
//        private String vehicleId;
//        private Double overallRating;
//
//        @Override
//        public Collection<? extends GrantedAuthority> getAuthorities() {
//                return roles.stream()
//                        .map(role -> new SimpleGrantedAuthority("ROLE_"+role.name()))
//                        .collect(Collectors.toSet());
//        }
//
//        @Override
//        public String getUsername() {
//                return email;
//        }
//}


@Entity(name = "users")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User implements UserDetails {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        private String name;

        @Column(unique = true)
        private String email;
        private String password;

        @ElementCollection(fetch = FetchType.EAGER)
        @Enumerated(EnumType.STRING)
        private Set<Role> roles;

        private Boolean available;
        private String vehicleId;
        private Double overallRating;

        @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
        @JsonManagedReference
        private Driver driver;

        @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
        @JsonManagedReference
        private Rider rider;

        @Override
        public Collection<? extends GrantedAuthority> getAuthorities() {
                return roles.stream()
                        .map(role -> new SimpleGrantedAuthority("ROLE_" + role.name()))
                        .collect(Collectors.toSet());
        }

        @Override
        public String getUsername() {
                return email;
        }
}