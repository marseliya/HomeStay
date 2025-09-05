package com.hotel.hotelbooking.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GenericRes<T> {
    
    private boolean success;
    private String message;
    private T data;

    public static <T> GenericRes<T> success(T data) {
        return new GenericRes<>(true, "OK", data);
    }

    public static <T> GenericRes<T> error(String message) {
        return new GenericRes<>(false, message, null);
    }

}

