package com.example.schedule.solver;

import ai.timefold.solver.core.api.score.buildin.hardsoft.HardSoftScore;
import ai.timefold.solver.core.api.score.stream.Constraint;
import ai.timefold.solver.core.api.score.stream.ConstraintFactory;
import ai.timefold.solver.core.api.score.stream.ConstraintProvider;
import ai.timefold.solver.core.api.score.stream.Joiners;
import com.example.schedule.domain.Person;
import com.example.schedule.domain.Unavailability;
import com.example.schedule.domain.Workshop;
import org.jetbrains.annotations.NotNull;

public class WorkshopConstraintProvider implements ConstraintProvider {

    @Override
    public Constraint[] defineConstraints(@NotNull ConstraintFactory constraintFactory) {
        return new Constraint[]{
                // Hard constraints
                roomConflict(constraintFactory),
                participantConflict(constraintFactory),
                unavailabilityConflict(constraintFactory),

                // Soft constraints
                optionalParticipantAttendance(constraintFactory)
        };
    }

    // A hard constraint: No two workshops in the same room at the same time.
    private Constraint roomConflict(ConstraintFactory constraintFactory) {
        return constraintFactory.forEachUniquePair(Workshop.class,
                        Joiners.equal(Workshop::getTimeslot),
                        Joiners.equal(Workshop::getRoom))
                .penalize(HardSoftScore.ONE_HARD)
                .asConstraint("Room conflict");
    }

    // A hard constraint: A person cannot attend two different workshops at the same time.
    private Constraint participantConflict(ConstraintFactory constraintFactory) {
        return constraintFactory.forEach(Workshop.class)
                .join(Workshop.class,
                        Joiners.lessThan(Workshop::getId), // ensures we don't compare a workshop with itself
                        Joiners.equal(Workshop::getTimeslot))
                .filter((workshop1, workshop2) -> {
                    // Check for mandatory participants in common
                    for (String personName : workshop1.getMandatoryParticipants()) {
                        if (workshop2.getMandatoryParticipants().contains(personName)) {
                            return true;
                        }
                    }
                    return false;
                })
                .penalize(HardSoftScore.ONE_HARD)
                .asConstraint("Participant conflict");
    }

    // A hard constraint: A person cannot attend a workshop during their unavailability slot.
    private Constraint unavailabilityConflict(ConstraintFactory constraintFactory) {
        return constraintFactory.forEach(Workshop.class)
                .join(Person.class)
                .filter((workshop, person) -> {
                    if (workshop.getMandatoryParticipants().contains(person.getName())) {
                        for (Unavailability unavailability : person.getUnavailabilities()) {
                            if (unavailability.overlapsWithWorkshop(workshop.getTimeslot().startTime(), workshop.getDurationMinutes())) {
                                return true;
                            }
                        }
                    }
                    return false;
                })
                .penalize(HardSoftScore.ONE_HARD)
                .asConstraint("Unavailability conflict");
    }

    // A soft constraint: Reward optional participants for attending.
    private Constraint optionalParticipantAttendance(ConstraintFactory constraintFactory) {
        return constraintFactory.forEach(Workshop.class)
                .filter(workshop -> workshop.getTimeslot() != null && workshop.getRoom() != null)
                .penalize(HardSoftScore.ofSoft(1),
                        workshop -> workshop.getOptionalParticipants().size())
                .asConstraint("Optional participant attendance");
    }
}
