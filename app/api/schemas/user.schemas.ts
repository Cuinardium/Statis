import { z } from 'zod';
import { parseDMY, isValidDateParts, isPastOrToday } from '@/utils/dateUtils';

export const createUserRequestSchema = z.object({
  name: z.string()
    .min(1, 'El nombre no puede estar vacío')
    .max(100, 'El nombre no puede tener más de 100 caracteres'),
  birthDate: z.string()
    .min(1, 'La fecha de nacimiento es obligatoria')
    .superRefine((val, ctx) => {
      const parts = parseDMY(val);
      if (!parts || !isValidDateParts(parts)) {
        ctx.addIssue({
          code: "custom",
          message: "La fecha de nacimiento no es válida",
        });
        return;
      }
      if (!isPastOrToday(parts)) {
        ctx.addIssue({
          code: "custom",
          message: "La fecha de nacimiento debe ser en el pasado",
        });
      }
      if (parts.year < 1900) {
        ctx.addIssue({
          code: "custom",
          message: "La fecha de nacimiento debe ser posterior a 1900",
        });
      }
    })
});

export const userDtoSchema = z.object({
  id: z.number(),
  sub: z.string(),
  name: z.string(),
  email: z.string(),
  birthDate: z.string(),
  url: z.string(),
  institutionUrl: z.string().optional(),
  teamUrls: z.array(z.string())
});

export type CreateUserRequest = z.infer<typeof createUserRequestSchema>;
export type UserDto = z.infer<typeof userDtoSchema>;
