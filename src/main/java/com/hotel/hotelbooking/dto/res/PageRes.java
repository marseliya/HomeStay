package com.hotel.hotelbooking.dto.res;

import java.util.List;

import org.springframework.data.domain.Page;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class PageRes<T> {
    private List<T> content;
    private int page;
    private int size;
    private boolean success;
    private String message;
    private int totalPages;
    private long totalElements;

    public static <T> PageRes<T> of(Page<T> page) {
        return PageRes.<T>builder()
                .content(page.getContent())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }
}
