package com.nexora.hrm.dto;

import java.util.List;

/** One page of a list, plus the totals the table needs for its pager. */
public record PageResponse<T>(List<T> content, long totalElements, int page, int size, int totalPages) {

    public static <T> PageResponse<T> of(List<T> all, int page, int size) {
        int s = Math.max(1, Math.min(size, 1000));
        int p = Math.max(0, page);
        int from = Math.min(p * s, all.size());
        int to = Math.min(from + s, all.size());
        return new PageResponse<>(all.subList(from, to), all.size(), p, s, (all.size() + s - 1) / s);
    }
}
