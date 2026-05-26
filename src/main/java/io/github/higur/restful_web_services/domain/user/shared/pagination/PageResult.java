package io.github.higur.restful_web_services.domain.user.shared.pagination;

import java.util.List;

public class PageResult<T> {

    private final List<T> content;
    private int page;
    private int size;
    private final long totalElements;
    private final int totalPages;

    public PageResult(long totalElements, int totalPages, int size, int page, List<T> content) {
        this.totalElements = totalElements;
        this.totalPages = totalPages;
        this.size = size;
        this.page = page;
        this.content = content;
    }

    public List<T> getContent() {
        return content;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public int getTotalPages() {
        return totalPages;
    }
}
