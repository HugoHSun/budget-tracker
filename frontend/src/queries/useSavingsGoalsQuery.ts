import { useQuery, useQueryClient } from "@tanstack/react-query";
import SavingsGoalsService from "@/api/SavingsGoalsService";

export const goalsKey = ['goals'] as const

export function useSavingsGoalsQuery(options = {}) {
  return useQuery({
    queryKey: goalsKey,
    queryFn: async () => {
      const res = await SavingsGoalsService.getAll();
      return res.data;
    },
    staleTime: 2 * 60 * 1000,
    ...options,
  })
}

export async function prefetchSavingsGoals(qc: ReturnType<typeof useQueryClient>) {
  await qc.ensureQueryData({ queryKey: goalsKey, queryFn: () => SavingsGoalsService.getAll() })
}
