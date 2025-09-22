package com.example.schedule.domain;

import java.time.LocalTime;

public record Unavailability(String personName, LocalTime startTime, LocalTime endTime) {

    // Helper method to check for overlap with a workshop
    public boolean overlapsWithWorkshop(LocalTime workshopStart, int workshopDuration) {
        LocalTime workshopEnd = workshopStart.plusMinutes(workshopDuration);
        return !(this.endTime.isBefore(workshopStart) || this.startTime.isAfter(workshopEnd));
    }
}
