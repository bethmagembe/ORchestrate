import type { ScheduleState } from "./types";

const API_URL =
  import.meta.env.VITE_API_URL ?? "http://localhost:8080";

async function parse(response: Response): Promise<ScheduleState> {
  const payload = await response.json();

  if (!response.ok) {
    throw new Error(payload.detail ?? "Request failed.");
  }

  return payload;
}

export async function getState(): Promise<ScheduleState> {
  return parse(await fetch(`${API_URL}/api/state`));
}

export async function scheduleCase(
  caseId: string,
  roomId: string,
  startMinute: number,
): Promise<ScheduleState> {
  return parse(
    await fetch(`${API_URL}/api/schedule`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ caseId, roomId, startMinute }),
    }),
  );
}

export async function unscheduleCase(
  caseId: string,
): Promise<ScheduleState> {
  return parse(
    await fetch(
      `${API_URL}/api/schedule?caseId=${encodeURIComponent(caseId)}`,
      { method: "DELETE" },
    ),
  );
}

export async function optimize(): Promise<ScheduleState> {
  return parse(
    await fetch(`${API_URL}/api/optimize`, { method: "POST" }),
  );
}

export async function chaos(): Promise<ScheduleState> {
  return parse(
    await fetch(`${API_URL}/api/chaos`, { method: "POST" }),
  );
}

export async function reopenRoom(
  roomId: string,
): Promise<ScheduleState> {
  return parse(
    await fetch(`${API_URL}/api/reopen-room`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ roomId }),
    }),
  );
}

export async function reset(): Promise<ScheduleState> {
  return parse(
    await fetch(`${API_URL}/api/reset`, { method: "POST" }),
  );
}
