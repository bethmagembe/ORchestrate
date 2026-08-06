package com.orchestrate.api;

import java.util.Map;

import com.orchestrate.core.ScheduleException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ScheduleController {

    private final ScheduleService service;

    public ScheduleController(ScheduleService service) {
        this.service = service;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }

    @GetMapping("/state")
    public Map<String, Object> state() {
        return service.state();
    }

    @PostMapping("/schedule")
    public Map<String, Object> schedule(@RequestBody ScheduleRequest request) {
        return service.schedule(request);
    }

    @PostMapping("/optimize")
    public Map<String, Object> optimize() {
        return service.optimize();
    }

    @PostMapping("/chaos")
    public Map<String, Object> chaos() {
        return service.chaos();
    }

    @PostMapping("/reopen-room")
    public Map<String, Object> reopenRoom(@RequestBody RoomRequest request) {
        return service.reopen(request);
    }

    @PostMapping("/reset")
    public Map<String, Object> reset() {
        return service.reset();
    }

    @DeleteMapping("/schedule")
    public Map<String, Object> unschedule(String caseId) {
        return service.unschedule(caseId);
    }

    @ExceptionHandler(ScheduleException.class)
    public ResponseEntity<Map<String, String>> handleScheduleException(
        ScheduleException exception
    ) {
        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(Map.of("detail", exception.getMessage()));
    }
}
