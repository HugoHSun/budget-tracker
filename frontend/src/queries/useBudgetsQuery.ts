import { useQuery, useQueryClient } from "@tanstack/react-query";
import BudgetsService from "@/api/BudgetsService";

export const budgetsKey = ['budgets'] as const

export function useBudgetsQuery(options = {}) {
  return useQuery({
    queryKey: budgetsKey,
    queryFn: async () => {
      const res = await BudgetsService.getAll();
      return res.data;
    },
    staleTime: 2 * 60 * 1000,
    ...options,
  })
}

export async function prefetchBudgets(qc: ReturnType<typeof useQueryClient>) {
  await qc.ensureQueryData({ queryKey: budgetsKey, queryFn: () => BudgetsService.getAll() })
}
