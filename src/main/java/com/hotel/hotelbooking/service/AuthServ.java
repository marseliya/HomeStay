package com.hotel.hotelbooking.service;

import com.hotel.hotelbooking.dto.AuthRegReq;
import com.hotel.hotelbooking.dto.AuthReq;
import com.hotel.hotelbooking.dto.AuthRes;

public interface AuthServ {
    AuthRes register(AuthRegReq req);
    AuthRes login(AuthReq req);
    
    boolean verifyAccount(String token);

}
