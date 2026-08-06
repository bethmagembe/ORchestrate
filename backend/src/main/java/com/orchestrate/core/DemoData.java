package com.orchestrate.core;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public final class DemoData {

    private DemoData() {}

    public static Map<String, OperatingRoom> rooms() {
        Map<String, OperatingRoom> rooms = new LinkedHashMap<>();
        rooms.put("OR-1", new OperatingRoom(
            "OR-1", "OR 1", Set.of("GENERAL", "ORTHOPEDIC", "TRAUMA")
        ));
        rooms.put("OR-2", new OperatingRoom(
            "OR-2", "OR 2", Set.of("GENERAL", "CARDIAC")
        ));
        rooms.put("OR-3", new OperatingRoom(
            "OR-3", "OR 3", Set.of("GENERAL", "ORTHOPEDIC", "ROBOTIC")
        ));
        rooms.put("OR-4", new OperatingRoom(
            "OR-4", "OR 4", Set.of("GENERAL", "TRAUMA", "NEURO")
        ));
        return rooms;
    }

    public static Map<String, SurgeryCase> cases() {
        Map<String, SurgeryCase> cases = new LinkedHashMap<>();

        add(cases, new SurgeryCase(
            "CASE-101", "Knee replacement", Priority.ROUTINE,
            "Dr. Patel", 150, "ORTHOPEDIC", 2, true
        ));
        add(cases, new SurgeryCase(
            "CASE-102", "Laparoscopic appendectomy", Priority.URGENT,
            "Dr. Chen", 90, "GENERAL", 2, true
        ));
        add(cases, new SurgeryCase(
            "CASE-103", "CABG", Priority.URGENT,
            "Dr. Okafor", 240, "CARDIAC", 3, true
        ));
        add(cases, new SurgeryCase(
            "CASE-104", "Robotic prostatectomy", Priority.ROUTINE,
            "Dr. Rivera", 180, "ROBOTIC", 2, true
        ));
        add(cases, new SurgeryCase(
            "CASE-105", "Craniotomy", Priority.URGENT,
            "Dr. Mensah", 210, "NEURO", 3, true
        ));
        add(cases, new SurgeryCase(
            "CASE-106", "Hernia repair", Priority.ELECTIVE,
            "Dr. Chen", 90, "GENERAL", 2, true
        ));
        add(cases, new SurgeryCase(
            "CASE-107", "Hip fixation", Priority.ROUTINE,
            "Dr. Patel", 120, "ORTHOPEDIC", 2, true
        ));
        add(cases, new SurgeryCase(
            "CASE-108", "Exploratory laparotomy", Priority.URGENT,
            "Dr. Adebayo", 150, "GENERAL", 3, true
        ));
        add(cases, new SurgeryCase(
            "CASE-109", "Soft tissue debridement", Priority.ROUTINE,
            "Dr. Adebayo", 60, "GENERAL", 1, false
        ));
        add(cases, new SurgeryCase(
            "CASE-110", "Arthroscopy", Priority.ELECTIVE,
            "Dr. Patel", 90, "ORTHOPEDIC", 1, true
        ));

        return cases;
    }

    private static void add(Map<String, SurgeryCase> cases, SurgeryCase surgeryCase) {
        cases.put(surgeryCase.id(), surgeryCase);
    }
}
