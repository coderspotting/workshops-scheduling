package com.example.schedule.service;

import com.example.schedule.domain.Person;
import com.example.schedule.domain.Unavailability;
import com.example.schedule.domain.Workshop;
import com.example.schedule.domain.WorkshopSchedule;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.FileWriter;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CsvDataService {

    public List<Workshop> readWorkshops(String filename) throws Exception {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new ClassPathResource(filename).getInputStream()))) {
            return reader.lines()
                    .skip(1) // Skip header
                    .map(line -> {
                        String[] parts = line.split(",");
                        return new Workshop(
                                UUID.randomUUID().toString(),
                                parts[0].trim(),
                                Integer.parseInt(parts[1].trim()),
                                List.of(), // Mandatory participants will be added later
                                List.of()  // Optional participants will be added later
                        );
                    })
                    .collect(Collectors.toList());
        }
    }

    public List<Person> readPeople(String filename) throws Exception {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new ClassPathResource(filename).getInputStream()))) {
            return reader.lines()
                    .skip(1) // Skip header
                    .map(line -> new Person(line.trim(), List.of())) // Unavailabilities added later
                    .collect(Collectors.toList());
        }
    }

    public List<Unavailability> readUnavailabilities(String filename) throws Exception {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new ClassPathResource(filename).getInputStream()))) {
            return reader.lines()
                    .skip(1) // Skip header
                    .map(line -> {
                        String[] parts = line.split(",");
                        return new Unavailability(
                                parts[0].trim(),
                                LocalTime.parse(parts[1].trim()),
                                LocalTime.parse(parts[2].trim())
                        );
                    })
                    .collect(Collectors.toList());
        }
    }

    public Map<String, List<String>> readInterests(String filename, String interestType) throws Exception {
        Map<String, List<String>> interests = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new ClassPathResource(filename).getInputStream()))) {
            reader.lines()
                    .skip(1) // Skip header
                    .forEach(line -> {
                        String[] parts = line.split(",");
                        String workshopName = parts[0].trim();
                        String type = parts[1].trim();
                        if (type.equalsIgnoreCase(interestType)) {
                            List<String> people = Arrays.stream(parts[2].trim().split(";"))
                                    .map(String::trim)
                                    .collect(Collectors.toList());
                            interests.put(workshopName, people);
                        }
                    });
        }
        return interests;
    }

    public void writeSolution(WorkshopSchedule solution, String filename) throws Exception {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println("Workshop,Start Time,End Time,Room,Mandatory Participants,Optional Participants,Assigned,Score");
            for (Workshop workshop : solution.getWorkshops()) {
                String mandatory = String.join(";", workshop.getMandatoryParticipants());
                String optional = String.join(";", workshop.getOptionalParticipants());
                writer.printf("%s,%s,%s,%s,%s,%s,%s,%s%n",
                        workshop.getName(),
                        workshop.getTimeslot() != null ? workshop.getTimeslot().startTime() : "N/A",
                        workshop.getTimeslot() != null ? workshop.getTimeslot().endTime() : "N/A",
                        workshop.getRoom() != null ? workshop.getRoom().name() : "N/A",
                        mandatory,
                        optional,
                        (workshop.getTimeslot() != null && workshop.getRoom() != null) ? "Yes" : "No",
                        solution.getScore());
            }
        }
    }
}
