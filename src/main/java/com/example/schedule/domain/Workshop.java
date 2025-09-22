package com.example.schedule.domain;

import ai.timefold.solver.core.api.domain.entity.PlanningEntity;
import ai.timefold.solver.core.api.domain.lookup.PlanningId;
import ai.timefold.solver.core.api.domain.variable.PlanningVariable;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@PlanningEntity
public class Workshop {
    // Getters and setters
    @PlanningId
    private String id;
    private String name;
    private int durationMinutes;

    @Setter
    @PlanningVariable(valueRangeProviderRefs = "timeslots")
    private Timeslot timeslot;

    @Setter
    @PlanningVariable(valueRangeProviderRefs = "rooms")
    private Room room;

    @Setter
    private List<String> mandatoryParticipants;
    @Setter
    private List<String> optionalParticipants;

    public Workshop() {
    }

    public Workshop(String id, String name, int durationMinutes, List<String> mandatoryParticipants, List<String> optionalParticipants) {
        this.id = id;
        this.name = name;
        this.durationMinutes = durationMinutes;
        this.mandatoryParticipants = mandatoryParticipants;
        this.optionalParticipants = optionalParticipants;
    }

    @Override
    public String toString() {
        return name;
    }
}
