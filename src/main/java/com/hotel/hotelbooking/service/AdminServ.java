package com.hotel.hotelbooking.service;

import org.springframework.security.core.Authentication;

import com.hotel.hotelbooking.dto.res.GenericRes;
import com.hotel.hotelbooking.model.Admin;

public interface AdminServ {
    GenericRes<Admin> create(Admin admin, Authentication authentication);
    GenericRes<Admin> getMyAdmin(Authentication authentication);
    GenericRes<Admin> updateMyAdmin(Authentication authentication, Admin admin);

}
