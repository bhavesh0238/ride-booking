package com.bhavesh.Uber.services;


import org.locationtech.jts.geom.Point;

public interface DistanceService {

    double calculateDistance(Point src, Point dest);
    double calculateTimeEstimate(Point src, Point dest);
}