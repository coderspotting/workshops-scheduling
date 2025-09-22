package com.example.schedule.domain;

import ai.timefold.solver.core.api.domain.lookup.PlanningId;
import org.jetbrains.annotations.NotNull;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public record Timeslot(@PlanningId String id, LocalTime startTime, LocalTime endTime) {

    // Helper method to check for overlap
    public boolean overlaps(LocalTime otherStart, int otherDurationMinutes) {
        LocalTime otherEnd = otherStart.plusMinutes(otherDurationMinutes);
        return !(this.endTime.isBefore(otherStart) || this.startTime.isAfter(otherEnd));
    }

    @Override
    @NotNull
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        return startTime.format(formatter) + " - " + endTime.format(formatter);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Timeslot timeslot = (Timeslot) o;
        return Objects.equals(id, timeslot.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
