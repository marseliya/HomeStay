package com.hotel.hotelbooking.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthRegReq {
    private String name;
    private String email;
    private String password;

}
