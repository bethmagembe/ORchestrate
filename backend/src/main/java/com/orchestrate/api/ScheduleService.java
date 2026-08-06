package com.orchestrate.api;

import java.util.Map;

import com.orchestrate.core.SchedulerEngine;
import org.springframework.stereotype.Service;

@Service
public class ScheduleService {

    private final SchedulerEngine engine = new SchedulerEngine();

    public Map<String, Object> state() {
        return engine.snapshot();
    }

    public Map<String, Object> schedule(ScheduleRequest request) {
        engine.schedule(
            request.caseId(),
            request.roomId(),
            request.startMinute()
        );
        return engine.snapshot();
    }

    public Map<String, Object> unschedule(String caseId) {
        engine.unschedule(caseId);
        return engine.snapshot();
    }

    public Map<String, Object> optimize() {
        engine.optimizeRemaining();
        return engine.snapshot();
    }

    public Map<String, Object> chaos() {
        engine.triggerChaos();
        return engine.snapshot();
    }

    public Map<String, Object> reopen(RoomRequest request) {
        engine.reopenRoom(request.roomId());
        return engine.snapshot();
    }

    public Map<String, Object> reset() {
        engine.reset();
        return engine.snapshot();
    }
}
