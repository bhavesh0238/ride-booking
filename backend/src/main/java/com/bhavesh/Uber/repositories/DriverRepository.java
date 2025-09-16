package com.bhavesh.Uber.repositories;

import com.bhavesh.Uber.entities.Driver;
import com.bhavesh.Uber.entities.User;
import org.locationtech.jts.geom.Point;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface DriverRepository extends JpaRepository<Driver, Long> {
    @Query(value = "SELECT d.*, " +
            "ST_Distance(d.current_location::geography, CAST(:pickupLocation AS geography)) AS distance " +
            "FROM driver d " +
            "JOIN users u ON d.user_id = u.id " +
            "WHERE u.available = true " +
            "AND ST_DWithin(d.current_location::geography, CAST(:pickupLocation AS geography), 1000) " +
            "ORDER BY distance " +  // Now sorts by meters
            "LIMIT 10",
            nativeQuery = true)
    List<Driver> findTenNearestDrivers(Point pickupLocation);

    @Query(value = "SELECT d.* " +
            "FROM driver d " +
            "JOIN users u ON d.user_id = u.id " +
            "WHERE u.available = true " +
            "AND ST_DWithin(d.current_location::geography, CAST(:pickupLocation AS geography), 1000)",
            nativeQuery = true)
    List<Driver> findAllAvailableDrivers(Point pickupLocation);

    @Query(value = """
        SELECT d.*
        FROM driver d
        JOIN users u ON d.user_id = u.id
        WHERE u.available = true
        AND ST_DWithin(d.current_location::geography, CAST(:pickupLocation AS geography), 1500)
        ORDER BY (u.overall_rating / (1 + ST_Distance(d.current_location::geography, CAST(:pickupLocation AS geography)))) DESC
        LIMIT 10
    """, nativeQuery = true)
    List<Driver> findTopDriversByScore(Point pickupLocation);

    Optional<Driver> findByUser(User user);
}
