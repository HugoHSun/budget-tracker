import {useQuery, useQueryClient} from '@tanstack/react-query'
import CategoryService from '@/api/CategoryService'

export const categoriesKey = ['categories'] as const

export function useCategoriesQuery(includeDisabled = false, options = {}) {
  return useQuery({
    queryKey: [...categoriesKey, { includeDisabled }],
    queryFn: () => CategoryService.list(includeDisabled),
    staleTime: 2 * 60 * 1000,
    ...options,
  });
}

export async function prefetchCategories(qc: ReturnType<typeof useQueryClient>) {
  await qc.ensureQueryData({
    queryKey: [...categoriesKey, { includeDisabled: true }],
    queryFn: () => CategoryService.list(true),
  });
}
