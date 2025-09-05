package com.hotel.hotelbooking.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hotel.hotelbooking.dto.AuthRegReq;
import com.hotel.hotelbooking.dto.AuthReq;
import com.hotel.hotelbooking.dto.AuthRes;
import com.hotel.hotelbooking.dto.res.GenericRes;
import com.hotel.hotelbooking.service.AuthServ;
import com.hotel.hotelbooking.service.EmailServ;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthCtrl {

    private final AuthServ authServ;
    private final EmailServ emailServ;

    // === Register & Login ===
    @PostMapping("/regis")
    public ResponseEntity<?> register(@RequestBody AuthRegReq request) {
        try {
            log.info("Received registration request for email: {}", request.getEmail());
            log.info("Request details - Nama: {}, Email: {}", request.getName(), request.getEmail());
            AuthRes authRes = authServ.register(request);
            
            String token = authRes.getToken();
            String link = "http://localhost:8080/api/auth/verify?token=" + token;

            log.info("Mengirim email verifikasi ke: {}", request.getEmail());
            log.info("Verification link: {}", link);
            emailServ.sendVerificationEmail(request.getEmail(), link);

            log.info("Registration successful for: {}", request.getEmail());
            return ResponseEntity.ok(GenericRes.success("Registrasi berhasil, silakan cek email untuk verifikasi akun."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                GenericRes.error("Registrasi gagal: " + e.getMessage())
            );
        }
    }


    @PostMapping("/login")
    public AuthRes login(@RequestBody AuthReq request) {
        return authServ.login(request);
    }

    @GetMapping("/verify")
    public String verifyAccount(@RequestParam String token) {
        boolean success = authServ.verifyAccount(token);
        return success ? "Akun berhasil diverifikasi" : "Token tidak valid";
    }

    // === HTML Pages ===
    @GetMapping("/regis-page")  
    public String showRegisterPage() {
        return "regis"; 
    }

    @GetMapping("/login-page")
    public String showLoginPage() {
        return "login"; 
    }
}

