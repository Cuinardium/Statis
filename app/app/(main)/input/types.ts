import type {
  EventKind,
  ShotResult,
  Zone,
  Sanction,
  FoulType,
  TurnoverReason,
  Side,
  ParticipantRole,
  CreateEventParticipantRequest,
  TeamMemberDto
} from '@/api/types';

export type {
  EventKind,
  ShotResult,
  Zone,
  Sanction,
  FoulType,
  TurnoverReason,
  Side,
  ParticipantRole
};

export type Player = {
  userId: number;
  shirtNumber: number;
  name: string;
};

export type EventParticipant = CreateEventParticipantRequest & {
  displayName?: string; // For UI display
};

export type PendingEvent = {
  id?: number; // For edit detection
  kind: EventKind;
  shotResult?: ShotResult;
  shotZone?: Zone;
  shotConverted?: boolean;
  sanction?: Sanction;
  foulType?: FoulType;
  turnoverReason?: TurnoverReason;
  side?: Side;
  participants: EventParticipant[];
};
