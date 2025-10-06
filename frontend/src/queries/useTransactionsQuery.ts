import { useQuery, useQueryClient } from "@tanstack/react-query";
import TransactionService from "@/api/TransactionService";

export const transactionsKey = ['transactions'] as const

export function useTransactionsQuery(options = {}) {
  return useQuery({
    queryKey: transactionsKey,
    queryFn: async () => {
      const res = await TransactionService.getAll();
      return res.data;
    },
    staleTime: 2 * 60 * 1000,
    ...options,
  })
}

export async function prefetchTransactions(qc: ReturnType<typeof useQueryClient>) {
  await qc.ensureQueryData({ queryKey: transactionsKey, queryFn: () => TransactionService.getAll() })
}
