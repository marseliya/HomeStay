package com.hotel.hotelbooking.controller;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hotel.hotelbooking.dto.req.ResetPassConfirm;
import com.hotel.hotelbooking.dto.req.ResetPassReq;
import com.hotel.hotelbooking.dto.res.GenericRes;
import com.hotel.hotelbooking.model.ResetPass;
import com.hotel.hotelbooking.model.User;
import com.hotel.hotelbooking.repository.ResetPassRepo;
import com.hotel.hotelbooking.repository.UserRepo;
import com.hotel.hotelbooking.service.ResetPassServ;

import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j

@RestController
@RequestMapping("/api/auth/reset-pass")
@PreAuthorize("hasRole('USER')")
@RequiredArgsConstructor
public class ResetPassCtrl {
    private final ResetPassServ resetPassServ;
    private final ResetPassRepo resetPassRepo;
    private final UserRepo userRepo;

    @GetMapping("/validate")
    public GenericRes<Boolean> validateToken(@RequestParam String token) {
        try {
            ResetPass tokenEntity = resetPassRepo.findByToken(token)
                    .orElseThrow(() -> new RuntimeException("Token tidak valid"));
            
            if (tokenEntity.getExpiryDate().isBefore(LocalDateTime.now())) {
                return GenericRes.<Boolean>builder()
                        .success(false)
                        .message("Token expired")
                        .data(false)
                        .build();
            }
            
            return GenericRes.<Boolean>builder()
                    .success(true)
                    .data(true)
                    .build();
                    
        } catch (Exception e) {
            return GenericRes.<Boolean>builder()
                    .success(false)
                    .message("Token tidak valid")
                    .data(false)
                    .build();
        }
    }

    @PostMapping("/req")
    public GenericRes<String> requestReset(@RequestBody ResetPassReq req) {
        try {
            log.info("Reset password request for email: {}", req.getEmail());
        
            Optional<User> userOpt = userRepo.findByEmail(req.getEmail());
            if (userOpt.isEmpty()) {
                log.warn("Email not found: {}", req.getEmail());
                return GenericRes.<String>builder()
                        .success(false)
                        .message("Email tidak ditemukan")
                        .build();
            }
            
            log.info("Email found, sending reset link to: {}", req.getEmail());
            
            resetPassServ.requestReset(req);
            return GenericRes.<String>builder()
                    .success(true)
                    .data("Link reset password telah dikirim ke email")
                    .build();
                    
        } catch (MessagingException e) {
            log.error("Failed to send reset email: {}", e.getMessage());
            return GenericRes.<String>builder()
                    .success(false)
                    .message("Gagal mengirim email reset")
                    .build();
        } catch (Exception e) {
            log.error("Unexpected error: {}", e.getMessage());
            return GenericRes.<String>builder()
                    .success(false)
                    .message("Terjadi kesalahan sistem")
                    .build();
        }
    }

    @PostMapping("/confirm")
    public GenericRes<String> confirmReset(@RequestBody ResetPassConfirm req) {
        try {
            if (req.getNewPassword() == null || req.getNewPassword().length() < 8) {
                return GenericRes.<String>builder()
                        .success(false)
                        .message("Password minimal 8 karakter")
                        .build();
            }
            
            resetPassServ.confirmReset(req);
            return GenericRes.<String>builder()
                    .success(true)
                    .data("Password berhasil direset")
                    .build();
                    
        } catch (RuntimeException e) {
            return GenericRes.<String>builder()
                    .success(false)
                    .message(e.getMessage())
                    .build();
        } catch (Exception e) {
            log.error("Unexpected error in confirmReset: {}", e.getMessage());
            return GenericRes.<String>builder()
                    .success(false)
                    .message("Terjadi kesalahan sistem")
                    .build();
        }
    }


}


