import { z } from 'zod';

export const createUserRequestSchema = z.object({
  name: z.string()
    .min(1, 'El nombre no puede estar vacío')
    .max(100, 'El nombre no puede tener más de 100 caracteres'),
  birthDate: z.string()
    .min(1, 'La fecha de nacimiento es obligatoria')
    .refine((date) => {
      const birthDate = new Date(date);
      const today = new Date();
      return birthDate < today;
    }, 'La fecha de nacimiento debe ser en el pasado')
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
