package com.example.schedule.domain;

import ai.timefold.solver.core.api.domain.lookup.PlanningId;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Objects;

@Getter
public class Person {
    @PlanningId
    private final String name;

    @Setter
    private List<Unavailability> unavailabilities;

    public Person(String name, List<Unavailability> unavailabilities) {
        this.name = name;
        this.unavailabilities = unavailabilities;
    }

    @Override
    public String toString() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Person person = (Person) o;
        return Objects.equals(name, person.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}
