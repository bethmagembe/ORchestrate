# ORchestrate

**ORchestrate** is an interactive operating-room scheduling simulator built around constraint scheduling, Java/Spring Boot, and a React + TypeScript control room.

The user acts as a hospital operations manager: place cases into operating rooms, react to emergencies and room failures, then compare the human schedule with an automatic greedy optimizer.

> All patients, clinicians, cases, and operational data in this repository are fictional and synthetic.

## What this project demonstrates

- Java 21 and object-oriented domain modeling
- Spring Boot REST API design
- Constraint validation
- Interval-overlap detection
- Priority queues / priority-based scheduling
- Greedy schedule optimization
- Resource-capacity checks
- React + TypeScript
- Native drag-and-drop interactions
- Operational scoring and simulation
- Automated backend tests
- Docker and GitHub Actions CI

## MVP features

- 4 operating rooms with different capabilities
- 10 synthetic surgery cases with:
  - priority
  - surgeon
  - duration
  - required equipment/capability
  - nurse requirements
  - anesthesia requirements
- Drag an unscheduled case onto a room/time cell
- Hard scheduling constraints:
  - no room overlap
  - no surgeon overlap
  - room capability requirements
  - nurse capacity
  - anesthesiologist capacity
  - closed-room handling
  - operating-day bounds
- Automatic greedy scheduler
- "Chaos Mode" events:
  - emergency case arrival
  - operating-room closure
  - surgery overrun
- Schedule scoring:
  - completed/scheduled cases
  - OR utilization
  - delay/overtime penalties
  - unscheduled emergency penalties
  - resource-conflict penalties
- Resettable deterministic demo state

## Architecture

```text
                React + TypeScript
               Operations Control UI
                         |
                       REST
                         |
                   Spring Boot
                         |
              +----------+----------+
              |                     |
        SchedulerEngine         Chaos Engine
              |                     |
              +----------+----------+
                         |
                  In-memory state
                   (MVP / demo)
```

PostgreSQL and persistent simulation histories are intentionally deferred to Phase 2. The point of V1 is the **scheduling problem**, not CRUD.

## Run the backend

Requires Java 21 and Maven.

macOS:

```bash
brew install maven
```

Then:

```bash
cd backend
mvn spring-boot:run
```

Backend:

```text
http://localhost:8080
```

API docs are not included in V1; the main API state endpoint is:

```text
http://localhost:8080/api/state
```

## Run backend tests

```bash
cd backend
mvn test
```

## Run the frontend

Requires Node.js 18+.

```bash
cd frontend
npm install
npm run dev
```

Open:

```text
http://localhost:5173
```

## Demo sequence

1. Drag routine cases onto open OR/time slots.
2. Attempt an invalid drop and watch the backend reject the conflict.
3. Click **Optimize Remaining** to let the greedy scheduler place unscheduled cases.
4. Click **Trigger Chaos**.
5. React to an emergency arrival or room closure.
6. Compare utilization and score before/after.
7. Reset and try to beat the optimizer.

## Core constraint model

A case can be scheduled only if:

```text
room is open
AND room has required capability
AND case fits inside operating day
AND room is not already occupied
AND surgeon is not already operating
AND concurrent nurse usage stays within capacity
AND concurrent anesthesia usage stays within capacity
```

## Greedy optimizer

The current optimizer sorts cases by:

1. Emergency
2. Urgent
3. Routine
4. Elective

Then it attempts the earliest feasible slot across compatible rooms.

This is deliberately understandable rather than mathematically optimal. A later version can compare:

- human scheduling
- greedy scheduling
- backtracking
- branch-and-bound / CP-SAT

## Next milestones

### Phase 2
- PostgreSQL persistence
- saved simulation runs
- surgeon availability windows
- cleaning / turnover time
- ICU-bed constraints
- equipment inventory
- richer emergency events

### Phase 3
- backtracking optimizer
- OR-Tools CP-SAT comparison
- optimizer benchmark dashboard
- schedule replay
- WebSocket event stream
- multiplayer / leaderboard mode

