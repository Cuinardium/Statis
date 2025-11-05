import { z } from "zod";
import {shotResultSchema, turnoverReasonSchema } from "../types";
import {zoneSchema, foulTypeSchema} from "./event.schemas"

export const shotZoneStatsSchema = z.object({
  shotZone: zoneSchema,
  goals: z.number(),
  misses: z.number(),
});

export const shotResultStatsSchema = z.object({
  shotResult: shotResultSchema,
  goals: z.number(),
  misses: z.number(),
});

export const goalkeeperSavesPerShotZoneSchema = z.object({
  shotZone: zoneSchema,
  saves: z.number(),
  goalsAllowed: z.number(),
});

export const goalkeeperSavesPerShotResultSchema = z.object({
  shotResult: shotResultSchema,
  saves: z.number(),
  goalsAllowed: z.number(),
});

export const foulCountSchema = z.object({
  foulType: foulTypeSchema,
  count: z.number(),
});

export const turnoverCountSchema = z.object({
  reason: turnoverReasonSchema,
  count: z.number(),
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
  turnovers: z.array(turnoverCountSchema),
});

export const teamStatsDtoSchema = z.object({
  wins: z.number(),
  losses: z.number(),
  draws: z.number(),
  shotZoneStats: z.array(shotZoneStatsSchema),
  shotResultStats: z.array(shotResultStatsSchema),
  goalkeeperSavesPerShotZone: z.array(goalkeeperSavesPerShotZoneSchema),
  goalkeeperSavesPerShotResult: z.array(goalkeeperSavesPerShotResultSchema),
  matchesPlayed: z.number(),
  foulCount: z.array(foulCountSchema),
  turnoverPerMatch: z.number(),
});

export const teamMemberStatsDtoSchema = z.object({
  goals: z.number(),
  shotZoneStats: z.array(shotZoneStatsSchema),
  shotResultStats: z.array(shotResultStatsSchema),
  goalkeeperSavesPerShotZone: z.array(goalkeeperSavesPerShotZoneSchema),
  goalkeeperSavesPerShotResult: z.array(goalkeeperSavesPerShotResultSchema),
  matchesPlayed: z.number(),
  foulCount: z.array(foulCountSchema),
});

export const matchAssignmentStatsDtoSchema = z.object({
  goals: z.number(),
  shotZoneGoalPercentage: z.array(shotZoneStatsSchema),
  shotResultGoalPercentage: z.array(shotResultStatsSchema),
  goalkeeperSavesPerShotZone: z.array(goalkeeperSavesPerShotZoneSchema),
  goalkeeperSavesPerShotResult: z.array(goalkeeperSavesPerShotResultSchema),
  foulCount: z.array(foulCountSchema),
  turnovers: z.array(turnoverCountSchema),
});

// Types
export type ShotZoneStats = z.infer<typeof shotZoneStatsSchema>;
export type ShotResultStats = z.infer<typeof shotResultStatsSchema>;
export type GoalkeeperSavesPerShotZone = z.infer<
  typeof goalkeeperSavesPerShotZoneSchema
>;
export type GoalkeeperSavesPerShotResult = z.infer<
  typeof goalkeeperSavesPerShotResultSchema
>;
export type FoulCount = z.infer<typeof foulCountSchema>;
export type TurnoverCount = z.infer<typeof turnoverCountSchema>;
export type MatchStatsDto = z.infer<typeof matchStatsDtoSchema>;
export type TeamStatsDto = z.infer<typeof teamStatsDtoSchema>;
export type TeamMemberStatsDto = z.infer<typeof teamMemberStatsDtoSchema>;
export type MatchAssignmentStatsDto = z.infer<
  typeof matchAssignmentStatsDtoSchema
>;
