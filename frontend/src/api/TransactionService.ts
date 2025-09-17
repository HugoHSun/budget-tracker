import api from "./http-route"

class TransactionService {
    getAll(userId) {
        return api.get(`/transactions/${userId}`)
    }

    create(userId, data) {
        return api.post(`/transactions/${userId}`, data);
    }
}

export default new TransactionService();
