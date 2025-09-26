import { api } from "./http"

class TransactionService {
    getAll() {
        return api.get(`/transactions`)
    }

    create(data) {
        return api.post(`/transactions`, data);
    }

    delete(id) {
      return api.delete(`/transactions/${id}`)
    }

    update(id,  data) {
      return api.put(`/transactions/${id}`, data)
    }
}

export default new TransactionService();
