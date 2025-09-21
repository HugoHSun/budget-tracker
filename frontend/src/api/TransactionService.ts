import api from "./http-route"

class TransactionService {
    getAll(userId) {
        return api.get(`/transactions/${userId}`)
    }

    create(userId, data) {
        return api.post(`/transactions/${userId}`, data);
    }

    delete(userId, id) {
      return api.delete(`/transactions/${userId}/${id}`)
    }

    update(userId, id,  data) {
      return api.put(`/transactions/${userId}/${id}`, data)
    }
}

export default new TransactionService();
