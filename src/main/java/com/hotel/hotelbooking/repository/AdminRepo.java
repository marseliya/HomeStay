package com.hotel.hotelbooking.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hotel.hotelbooking.model.Admin;

public interface AdminRepo extends JpaRepository<Admin, Long>{
    
}
