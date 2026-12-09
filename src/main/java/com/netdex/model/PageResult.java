// src/main/java/com/netdex/model/PageResult.java
package com.netdex.model;

import java.util.List;

/**
 * One page of results plus what the page needs to draw "Previous / Next" links.
 *
 * <p><b>Pagination</b>: instead of sending 10,000 devices to the browser, the database returns
 * only one page ({@code LIMIT 10 OFFSET 20} = items 21 to 30). We also need the total count
 * to know how many pages exist. Generic ({@code <T>}) so it can be reused for any list later.</p>
 */
public class PageResult<T> {

    private final List<T> items;      // the rows of the current page
    private final int page;           // current page number, 1-based
    private final int pageSize;       // rows per page
    private final long totalItems;    // rows matching the filter, across all pages

    public PageResult(List<T> items, int page, int pageSize, long totalItems) {
        this.items = items;
        this.page = page;
        this.pageSize = pageSize;
        this.totalItems = totalItems;
    }

    public List<T> getItems() {
        return items;
    }

    public int getPage() {
        return page;
    }

    public int getPageSize() {
        return pageSize;
    }

    public long getTotalItems() {
        return totalItems;
    }

    /** Number of pages, at least 1 (an empty list is still "page 1 of 1"). Integer ceiling division. */
    public int getTotalPages() {
        return (int) Math.max(1, (totalItems + pageSize - 1) / pageSize);
    }

    public boolean isHasPrevious() {
        return page > 1;
    }

    public boolean isHasNext() {
        return page < getTotalPages();
    }

    /** Position of the first item shown, for the "Showing 11–20 of 42" text (0 when empty). */
    public long getFirstItemNumber() {
        return totalItems == 0 ? 0 : (long) (page - 1) * pageSize + 1;
    }

    /** Position of the last item shown. */
    public long getLastItemNumber() {
        return (long) (page - 1) * pageSize + items.size();
    }
}
