import {useQuery, useQueryClient} from '@tanstack/react-query'
import CategoryService from '@/api/CategoryService'

export const categoriesKey = ['categories'] as const

export function useCategoriesQuery(options = {}) {
  return useQuery({
    queryKey: categoriesKey,
    queryFn: async () => {
      return await CategoryService.list()
    },
    staleTime: 2 * 60 * 1000,
    ...options,
  })
}

export async function prefetchCategories(qc: ReturnType<typeof useQueryClient>) {
  await qc.ensureQueryData({ queryKey: categoriesKey, queryFn: () => CategoryService.list() })
}
