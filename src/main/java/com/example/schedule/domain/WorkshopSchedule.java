package com.example.schedule.domain;

import ai.timefold.solver.core.api.domain.solution.PlanningEntityCollectionProperty;
import ai.timefold.solver.core.api.domain.solution.PlanningScore;
import ai.timefold.solver.core.api.domain.solution.PlanningSolution;
import ai.timefold.solver.core.api.domain.solution.ProblemFactCollectionProperty;
import ai.timefold.solver.core.api.domain.solution.cloner.DeepPlanningClone;
import ai.timefold.solver.core.api.domain.valuerange.ValueRangeProvider;
import ai.timefold.solver.core.api.score.buildin.hardsoft.HardSoftScore;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@PlanningSolution
@DeepPlanningClone
@NoArgsConstructor
public class WorkshopSchedule {

    @ProblemFactCollectionProperty
    private List<Person> people;

    @ValueRangeProvider(id = "rooms")
    @ProblemFactCollectionProperty
    private List<Room> rooms;

    @ValueRangeProvider(id = "timeslots")
    @ProblemFactCollectionProperty
    private List<Timeslot> timeslots;

    @PlanningEntityCollectionProperty
    private List<Workshop> workshops;

    @Setter
    @PlanningScore
    private HardSoftScore score;

    public WorkshopSchedule(List<Person> people, List<Room> rooms, List<Timeslot> timeslots, List<Workshop> workshops) {
        this.people = people;
        this.rooms = rooms;
        this.timeslots = timeslots;
        this.workshops = workshops;
    }

}
