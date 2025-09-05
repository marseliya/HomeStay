package com.hotel.hotelbooking.repository;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.hotel.hotelbooking.model.ResetPass;

import jakarta.transaction.Transactional;

public interface ResetPassRepo extends JpaRepository<ResetPass, Long> {
    Optional<ResetPass> findByToken(String token);
    
    @Modifying
    @Transactional
    @Query("DELETE FROM ResetPass r WHERE r.user.id = :userId")
    int deleteByUserId(Long userId); 
    
    @Modifying
    @Transactional
    @Query("DELETE FROM ResetPass r WHERE r.expiryDate < :now")
    int deleteExpiredTokens(LocalDateTime now); 
}