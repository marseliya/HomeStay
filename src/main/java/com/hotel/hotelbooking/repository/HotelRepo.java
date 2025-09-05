package com.hotel.hotelbooking.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hotel.hotelbooking.model.Hotel;

public interface HotelRepo extends JpaRepository<Hotel, Long>{
    Optional<Hotel> findByNamaHotel(String namaHotel);

}
