package com.hotel.hotelbooking.service;

import java.util.Map;

import org.springframework.security.core.Authentication;

import com.hotel.hotelbooking.dto.res.GenericRes;
import com.hotel.hotelbooking.dto.res.PageRes;
import com.hotel.hotelbooking.model.User;

public interface UserServ {
    GenericRes<String> deleteUser(Long id);
    GenericRes<User> findById(Long id);
    PageRes<User> findAll(int page, int size);
    GenericRes<User> getCurrentUser(Authentication authentication); 
    GenericRes<String> deleteSelf(String email);
    GenericRes<User> updateSelfPartial(String email, Map<String, Object> updates);

}
