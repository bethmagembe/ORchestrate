export type Priority = "ELECTIVE" | "ROUTINE" | "URGENT" | "EMERGENCY";

export type SurgeryCase = {
  id: string;
  procedure: string;
  priority: Priority;
  surgeon: string;
  durationMinutes: number;
  requiredCapability: string;
  nursesRequired: number;
  anesthesiaRequired: boolean;
};

export type OperatingRoom = {
  id: string;
  name: string;
  capabilities: string[];
};

export type Assignment = {
  caseId: string;
  roomId: string;
  startMinute: number;
  endMinute: number;
};

export type ScheduleState = {
  dayStart: number;
  dayEnd: number;
  slotMinutes: number;
  totalNurses: number;
  totalAnesthesiologists: number;
  cases: SurgeryCase[];
  rooms: OperatingRoom[];
  assignments: Assignment[];
  closedRooms: string[];
  events: string[];
  score: number;
  utilization: number;
  scheduledCases: number;
  unscheduledCases: number;
};
