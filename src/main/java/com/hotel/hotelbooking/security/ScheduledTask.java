package com.hotel.hotelbooking.security;

import java.time.LocalDateTime;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.hotel.hotelbooking.repository.ResetPassRepo;
import com.hotel.hotelbooking.service.PemesananServ;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class ScheduledTask {
    private final ResetPassRepo resetPassRepo;

    private final PemesananServ pemesananServ;
    
    @Scheduled(cron = "0 0 * * * *") 
    public void cleanupExpiredTokens() {
        try {
            int deletedCount = resetPassRepo.deleteExpiredTokens(LocalDateTime.now());
            log.info("Deleted {} expired reset tokens", deletedCount);
        } catch (Exception e) {
            log.error("Error cleaning up expired tokens: {}", e.getMessage());
        }
    }
    @Scheduled(cron = "0 0 * * * *")  
    public void autoUpdateBookingStatus() {
        try {
            int updated = pemesananServ.updateExpiredBookings();
            if (updated > 0) {
                log.info("Auto-update booking status: {} pemesanan diperbarui", updated);
            }
        } catch (Exception e) {
            log.error("Error saat update status booking otomatis: {}", e.getMessage());
        }
    }
}
