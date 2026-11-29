package com.preemptive.dasho.support.time;

public class TimeZoneState {
    public final int offsetMinutes;
    public final boolean daylightSaving;

    public TimeZoneState(int param1, boolean param2) {
        this.offsetMinutes = param1;
        this.daylightSaving = param2;
    }
}
