package com.hotel.hotelbooking.service.impl;

import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.hotel.hotelbooking.dto.res.GenericRes;
import com.hotel.hotelbooking.dto.res.PageRes;
import com.hotel.hotelbooking.model.Role;
import com.hotel.hotelbooking.model.User;
import com.hotel.hotelbooking.repository.UserRepo;
import com.hotel.hotelbooking.service.UserServ;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServImpl implements UserServ {

    private final UserRepo userRepo; 

    @Override
    public GenericRes<String> deleteUser(Long id) {
        User existing = userRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User tidak ditemukan"));

        if (existing.getRole() == Role.ADMIN) {
            return GenericRes.error("User dengan role ADMIN tidak bisa dihapus");
        }

        userRepo.delete(existing);
        return GenericRes.success("User berhasil dihapus");
    }

    @Override
    public GenericRes<User> findById(Long id) {
        return userRepo.findById(id)
                .map(GenericRes::success)
                .orElse(GenericRes.error("User tidak ditemukan"));
    }

    @Override
    public PageRes<User> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<User> userPage = userRepo.findAll(pageable);
        
        PageRes<User> response = new PageRes<>();
        response.setSuccess(true);
        response.setContent(userPage.getContent());
        response.setTotalPages(userPage.getTotalPages());
        response.setTotalElements(userPage.getTotalElements());
        
        return response;
    }

    @Override
    public GenericRes<User> getCurrentUser(Authentication authentication) {
        String email = authentication.getName();
        User currentUser = userRepo.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("User tidak ditemukan"));

        User safeUser = new User();
        safeUser.setId(currentUser.getId());
        safeUser.setName(currentUser.getName());
        safeUser.setEmail(currentUser.getEmail());
        safeUser.setRole(currentUser.getRole());
        safeUser.setVerified(currentUser.isVerified());
        safeUser.setCreatedAt(currentUser.getCreatedAt());

        return GenericRes.success(safeUser);
    }

    @Override
    public GenericRes<User> updateSelfPartial(String email, Map<String, Object> updates) {
        User user = userRepo.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (updates.containsKey("name")) {
            user.setName((String) updates.get("name"));
        }
        if (updates.containsKey("email")) {
            user.setEmail((String) updates.get("email"));
        }
        
        user = userRepo.save(user);
        return GenericRes.success(user);
    }


    @Override
    public GenericRes<String> deleteSelf(String email) {
        User existing = userRepo.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("User tidak ditemukan"));

        if (existing.getRole() == Role.ADMIN) {
            return GenericRes.error("Admin tidak bisa menghapus akunnya sendiri");
        }

        userRepo.delete(existing);
        return GenericRes.success("Akun anda berhasil dihapus");
    }
}
