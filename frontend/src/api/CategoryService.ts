import { api } from "./http";
import type { ID, CategoryCreateReq, CategoryRes } from "@/api/types";

class CategoryService {
  /** Get the current user's active categories (including global preset categories) */
  async list(includeDisabled : boolean): Promise<CategoryRes[]> {
    const { data } = await api.get<CategoryRes[]>("/categories",{
      params: { includeDisabled }, // 👈 matches @RequestParam
    });
    return data;
  }

  /** Create a category for the current user */
  async create(payload: CategoryCreateReq): Promise<CategoryRes> {
    const { data } = await api.post<CategoryRes>("/categories", payload);
    return data;
  }

  /** Delete a category by id (id must belong to the current user) */
  async remove(id: ID): Promise<void> {
    await api.delete(`/categories/${id}`);
  }

  /** Update a category by id (id must belong to the current user */
  async update(id: ID, payload: CategoryCreateReq): Promise<CategoryRes> {
    const { data } = await api.put<CategoryRes>(`/categories/${id}`, payload);
    return data;
  }
}

export default new CategoryService();
