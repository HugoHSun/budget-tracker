import { useQuery, useQueryClient } from "@tanstack/react-query";
import GoalThresholdPolicyService from "@/api/GoalThresholdPolicyService";

export const goalThresholdsKey = ["goal-thresholds"] as const;

export function useGoalThresholdsQuery(options = {}) {
  return useQuery({
    queryKey: goalThresholdsKey,
    queryFn: async () => {
      const res = await GoalThresholdPolicyService.get();
      return res.data.thresholds;
    },
    staleTime: 5 * 60 * 1000,
    ...options,
  });
}

export async function prefetchGoalThresholds(qc: ReturnType<typeof useQueryClient>) {
  await qc.ensureQueryData({
    queryKey: goalThresholdsKey,
    queryFn: async () => (await GoalThresholdPolicyService.get()).data.thresholds,
  });
}
