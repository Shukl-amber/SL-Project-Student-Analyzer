package com.courierflow.patterns.abstractfactory;

public interface TrackingProfile {
    String getSpeedDescription();
    int getUpdateIntervalMinutes();
    boolean hasLiveGps();
}
