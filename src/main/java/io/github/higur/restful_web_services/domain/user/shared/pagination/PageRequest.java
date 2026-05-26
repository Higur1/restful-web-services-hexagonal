package io.github.higur.restful_web_services.domain.user.shared.pagination;

public class PageRequest {

    private final int page;
    private final int size;

    public PageRequest(int page, int size){
        if(page < 0) throw new IllegalArgumentException("Page must not be negative");
        if(size < 1) throw new IllegalArgumentException("Size must be at least 1");
        this.page = page;
        this.size = size;
    }

    public int getPage(){return page;}
    public int getSize(){return size;}
}
