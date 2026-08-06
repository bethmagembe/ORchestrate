package com.orchestrate.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SchedulerEngineTest {

    @Test
    void schedulesCompatibleCase() {
        SchedulerEngine engine = new SchedulerEngine();

        Assignment assignment = engine.schedule(
            "CASE-101",
            "OR-1",
            7 * 60
        );

        assertEquals("CASE-101", assignment.caseId());
        assertEquals("OR-1", assignment.roomId());
    }

    @Test
    void rejectsWrongRoomCapability() {
        SchedulerEngine engine = new SchedulerEngine();

        ScheduleException exception = assertThrows(
            ScheduleException.class,
            () -> engine.schedule("CASE-103", "OR-1", 7 * 60)
        );

        assertTrue(exception.getMessage().contains("does not support"));
    }

    @Test
    void rejectsRoomOverlap() {
        SchedulerEngine engine = new SchedulerEngine();

        engine.schedule("CASE-101", "OR-1", 7 * 60);

        assertThrows(
            ScheduleException.class,
            () -> engine.schedule("CASE-102", "OR-1", 8 * 60)
        );
    }

    @Test
    void rejectsSurgeonOverlapAcrossRooms() {
        SchedulerEngine engine = new SchedulerEngine();

        engine.schedule("CASE-101", "OR-1", 7 * 60);

        assertThrows(
            ScheduleException.class,
            () -> engine.schedule("CASE-107", "OR-3", 8 * 60)
        );
    }

    @Test
    void optimizerSchedulesAtLeastOneCase() {
        SchedulerEngine engine = new SchedulerEngine();

        assertTrue(engine.optimizeRemaining().size() > 0);
        assertTrue(engine.assignments().size() > 0);
    }

    @Test
    void chaosAddsEvent() {
        SchedulerEngine engine = new SchedulerEngine(1);

        int eventsBefore = ((java.util.List<?>) engine.snapshot().get("events")).size();
        engine.triggerChaos();
        int eventsAfter = ((java.util.List<?>) engine.snapshot().get("events")).size();

        assertTrue(eventsAfter > eventsBefore);
    }
}
