package com.snakekeeper.dto;

import java.util.List;

/**
 * 分頁回應包裝
 */
public class PageResponse<T> {

    private List<T> content;
    private int page;
    private int size;
    private long total;
    private int totalPages;

    public PageResponse(List<T> content, int page, int size, long total) {
        this.content = content;
        this.page = page;
        this.size = size;
        this.total = total;
        this.totalPages = size > 0 ? (int) Math.ceil((double) total / size) : 0;
    }

    public List<T> getContent() { return content; }
    public int getPage() { return page; }
    public int getSize() { return size; }
    public long getTotal() { return total; }
    public int getTotalPages() { return totalPages; }
}
