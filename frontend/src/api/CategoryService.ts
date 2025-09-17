import api from "./http-route"

class CategoryService {
  getAllByUser(userId?: number) {
    return api.get("/categories", {
      params: userId ? { userId } : {},
    });
  }

  create(userId: number | undefined, data) {
    return api.post("/categories", {
      params: userId ? { userId } : {},
    });
  }

  delete(userId: number | undefined, id: number) {
    return api.delete("/categories/id", {
      params: { id, ...(userId ? { userId } : {}) },
    });
  }
}

export default new CategoryService();
