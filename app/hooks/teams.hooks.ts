import { createTeam } from "@/api/teams.service";
import { useMutation } from "@tanstack/react-query";

export function useCreateTeam() {
    return useMutation({ mutationFn: createTeam });
  }