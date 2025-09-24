import api from "./http-route"

class CategoryService {
  getAllByUser() {
    return api.get("/categories");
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
