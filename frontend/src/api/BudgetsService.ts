import type { MonthlyBudgetRes, BudgetCheckResponse, CreateOrUpdateBudgetReq} from "@/api/types";
import { api } from "./http"

class BudgetsService {
    async getAll() {
        return api.get(`/budgets`)
    }

    async check(yearMonth: string, categoryId?: number | null): Promise<BudgetCheckResponse> {
      return api.get(`/budgets/check`, { params: { yearMonth: yearMonth, categoryId: categoryId } })
    }

    create(data: CreateOrUpdateBudgetReq) {
        return api.post(`/budgets`, data);
    }

    delete(id) {
      return api.delete(`/budgets/${id}`)
    }

    update(id, data: CreateOrUpdateBudgetReq) {
      return api.put(`/budgets/${id}`, data)
    }
}

export default new BudgetsService();
