package com.orchestrate.core;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public class SchedulerEngine {

    public static final int DAY_START = 7 * 60;
    public static final int DAY_END = 19 * 60;
    public static final int SLOT = 30;
    public static final int TOTAL_NURSES = 8;
    public static final int TOTAL_ANESTHESIOLOGISTS = 3;

    private final Random random;
    private Map<String, SurgeryCase> cases;
    private Map<String, OperatingRoom> rooms;
    private final Map<String, Assignment> assignments = new LinkedHashMap<>();
    private final Set<String> closedRooms = new HashSet<>();
    private final List<String> events = new ArrayList<>();
    private int emergencyCounter = 900;

    public SchedulerEngine() {
        this(42);
    }

    public SchedulerEngine(long seed) {
        this.random = new Random(seed);
        reset();
    }

    public synchronized void reset() {
        this.cases = new LinkedHashMap<>(DemoData.cases());
        this.rooms = new LinkedHashMap<>(DemoData.rooms());
        assignments.clear();
        closedRooms.clear();
        events.clear();
        events.add("07:00 — Operating day initialized.");
        emergencyCounter = 900;
    }

    public synchronized Assignment schedule(
        String caseId,
        String roomId,
        int startMinute
    ) {
        SurgeryCase surgeryCase = requireCase(caseId);
        OperatingRoom room = requireRoom(roomId);
        int endMinute = startMinute + surgeryCase.durationMinutes();

        validate(surgeryCase, room, startMinute, endMinute, caseId);

        Assignment assignment = new Assignment(
            caseId, roomId, startMinute, endMinute
        );
        assignments.put(caseId, assignment);
        return assignment;
    }

    public synchronized void unschedule(String caseId) {
        assignments.remove(caseId);
    }

    public synchronized List<Assignment> optimizeRemaining() {
        List<SurgeryCase> remaining = cases.values().stream()
            .filter(c -> !assignments.containsKey(c.id()))
            .sorted(
                Comparator
                    .comparingInt((SurgeryCase c) -> c.priority().weight())
                    .reversed()
                    .thenComparingInt(SurgeryCase::durationMinutes)
                    .reversed()
            )
            .toList();

        List<Assignment> created = new ArrayList<>();

        for (SurgeryCase surgeryCase : remaining) {
            Assignment placed = findEarliestFeasible(surgeryCase);
            if (placed != null) {
                created.add(placed);
            }
        }

        return created;
    }

    private Assignment findEarliestFeasible(SurgeryCase surgeryCase) {
        for (int start = DAY_START; start < DAY_END; start += SLOT) {
            for (OperatingRoom room : rooms.values()) {
                try {
                    return schedule(surgeryCase.id(), room.id(), start);
                } catch (ScheduleException ignored) {
                    // Try next feasible room / slot.
                }
            }
        }
        return null;
    }

    public synchronized String triggerChaos() {
        int eventType = random.nextInt(3);

        if (eventType == 0) {
            return addEmergencyCase();
        }

        if (eventType == 1) {
            return closeRandomRoom();
        }

        return extendRandomCase();
    }

    private String addEmergencyCase() {
        String id = "CASE-" + (++emergencyCounter);
        String[] procedures = {
            "Trauma laparotomy",
            "Emergency hemorrhage control",
            "Open fracture stabilization"
        };
        String procedure = procedures[random.nextInt(procedures.length)];
        String capability = random.nextBoolean() ? "TRAUMA" : "GENERAL";

        SurgeryCase emergency = new SurgeryCase(
            id,
            procedure,
            Priority.EMERGENCY,
            "Dr. Emergency",
            120,
            capability,
            3,
            true
        );
        cases.put(id, emergency);

        String message = "🚨 Emergency arrival: " + id + " — " + procedure;
        events.add(message);
        return message;
    }

    private String closeRandomRoom() {
        List<String> openRooms = rooms.keySet().stream()
            .filter(id -> !closedRooms.contains(id))
            .toList();

        if (openRooms.isEmpty()) {
            return addEmergencyCase();
        }

        String roomId = openRooms.get(random.nextInt(openRooms.size()));
        closedRooms.add(roomId);

        List<String> displaced = assignments.values().stream()
            .filter(a -> a.roomId().equals(roomId))
            .map(Assignment::caseId)
            .toList();

        displaced.forEach(assignments::remove);

        String message = "🔧 " + roomId + " closed for equipment failure. "
            + displaced.size() + " scheduled case(s) displaced.";
        events.add(message);
        return message;
    }

    private String extendRandomCase() {
        if (assignments.isEmpty()) {
            return addEmergencyCase();
        }

        List<Assignment> scheduled = new ArrayList<>(assignments.values());
        Assignment selected = scheduled.get(random.nextInt(scheduled.size()));
        SurgeryCase original = cases.get(selected.caseId());

        SurgeryCase extended = new SurgeryCase(
            original.id(),
            original.procedure(),
            original.priority(),
            original.surgeon(),
            original.durationMinutes() + 30,
            original.requiredCapability(),
            original.nursesRequired(),
            original.anesthesiaRequired()
        );
        cases.put(extended.id(), extended);

        assignments.remove(extended.id());

        String message = "⏳ " + extended.id()
            + " is running 30 minutes longer and must be rescheduled.";
        events.add(message);
        return message;
    }

    public synchronized void reopenRoom(String roomId) {
        requireRoom(roomId);
        closedRooms.remove(roomId);
        events.add("✅ " + roomId + " reopened.");
    }

    private void validate(
        SurgeryCase surgeryCase,
        OperatingRoom room,
        int start,
        int end,
        String ignoredCaseId
    ) {
        if (closedRooms.contains(room.id())) {
            throw new ScheduleException(room.name() + " is currently closed.");
        }

        if (!room.capabilities().contains(surgeryCase.requiredCapability())) {
            throw new ScheduleException(
                room.name() + " does not support "
                + surgeryCase.requiredCapability() + " cases."
            );
        }

        if (start < DAY_START || end > DAY_END) {
            throw new ScheduleException(
                "Case must fit inside the 07:00–19:00 operating day."
            );
        }

        if (start % SLOT != 0) {
            throw new ScheduleException("Start time must use a 30-minute slot.");
        }

        for (Assignment existing : assignments.values()) {
            if (existing.caseId().equals(ignoredCaseId)) {
                continue;
            }

            if (!existing.overlaps(start, end)) {
                continue;
            }

            SurgeryCase existingCase = cases.get(existing.caseId());

            if (existing.roomId().equals(room.id())) {
                throw new ScheduleException(
                    room.name() + " is already occupied during this time."
                );
            }

            if (existingCase.surgeon().equals(surgeryCase.surgeon())) {
                throw new ScheduleException(
                    surgeryCase.surgeon()
                    + " is already assigned to another case."
                );
            }
        }

        int concurrentNurses = surgeryCase.nursesRequired();
        int concurrentAnesthesia = surgeryCase.anesthesiaRequired() ? 1 : 0;

        for (Assignment existing : assignments.values()) {
            if (existing.caseId().equals(ignoredCaseId)
                || !existing.overlaps(start, end)) {
                continue;
            }

            SurgeryCase existingCase = cases.get(existing.caseId());
            concurrentNurses += existingCase.nursesRequired();
            if (existingCase.anesthesiaRequired()) {
                concurrentAnesthesia++;
            }
        }

        if (concurrentNurses > TOTAL_NURSES) {
            throw new ScheduleException(
                "Not enough nurses for this concurrent schedule."
            );
        }

        if (concurrentAnesthesia > TOTAL_ANESTHESIOLOGISTS) {
            throw new ScheduleException(
                "Not enough anesthesiologists for this concurrent schedule."
            );
        }
    }

    public synchronized int score() {
        int scheduledScore = assignments.size() * 700;
        int emergencyPenalty = (int) cases.values().stream()
            .filter(c -> c.priority() == Priority.EMERGENCY)
            .filter(c -> !assignments.containsKey(c.id()))
            .count() * 1200;

        double utilization = utilization();
        int utilizationScore = (int) Math.round(utilization * 2500);

        int overtimePenalty = assignments.values().stream()
            .mapToInt(a -> Math.max(0, a.endMinute() - DAY_END))
            .sum() * 3;

        return Math.max(
            0,
            scheduledScore + utilizationScore - emergencyPenalty - overtimePenalty
        );
    }

    public synchronized double utilization() {
        int scheduledMinutes = assignments.values().stream()
            .mapToInt(a -> a.endMinute() - a.startMinute())
            .sum();

        int openRoomCount = rooms.size() - closedRooms.size();
        int availableMinutes = Math.max(
            1,
            openRoomCount * (DAY_END - DAY_START)
        );

        return Math.min(1.0, (double) scheduledMinutes / availableMinutes);
    }

    public synchronized Map<String, Object> snapshot() {
        Map<String, Object> payload = new HashMap<>();
        payload.put("dayStart", DAY_START);
        payload.put("dayEnd", DAY_END);
        payload.put("slotMinutes", SLOT);
        payload.put("totalNurses", TOTAL_NURSES);
        payload.put("totalAnesthesiologists", TOTAL_ANESTHESIOLOGISTS);
        payload.put("cases", new ArrayList<>(cases.values()));
        payload.put("rooms", new ArrayList<>(rooms.values()));
        payload.put("assignments", new ArrayList<>(assignments.values()));
        payload.put("closedRooms", new ArrayList<>(closedRooms));
        payload.put("events", new ArrayList<>(events));
        payload.put("score", score());
        payload.put("utilization", utilization());
        payload.put(
            "scheduledCases",
            assignments.size()
        );
        payload.put(
            "unscheduledCases",
            cases.size() - assignments.size()
        );
        return payload;
    }

    public synchronized Map<String, SurgeryCase> cases() {
        return Map.copyOf(cases);
    }

    public synchronized Map<String, Assignment> assignments() {
        return Map.copyOf(assignments);
    }

    private SurgeryCase requireCase(String caseId) {
        SurgeryCase surgeryCase = cases.get(caseId);
        if (surgeryCase == null) {
            throw new ScheduleException("Unknown case: " + caseId);
        }
        return surgeryCase;
    }

    private OperatingRoom requireRoom(String roomId) {
        OperatingRoom room = rooms.get(roomId);
        if (room == null) {
            throw new ScheduleException("Unknown room: " + roomId);
        }
        return room;
    }
}
