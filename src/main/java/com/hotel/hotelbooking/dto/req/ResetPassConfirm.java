package com.hotel.hotelbooking.dto.req;

import lombok.Data;

@Data
public class ResetPassConfirm {
    private String token;
    private String newPassword;
}
