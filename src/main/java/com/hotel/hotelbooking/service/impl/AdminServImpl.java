package com.hotel.hotelbooking.service.impl;

import java.time.LocalDateTime;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.hotel.hotelbooking.dto.res.GenericRes;
import com.hotel.hotelbooking.model.Admin;
import com.hotel.hotelbooking.model.User;
import com.hotel.hotelbooking.repository.AdminRepo;
import com.hotel.hotelbooking.repository.UserRepo;
import com.hotel.hotelbooking.service.AdminServ;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminServImpl implements AdminServ{
    private final AdminRepo adminRepo;
    private final UserRepo userRepo;

    @Override
    public GenericRes<Admin> create(Admin admin, Authentication authentication) {
        String email = authentication.getName();
        User currentUser = userRepo.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("User tidak ditemukan"));

        admin.setUser(currentUser);
        admin.setId(currentUser.getId());
        admin.setLastLogin(LocalDateTime.now());

        return GenericRes.success(adminRepo.save(admin));
    }

    @Override
    public GenericRes<Admin> getMyAdmin(Authentication authentication) {
        String email = authentication.getName();
        User currentUser = userRepo.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("User tidak ditemukan"));

        Admin admin = adminRepo.findById(currentUser.getId())
                .orElseThrow(() -> new EntityNotFoundException("Admin tidak ditemukan"));

        return GenericRes.success(admin);
    }

    @Override
    public GenericRes<Admin> updateMyAdmin(Authentication authentication, Admin adminUpdate) {
        String email = authentication.getName();
        User currentUser = userRepo.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("User tidak ditemukan"));

        Admin admin = adminRepo.findById(currentUser.getId())
                .orElseThrow(() -> new EntityNotFoundException("Admin tidak ditemukan"));

        admin.setLastLogin(LocalDateTime.now());

        return GenericRes.success(adminRepo.save(admin));
    }
}
