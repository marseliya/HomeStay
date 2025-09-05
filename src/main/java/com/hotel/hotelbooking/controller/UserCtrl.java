package com.hotel.hotelbooking.controller;

import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hotel.hotelbooking.dto.res.GenericRes;
import com.hotel.hotelbooking.model.User;
import com.hotel.hotelbooking.service.UserServ;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserCtrl {
    private final UserServ userServ;

    @GetMapping("/me")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public GenericRes<User> getCurrentUser(Authentication authentication) {
        return userServ.getCurrentUser(authentication);
    }

    @PostMapping(value = "/me", consumes = MediaType.APPLICATION_JSON_VALUE)
    public GenericRes<User> updateCurrentUserPartial(
        Authentication authentication, 
        @RequestBody Map<String, Object> updates) {
        
        return userServ.updateSelfPartial(authentication.getName(), updates);
    }

    // User hapus akun sendiri
    @DeleteMapping("/me")
    @PreAuthorize("hasRole('USER')")
    public GenericRes<String> deleteCurrentUser(Authentication authentication) {
        return userServ.deleteSelf(authentication.getName());
    }
}
