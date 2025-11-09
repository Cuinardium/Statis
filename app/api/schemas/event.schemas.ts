import { z } from 'zod';

// Enums
export const eventKindSchema = z.enum([
  'SHOT',
  'SANCTION',
  'FOUL',
  'SUBSTITUTION',
  'TURNOVER',
  'TIMEOUT',
  'ONE_V_ONE',
  'BLOCK'
]);

export const shotResultSchema = z.enum([
  'OUTSIDE',
  'CLANK',
  'TOP_LEFT',
  'TOP_CENTER',
  'TOP_RIGHT',
  'CENTER_LEFT',
  'CENTER',
  'CENTER_RIGHT',
  'BOTTOM_LEFT',
  'BOTTOM_CENTER',
  'BOTTOM_RIGHT'
]);

export const zoneSchema = z.enum([
  "INTERIOR_LEFT",
  "INTERIOR_CENTER_LEFT",
  "INTERIOR_CENTER",
  "INTERIOR_CENTER_RIGHT",
  "INTERIOR_RIGHT",
  "EXTERIOR_CENTER_LEFT",
  "EXTERIOR_CENTER",
  "EXTERIOR_CENTER_RIGHT",
  "PENALTY_POINT",
  "BEHIND_HALF_COURT"
]);

export const sanctionSchema = z.enum([
  'YELLOW',
  'TWO_MIN',
  'RED',
  'BLUE',
]);

export const foulTypeSchema = z.enum([
  "WALKING",
  "DOUBLE_DRIBBLE",
  "FOOT",
  "THREE_SECONDS",
  "STEP_IN",
  "PASSIVE",
  "FOUL",
  "ATTACK_FOUL",
  "PENALTY",
]);

export const turnoverReasonSchema = z.enum(['BAD_PASS', 'BAD_CONTROL', 'BALL_STEAL']);

export const sideSchema = z.enum(['OURS', 'OPPONENT']);

export const participantRoleSchema = z.enum(['PRIMARY', 'SECONDARY']);

// Event Participant
export const createEventParticipantRequestSchema = z.object({
  role: participantRoleSchema,
  side: sideSchema,
  userId: z.number().optional(),
  opponentShirtNumber: z.number().optional()
});

export const eventParticipantDtoSchema = z.object({
  role: participantRoleSchema,
  side: sideSchema,
  userId: z.number().optional(),
  opponentShirtNumber: z.number().optional()
});

// Create Event Request
export const createEventRequestSchema = z.object({
  kind: eventKindSchema,
  clockSeconds: z.number().min(0),
  shotResult: shotResultSchema.optional().nullable(),
  shotZone: zoneSchema.optional().nullable(),
  shotConverted: z.boolean().optional().nullable(),
  actionSuccessful: z.boolean().optional().nullable(),
  sanction: sanctionSchema.optional().nullable(),
  foulType: foulTypeSchema.optional().nullable(),
  turnoverReason: turnoverReasonSchema.optional().nullable(),
  side: sideSchema.optional().nullable(),
  participants: z.array(createEventParticipantRequestSchema).optional(),
  clientId: z.number().optional()
});

// Update Event Request (same as create)
export const updateEventRequestSchema = createEventRequestSchema;

// Event DTO
export const eventDtoSchema = z.object({
  id: z.number(),
  clientId: z.number().optional(),
  kind: eventKindSchema,
  clockSeconds: z.number(),
  side: sideSchema.optional().nullable(),
  shotResult: shotResultSchema.optional().nullable(),
  shotZone: zoneSchema.optional().nullable(),
  shotConverted: z.boolean().optional().nullable(),
  actionSuccessful: z.boolean().optional().nullable(),
  sanction: sanctionSchema.optional().nullable(),
  foulType: foulTypeSchema.optional().nullable(),
  turnoverReason: turnoverReasonSchema.optional().nullable(),
  participants: z.array(eventParticipantDtoSchema).optional(),
  url: z.string()
});

// Type exports
export type EventKind = z.infer<typeof eventKindSchema>;
export type ShotResult = z.infer<typeof shotResultSchema>;
export type Zone = z.infer<typeof zoneSchema>;
export type Sanction = z.infer<typeof sanctionSchema>;
export type FoulType = z.infer<typeof foulTypeSchema>;
export type TurnoverReason = z.infer<typeof turnoverReasonSchema>;
export type Side = z.infer<typeof sideSchema>;
export type ParticipantRole = z.infer<typeof participantRoleSchema>;
export type CreateEventParticipantRequest = z.infer<typeof createEventParticipantRequestSchema>;
export type EventParticipantDto = z.infer<typeof eventParticipantDtoSchema>;
export type CreateEventRequest = z.infer<typeof createEventRequestSchema>;
export type UpdateEventRequest = z.infer<typeof updateEventRequestSchema>;
export type EventDto = z.infer<typeof eventDtoSchema>;

