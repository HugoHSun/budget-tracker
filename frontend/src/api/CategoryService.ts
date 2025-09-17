import api from "./http-route"

class CategoryService {
  getAllByUser(userId) {
    return api.get(`/categories/${userId}`)
  }

  create(userId, data) {
    return api.post(`/categories/${userId}`, data);
  }

  delete(userId, id) {
    return api.delete(`categories/${userId}/${id}`)
  }
}

export default new CategoryService();
