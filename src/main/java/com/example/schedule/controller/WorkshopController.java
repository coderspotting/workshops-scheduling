package com.example.schedule.controller;

import ai.timefold.solver.core.api.solver.SolverConfigOverride;
import ai.timefold.solver.core.api.solver.SolverManager;
import ai.timefold.solver.core.config.solver.termination.TerminationConfig;
import com.example.schedule.domain.*;
import com.example.schedule.service.CsvDataService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/schedule")
public class WorkshopController {

    private static final Logger logger = LoggerFactory.getLogger(WorkshopController.class);

    private final SolverManager<WorkshopSchedule, UUID> solverManager;
    private final CsvDataService csvDataService;

    public WorkshopController(SolverManager<WorkshopSchedule, UUID> solverManager, CsvDataService csvDataService) {
        this.solverManager = solverManager;
        this.csvDataService = csvDataService;
    }

    @GetMapping("/solve")
    public String solve() {
        logger.info("Starting the workshop scheduling solver...");

        try {
            // Read data from CSV files
            List<Workshop> workshops = csvDataService.readWorkshops("workshops.csv");
            List<Person> people = csvDataService.readPeople("people.csv");
            List<Unavailability> unavailabilities = csvDataService.readUnavailabilities("unavailabilities.csv");
            Map<String, List<String>> mandatoryInterests = csvDataService.readInterests("interests.csv", "mandatory");
            Map<String, List<String>> optionalInterests = csvDataService.readInterests("interests.csv", "optional");

            // Associate interests and unavailabilities with people and workshops
            workshops.forEach(workshop -> {
                workshop.setMandatoryParticipants(mandatoryInterests.getOrDefault(workshop.getName(), List.of()));
                workshop.setOptionalParticipants(optionalInterests.getOrDefault(workshop.getName(), List.of()));
            });
            people.forEach(person -> person.setUnavailabilities(
                    unavailabilities.stream()
                            .filter(u -> u.personName().equals(person.getName()))
                            .toList()));

            // Create rooms (3 rooms)
            List<Room> rooms = java.util.stream.IntStream.range(1, 4)
                    .mapToObj(i -> new Room("Room " + i))
                    .collect(java.util.stream.Collectors.toList());

            // Generate timeslots, excluding the lunch break
            List<Timeslot> timeslots = generateTimeslots();

            WorkshopSchedule problem = new WorkshopSchedule(people, rooms, timeslots, workshops);

            // Start solving the problem in a separate thread
            UUID problemId = UUID.randomUUID();
            solverManager.solveBuilder()
                    .withConfigOverride(configOverride())
                    .withProblemId(problemId)
                    .withProblem(problem)
                    .withBestSolutionConsumer(this::bestSolutionConsumer)
                    .withFinalBestSolutionConsumer(this::finalBestSolutionConsumer)
                    .withExceptionHandler(this::exceptionHandler)
                    .run();

            return "Solver has been started. The result will be saved to solution.csv when finished.";
        } catch (Exception e) {
            logger.error("An error occurred during solving", e);
            return "An error occurred: " + e.getMessage();
        }
    }

    private List<Timeslot> generateTimeslots() {
        LocalTime start = LocalTime.of(9, 0);
        LocalTime end = LocalTime.of(17, 0);
        LocalTime lunchStart = LocalTime.of(12, 0);
        LocalTime lunchEnd = LocalTime.of(13, 0);

        int minutesIncrement = 30;

        return java.util.stream.IntStream.iterate(0, i -> i + minutesIncrement)
                .limit(480 / minutesIncrement) // 8 hours * 60 minutes / 30 minutes
                .mapToObj(start::plusMinutes)
                .filter(time -> !(time.isAfter(lunchStart.minusMinutes(1)) && time.isBefore(lunchEnd)))
                .filter(time -> !time.isAfter(end))
                .map(time -> new Timeslot("t" + time.format(java.time.format.DateTimeFormatter.ofPattern("HHmm")), time, time.plusMinutes(minutesIncrement)))
                .collect(java.util.stream.Collectors.toList());
    }

    private void bestSolutionConsumer(WorkshopSchedule bestSolution) {
    // This callback is called every time a better solution is found
        logger.info("New best solution found with score: {}", bestSolution.getScore());
        try {
            csvDataService.writeSolution(bestSolution, "solution.csv");
            logger.info("Best solution so far written to solution.csv");
        } catch (Exception e) {
            logger.error("Failed to write solution to CSV", e);
        }
    }

    private void finalBestSolutionConsumer(WorkshopSchedule finalSolution) {
    // This callback is called when the solver terminates
        logger.info("Solver terminated. Final score: {}", finalSolution.getScore());
        try {
            csvDataService.writeSolution(finalSolution, "solution.csv");
            logger.info("Final solution written to solution.csv");
        } catch (Exception e) {
            logger.error("Failed to write solution to CSV", e);
        }
    }

    private void exceptionHandler(UUID id, Throwable throwable) {
    // This callback is called when an exception is thrown during solving
        logger.info("Exception was thrown during solving: {}", throwable.getMessage());
    }

    private SolverConfigOverride<WorkshopSchedule> configOverride() {
        return new SolverConfigOverride<WorkshopSchedule>()
                .withTerminationConfig(
                        new TerminationConfig()
                                .withMinutesSpentLimit(5L)
                );
    }
}