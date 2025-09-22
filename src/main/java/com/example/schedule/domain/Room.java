package com.example.schedule.domain;

import ai.timefold.solver.core.api.domain.lookup.PlanningId;

import java.util.Objects;

public record Room(@PlanningId String name) {

    @Override
    public String toString() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Room room = (Room) o;
        return Objects.equals(name, room.name);
    }

}
