import { api } from "@/api/http";
import type { GoalThresholdsRes, UpdateGoalThresholdsReq } from "@/api/types";

class GoalThresholdPolicyService {
  get() {
    return api.get<GoalThresholdsRes>("/goals/thresholds");
  }

  update(thresholds: number[]) {
    const payload: UpdateGoalThresholdsReq = { thresholds };
    return api.put<GoalThresholdsRes>("/goals/thresholds", payload);
  }
}

export default new GoalThresholdPolicyService();
