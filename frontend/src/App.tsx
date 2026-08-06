import { useEffect, useMemo, useState } from "react";
import {
  chaos,
  getState,
  optimize,
  reopenRoom,
  reset,
  scheduleCase,
  unscheduleCase,
} from "./api";
import type {
  Assignment,
  OperatingRoom,
  Priority,
  ScheduleState,
  SurgeryCase,
} from "./types";

const PRIORITY_ORDER: Record<Priority, number> = {
  EMERGENCY: 4,
  URGENT: 3,
  ROUTINE: 2,
  ELECTIVE: 1,
};

const PRIORITY_ICONS: Record<Priority, string> = {
  EMERGENCY: "🚨",
  URGENT: "⚠️",
  ROUTINE: "🩺",
  ELECTIVE: "📋",
};

function formatTime(minutes: number) {
  const hours = Math.floor(minutes / 60);
  const mins = minutes % 60;
  const suffix = hours >= 12 ? "PM" : "AM";
  const displayHour = hours % 12 || 12;
  return `${displayHour}:${String(mins).padStart(2, "0")} ${suffix}`;
}

function durationLabel(minutes: number) {
  const hours = Math.floor(minutes / 60);
  const mins = minutes % 60;
  if (!hours) return `${mins}m`;
  if (!mins) return `${hours}h`;
  return `${hours}h ${mins}m`;
}

function App() {
  const [state, setState] = useState<ScheduleState | null>(null);
  const [error, setError] = useState("");
  const [lastEvent, setLastEvent] = useState("");
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    getState().then(setState).catch((err) => setError(String(err)));
  }, []);

  const assignmentsByCase = useMemo(() => {
    if (!state) return new Map<string, Assignment>();
    return new Map(state.assignments.map((item) => [item.caseId, item]));
  }, [state]);

  const casesById = useMemo(() => {
    if (!state) return new Map<string, SurgeryCase>();
    return new Map(state.cases.map((item) => [item.id, item]));
  }, [state]);

  const unscheduled = useMemo(() => {
    if (!state) return [];
    return [...state.cases]
      .filter((item) => !assignmentsByCase.has(item.id))
      .sort(
        (a, b) =>
          PRIORITY_ORDER[b.priority] - PRIORITY_ORDER[a.priority]
          || b.durationMinutes - a.durationMinutes,
      );
  }, [state, assignmentsByCase]);

  async function runAction(action: () => Promise<ScheduleState>) {
    setBusy(true);
    setError("");
    try {
      setState(await action());
    } catch (err) {
      setError(err instanceof Error ? err.message : "Action failed.");
    } finally {
      setBusy(false);
    }
  }

  async function handleDrop(
    event: React.DragEvent,
    roomId: string,
    startMinute: number,
  ) {
    event.preventDefault();
    const caseId = event.dataTransfer.getData("text/case-id");
    if (!caseId) return;

    await runAction(() => scheduleCase(caseId, roomId, startMinute));
  }

  async function handleChaos() {
    if (!state) return;
    const eventCount = state.events.length;
    await runAction(async () => {
      const next = await chaos();
      setLastEvent(next.events[eventCount] ?? next.events.at(-1) ?? "");
      return next;
    });
  }

  if (!state) {
    return <main className="loading">Loading ORchestrate…</main>;
  }

  const slots: number[] = [];
  for (
    let minute = state.dayStart;
    minute < state.dayEnd;
    minute += 60
  ) {
    slots.push(minute);
  }

  return (
    <main className="app">
      <header className="topbar">
        <div>
          <p className="eyebrow">HOSPITAL OPERATIONS SIMULATOR</p>
          <h1><span>OR</span>chestrate</h1>
          <p className="subtitle">
            Schedule the surgical day. Protect emergency capacity. Survive chaos.
          </p>
        </div>

        <div className="score-card">
          <small>Operations score</small>
          <strong>{state.score.toLocaleString()}</strong>
          <span>{Math.round(state.utilization * 100)}% OR utilization</span>
        </div>
      </header>

      <section className="metrics">
        <Metric label="Scheduled" value={`${state.scheduledCases}`} />
        <Metric label="Unscheduled" value={`${state.unscheduledCases}`} />
        <Metric label="Open ORs" value={`${state.rooms.length - state.closedRooms.length}/${state.rooms.length}`} />
        <Metric label="Nurses available" value={`${state.totalNurses}`} />
        <Metric label="Anesthesiologists" value={`${state.totalAnesthesiologists}`} />
      </section>

      <section className="action-strip">
        <button
          className="primary"
          disabled={busy}
          onClick={() => runAction(optimize)}
        >
          ⚙️ Optimize Remaining
        </button>
        <button
          className="chaos"
          disabled={busy}
          onClick={handleChaos}
        >
          🔥 Trigger Chaos
        </button>
        <button
          className="secondary"
          disabled={busy}
          onClick={() => runAction(reset)}
        >
          ↻ Reset Day
        </button>

        <div className="mission">
          <strong>MISSION</strong>
          Keep emergency cases moving while maximizing OR utilization.
        </div>
      </section>

      {error && <div className="error-banner">❌ {error}</div>}
      {lastEvent && <div className="event-banner">{lastEvent}</div>}

      <section className="workspace">
        <aside className="case-queue">
          <div className="section-title">
            <div>
              <p className="eyebrow">CASE QUEUE</p>
              <h2>Unscheduled</h2>
            </div>
            <span>{unscheduled.length}</span>
          </div>

          <div className="case-list">
            {unscheduled.map((surgeryCase) => (
              <CaseCard
                key={surgeryCase.id}
                surgeryCase={surgeryCase}
              />
            ))}

            {unscheduled.length === 0 && (
              <div className="empty-state">
                All current cases have been scheduled.
              </div>
            )}
          </div>
        </aside>

        <section className="schedule">
          <div className="section-title">
            <div>
              <p className="eyebrow">LIVE OPERATING BOARD</p>
              <h2>Operating room timeline</h2>
            </div>
            <small>Drag a case onto a room/time cell</small>
          </div>

          <div
            className="schedule-grid"
            style={{
              gridTemplateColumns: `86px repeat(${state.rooms.length}, minmax(190px, 1fr))`,
            }}
          >
            <div className="grid-corner" />

            {state.rooms.map((room) => (
              <RoomHeader
                key={room.id}
                room={room}
                closed={state.closedRooms.includes(room.id)}
                onReopen={() => runAction(() => reopenRoom(room.id))}
              />
            ))}

            {slots.map((startMinute) => (
              <ScheduleRow
                key={startMinute}
                startMinute={startMinute}
                rooms={state.rooms}
                assignments={state.assignments}
                casesById={casesById}
                closedRooms={state.closedRooms}
                onDrop={handleDrop}
                onUnschedule={(caseId) =>
                  runAction(() => unscheduleCase(caseId))
                }
              />
            ))}
          </div>
        </section>

        <aside className="event-log">
          <div className="section-title">
            <div>
              <p className="eyebrow">LIVE OPERATIONS</p>
              <h2>Event log</h2>
            </div>
          </div>

          <div className="events">
            {[...state.events].reverse().map((event, index) => (
              <div className="event-item" key={`${event}-${index}`}>
                {event}
              </div>
            ))}
          </div>

          <div className="legend-card">
            <strong>Priority</strong>
            <span>🚨 Emergency</span>
            <span>⚠️ Urgent</span>
            <span>🩺 Routine</span>
            <span>📋 Elective</span>
          </div>
        </aside>
      </section>
    </main>
  );
}

function Metric({ label, value }: { label: string; value: string }) {
  return (
    <div className="metric">
      <small>{label}</small>
      <strong>{value}</strong>
    </div>
  );
}

function CaseCard({ surgeryCase }: { surgeryCase: SurgeryCase }) {
  return (
    <article
      className={`case-card priority-${surgeryCase.priority.toLowerCase()}`}
      draggable
      onDragStart={(event) => {
        event.dataTransfer.setData("text/case-id", surgeryCase.id);
        event.dataTransfer.effectAllowed = "move";
      }}
    >
      <div className="case-card-top">
        <span>{PRIORITY_ICONS[surgeryCase.priority]} {surgeryCase.priority}</span>
        <strong>{surgeryCase.id}</strong>
      </div>

      <h3>{surgeryCase.procedure}</h3>
      <p>{surgeryCase.surgeon}</p>

      <div className="case-tags">
        <span>⏱ {durationLabel(surgeryCase.durationMinutes)}</span>
        <span>{surgeryCase.requiredCapability}</span>
        <span>👥 {surgeryCase.nursesRequired} nurses</span>
      </div>
    </article>
  );
}

function RoomHeader({
  room,
  closed,
  onReopen,
}: {
  room: OperatingRoom;
  closed: boolean;
  onReopen: () => void;
}) {
  return (
    <div className={`room-header ${closed ? "closed" : ""}`}>
      <strong>{room.name}</strong>
      <small>{room.capabilities.join(" · ")}</small>
      {closed ? (
        <button className="reopen" onClick={onReopen}>Reopen</button>
      ) : (
        <span className="open-pill">OPEN</span>
      )}
    </div>
  );
}

function ScheduleRow({
  startMinute,
  rooms,
  assignments,
  casesById,
  closedRooms,
  onDrop,
  onUnschedule,
}: {
  startMinute: number;
  rooms: OperatingRoom[];
  assignments: Assignment[];
  casesById: Map<string, SurgeryCase>;
  closedRooms: string[];
  onDrop: (
    event: React.DragEvent,
    roomId: string,
    startMinute: number,
  ) => void;
  onUnschedule: (caseId: string) => void;
}) {
  return (
    <>
      <div className="time-cell">{formatTime(startMinute)}</div>

      {rooms.map((room) => {
        const activeAssignments = assignments.filter(
          (assignment) =>
            assignment.roomId === room.id
            && assignment.startMinute >= startMinute
            && assignment.startMinute < startMinute + 60,
        );

        return (
          <div
            key={`${room.id}-${startMinute}`}
            className={`slot ${
              closedRooms.includes(room.id) ? "slot-closed" : ""
            }`}
            onDragOver={(event) => event.preventDefault()}
            onDrop={(event) => onDrop(event, room.id, startMinute)}
          >
            {activeAssignments.map((assignment) => {
              const surgeryCase = casesById.get(assignment.caseId);
              if (!surgeryCase) return null;

              return (
                <button
                  key={assignment.caseId}
                  className={`scheduled-case priority-${surgeryCase.priority.toLowerCase()}`}
                  onClick={() => onUnschedule(surgeryCase.id)}
                  title="Click to return this case to the unscheduled queue"
                >
                  <strong>{surgeryCase.id}</strong>
                  <span>{surgeryCase.procedure}</span>
                  <small>
                    {formatTime(assignment.startMinute)}–{formatTime(assignment.endMinute)}
                  </small>
                </button>
              );
            })}
          </div>
        );
      })}
    </>
  );
}

export default App;
