import { z } from 'zod';

// Enums from event schemas
const zoneSchema = z.enum(['LEFT', 'CENTER_LEFT', 'CENTER', 'CENTER_RIGHT', 'RIGHT', 'PENALTY_POINT']);
const shotResultSchema = z.enum(['TOP_LEFT', 'TOP_CENTER', 'TOP_RIGHT', 'CENTER_LEFT', 'CENTER', 'CENTER_RIGHT', 'BOTTOM_LEFT', 'BOTTOM_CENTER', 'BOTTOM_RIGHT', 'OUTSIDE', 'CLANK']);
const foulTypeSchema = z.enum(['WALKING', 'DOUBLE_DRIBBLE', 'FOOT', 'THREE_SECONDS', 'PASSIVE', 'FOUL', 'PENALTY']);
const turnoverReasonSchema = z.enum(['BAD_PASS', 'BAD_CONTROL']);

// Stats sub-schemas
export const shotZoneStatsSchema = z.object({
  shotZone: zoneSchema,
  goals: z.number(),
  misses: z.number()
});

export const shotResultStatsSchema = z.object({
  shotResult: shotResultSchema,
  goals: z.number(),
  misses: z.number()
});

export const goalkeeperSavesPerShotZoneSchema = z.object({
  shotZone: zoneSchema,
  saves: z.number(),
  conceded: z.number()
});

export const goalkeeperSavesPerShotResultSchema = z.object({
  shotResult: shotResultSchema,
  saves: z.number(),
  conceded: z.number()
});

export const foulCountSchema = z.object({
  foulType: foulTypeSchema,
  count: z.number()
});

export const turnoverCountSchema = z.object({
  reason: turnoverReasonSchema,
  count: z.number()
});

// Main stats DTOs
export const matchStatsDtoSchema = z.object({
  homeGoals: z.number(),
  awayGoals: z.number(),
  shotZoneStats: z.array(shotZoneStatsSchema),
  shotResultStats: z.array(shotResultStatsSchema),
  goalkeeperSavesPerShotZone: z.array(goalkeeperSavesPerShotZoneSchema),
  goalkeeperSavesPerShotResult: z.array(goalkeeperSavesPerShotResultSchema),
  foulCount: z.array(foulCountSchema),
  turnovers: z.array(turnoverCountSchema)
});

// Types
export type ShotZoneStats = z.infer<typeof shotZoneStatsSchema>;
export type ShotResultStats = z.infer<typeof shotResultStatsSchema>;
export type GoalkeeperSavesPerShotZone = z.infer<typeof goalkeeperSavesPerShotZoneSchema>;
export type GoalkeeperSavesPerShotResult = z.infer<typeof goalkeeperSavesPerShotResultSchema>;
export type FoulCount = z.infer<typeof foulCountSchema>;
export type TurnoverCount = z.infer<typeof turnoverCountSchema>;
export type MatchStatsDto = z.infer<typeof matchStatsDtoSchema>;

