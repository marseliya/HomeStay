package com.hotel.hotelbooking.dto.req;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RegisReq {
    private String name;
    private String email;
    private String password;
    // private Role role;
}
