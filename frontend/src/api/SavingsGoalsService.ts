import { api } from "./http"

class SavingsGoalsService {
    getAll() {
        return api.get(`/goals`)
    }

    create(data) {
        return api.post(`/goals`, data);
    }

    delete(id) {
      return api.delete(`/goals/${id}`)
    }

    update(id, data) {
      return api.put(`/goals/${id}`, data)
    }

    contribute(id, data) {
      return api.post(`/goals/${id}/contribute`, data)
    }
}

export default new SavingsGoalsService();
