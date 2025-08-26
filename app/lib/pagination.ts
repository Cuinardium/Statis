import { Slice, PaginationParams } from '@/api/types';

/**
 * Fetches all pages sequentially from a paginated API endpoint
 * Optimized for small collections (< 100 records)
 */
export async function fetchAllPages<T>(
  fetcher: (params: PaginationParams) => Promise<Slice<T>>,
  options: PaginationParams = {}
): Promise<T[]> {
  const { page = 0, size = 100, ...restParams } = options;
  const allItems: T[] = [];
  let currentPage = page;
  let hasNextPage = true;

  while (hasNextPage) {
    const pageData = await fetcher({
      page: currentPage,
      size,
      ...restParams
    });

    if (pageData.empty) break;

    allItems.push(...pageData.content);
    hasNextPage = !pageData.last;
    currentPage++;
  }

  return allItems;
}
