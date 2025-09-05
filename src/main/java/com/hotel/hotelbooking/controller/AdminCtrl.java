package com.hotel.hotelbooking.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hotel.hotelbooking.dto.res.GenericRes;
import com.hotel.hotelbooking.dto.res.PageRes;
import com.hotel.hotelbooking.model.User;
import com.hotel.hotelbooking.service.UserServ;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminCtrl {
    private final UserServ userServ;

    @GetMapping("/users/findBy/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public GenericRes<User> findUserById(@PathVariable Long id) {
        return userServ.findById(id);
    }

    @GetMapping("/users/findAll")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PageRes<User>> findAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        PageRes<User> result = userServ.findAll(page, size);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/users/deleteBy/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public GenericRes<String> deleteUser(@PathVariable Long id) {
        return userServ.deleteUser(id);
    }
}