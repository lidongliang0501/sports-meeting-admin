package com.sports.dto;

import lombok.Data;

import java.util.List;

@Data
public class PageDTO<T> {
    private List<T> list;
    private Long total;
    private Integer page;
    private Integer pageSize;
    private Boolean hasMore;

    public static <T> PageDTO<T> of(List<T> list, Long total, Integer page, Integer pageSize) {
        PageDTO<T> dto = new PageDTO<>();
        dto.list = list;
        dto.total = total;
        dto.page = page;
        dto.pageSize = pageSize;
        dto.hasMore = (long) (page * pageSize) < total;
        return dto;
    }
}