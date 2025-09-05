package com.hotel.hotelbooking.service.impl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.hotel.hotelbooking.dto.AuthRegReq;
import com.hotel.hotelbooking.dto.AuthReq;
import com.hotel.hotelbooking.dto.AuthRes;
import com.hotel.hotelbooking.model.Role;
import com.hotel.hotelbooking.model.User;
import com.hotel.hotelbooking.repository.UserRepo;
import com.hotel.hotelbooking.security.JwtUtil;
import com.hotel.hotelbooking.service.AuthServ;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServImpl implements AuthServ {

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    public AuthRes register(AuthRegReq req) {
        if (userRepo.findByEmail(req.getEmail()).isPresent()) {
            throw new RuntimeException("Email sudah terdaftar");
        }

        User user = User.builder()
                .name(req.getName())
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .verified(false)
                .role(Role.USER) 
                .build();

        userRepo.save(user);

        String token = jwtUtil.generateToken(user.getEmail());
        return new AuthRes(token, user.getRole().name()); 
    }

    @Override
    public AuthRes login(AuthReq req) {
        User user = userRepo.findByEmail(req.getEmail())
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new RuntimeException("Password salah");
        }

        if (!user.isVerified()) {
            throw new RuntimeException("Akun belum diverifikasi");
        }

        String token = jwtUtil.generateToken(user.getEmail());
        return new AuthRes(token, user.getRole().name()); 
    }



    @Override
    public boolean verifyAccount(String token) {
        try {
            if (!jwtUtil.validateToken(token)) {
                return false;
            }
            
            String email = jwtUtil.extractEmail(token);
            User user = userRepo.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));
    
            user.setVerified(true);
            userRepo.save(user);
    
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
