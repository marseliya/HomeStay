package com.hotel.hotelbooking.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.hotel.hotelbooking.dto.req.ResetPassConfirm;
import com.hotel.hotelbooking.dto.req.ResetPassReq;
import com.hotel.hotelbooking.model.ResetPass;
import com.hotel.hotelbooking.model.User;
import com.hotel.hotelbooking.repository.ResetPassRepo;
import com.hotel.hotelbooking.repository.UserRepo;

import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResetPassServ {
    
    private final UserRepo userRepo;
    private final ResetPassRepo resetPassRepo;
    private final EmailServ emailServ;
    private final PasswordEncoder passwordEncoder;


    public void requestReset(ResetPassReq req) throws MessagingException {
        User user = userRepo.findByEmail(req.getEmail())
                .orElseThrow(() -> new RuntimeException("Email tidak ditemukan"));
    
        log.info("User found: {} - {}", user.getId(), user.getEmail());
        int deletedCount = resetPassRepo.deleteByUserId(user.getId());
        log.info("Deleted {} old tokens", deletedCount);
                
        String token = UUID.randomUUID().toString();
        LocalDateTime expiry = LocalDateTime.now().plusMinutes(30);

        log.info("Generated token: {}", token);
        log.info("Token expiry: {}", expiry);
    
        ResetPass resetToken = ResetPass.builder()
                .token(token)
                .user(user)
                .expiryDate(expiry)
                .build();
    
        resetPassRepo.save(resetToken);
        
        String resetLink = "http://127.0.0.1:5500/src/main/resources/templates/html/reset-pass.html?token=" + token;     

        log.info("Reset link: {}", resetLink);

        log.info("Sending email to: {}", user.getEmail());
        
        String html = "<!DOCTYPE html>"
                + "<html>"
                + "<head><meta charset='UTF-8'></head>"
                + "<body style='font-family: Arial, sans-serif; line-height: 1.6;'>"
                + "<div style='max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #ddd; border-radius: 8px;'>"
                + "<h2 style='color: #00a699; text-align: center;'>Reset Password - Homestay</h2>"
                + "<p>Halo <strong>" + user.getName() + "</strong>,</p>"
                + "<p>Kami menerima permintaan reset password untuk akun Anda. Klik tombol berikut untuk melanjutkan:</p>"
                + "<p style='text-align: center; margin: 30px 0;'>"
                + "<a href='" + resetLink + "' style='background-color: #00a699; color: white; padding: 12px 24px; text-decoration: none; border-radius: 4px; display: inline-block; font-weight: bold;'>Reset Password</a>"
                + "</p>"
                + "<p>Atau copy paste link berikut di browser Anda:</p>"
                + "<p style='word-break: break-all; background-color: #f5f5f5; padding: 10px; border-radius: 4px;'>" + resetLink + "</p>"
                + "<p>Link ini hanya berlaku <strong>30 menit</strong>. Jika Anda tidak merasa meminta reset password, silakan abaikan email ini.</p>"
                + "<hr style='border: none; border-top: 1px solid #eee; margin: 20px 0;'>"
                + "<p style='font-size: 12px; color: #777;'>Email ini dikirim secara otomatis, mohon tidak membalas email ini.</p>"
                + "</div>"
                + "</body>"
                + "</html>";
    
        emailServ.sendHtmlEmail(user.getEmail(), "Reset Password - Homestay", html);
    }

    public void confirmReset(ResetPassConfirm req) {
        ResetPass tokenEntity = resetPassRepo.findByToken(req.getToken())
                .orElseThrow(() -> new RuntimeException("Token tidak valid"));
                if (tokenEntity.getExpiryDate().isBefore(LocalDateTime.now())) {
                    throw new RuntimeException("Token expired");
                }
        
                User user = tokenEntity.getUser();
                user.setPassword(passwordEncoder.encode(req.getNewPassword()));
                userRepo.save(user);
                
                resetPassRepo.delete(tokenEntity);
            }
}


