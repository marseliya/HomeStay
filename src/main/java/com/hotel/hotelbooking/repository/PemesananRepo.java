package com.hotel.hotelbooking.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hotel.hotelbooking.model.Hotel;
import com.hotel.hotelbooking.model.Pemesanan;
import com.hotel.hotelbooking.model.StatusPemesanan;
import com.hotel.hotelbooking.model.User;

@Repository
public interface PemesananRepo extends JpaRepository<Pemesanan, Long> {
    
    @EntityGraph(attributePaths = {"hotel"})
    List<Pemesanan> findByUser(User user);
    List<Pemesanan> findByUserAndStatus(User user, StatusPemesanan status);
    int countByHotelAndStatus(Hotel hotel, StatusPemesanan status);
    
    @Query("SELECT p FROM Pemesanan p LEFT JOIN FETCH p.user LEFT JOIN FETCH p.hotel")
    List<Pemesanan> findAllWithUserAndHotel();

    @Query("SELECT p FROM Pemesanan p WHERE p.tanggalSelesai < :today AND (p.status = 'AKTIF' OR p.status = 'MENUNGGU')")
    List<Pemesanan> findExpiredBookings(@Param("today") LocalDate today);

    List<Pemesanan> findByStatusIn(List<StatusPemesanan> statuses);

}