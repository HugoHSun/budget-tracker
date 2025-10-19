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

  /** Get the current user's archived categories */

  /** Create a category for the current user */
  async create(payload: CategoryCreateReq): Promise<CategoryRes> {
    const { data } = await api.post<CategoryRes>("/categories", payload);
    return data;
  }

  /** Delete a category by id (id must belong to the current user) */
  async toggleActiveStatus(id: ID, activate: boolean): Promise<void> {
    await api.put(`/categories/toggle/${id}`, activate);
  }

  /** Update a category by id (id must belong to the current user */
  async update(id: ID, payload: CategoryCreateReq): Promise<CategoryRes> {
    const { data } = await api.put<CategoryRes>(`/categories/${id}`, payload);
    return data;
  }

  /** Check if category is being used by current monthly budget*/
  async isCatInUse(id: ID): Promise<Map<String, Boolean>> {
    const response = await api.get(`/categories/${id}/check-used`);
    return response.data.inUse;
  }
}

export default new CategoryService();
