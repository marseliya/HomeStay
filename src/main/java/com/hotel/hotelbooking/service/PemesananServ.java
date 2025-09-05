package com.hotel.hotelbooking.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hotel.hotelbooking.model.Hotel;
import com.hotel.hotelbooking.model.Pemesanan;
import com.hotel.hotelbooking.model.StatusPemesanan;
import com.hotel.hotelbooking.model.User;
import com.hotel.hotelbooking.repository.HotelRepo;
import com.hotel.hotelbooking.repository.PemesananRepo;
import com.hotel.hotelbooking.repository.UserRepo;

@Service
public class PemesananServ {

    @Autowired
    private PemesananRepo pemesananRepo;

    @Autowired
    private HotelRepo hotelRepo;

    @Autowired
    private UserRepo userRepo;

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));
    }

    public Pemesanan createPemesanan(LocalDate tanggalMulai, LocalDate tanggalSelesai,
            Long hotelId, Integer jumlahTamu, Double jumlahUangDibayar,
            Authentication authentication) {

        User user = getCurrentUser();

        Hotel hotel = hotelRepo.findById(hotelId)
                .orElseThrow(() -> new RuntimeException("Hotel tidak ditemukan"));

        long jumlahMalam = ChronoUnit.DAYS.between(tanggalMulai, tanggalSelesai);
        double totalHarga = hotel.getHargaPerMalam() * jumlahMalam * jumlahTamu;
        double minimalPembayaran = totalHarga * 0.2;

        if (jumlahUangDibayar < minimalPembayaran) {
            throw new RuntimeException("Pembayaran minimal 20% dari total harga. Minimal: Rp " + minimalPembayaran);
        }

        Pemesanan pemesanan = Pemesanan.builder()
                .tanggalMulai(tanggalMulai)
                .tanggalSelesai(tanggalSelesai)
                .totalHarga(totalHarga)
                .user(user)
                .hotel(hotel)
                .jumlahDibayar(jumlahUangDibayar)
                .status(StatusPemesanan.MENUNGGU)                
                .build();

        return pemesananRepo.save(pemesanan);
    }

    public Pemesanan prosesPembayaran(Long pemesananId, Double jumlahBayar, Authentication authentication) {
        Pemesanan pemesanan = pemesananRepo.findById(pemesananId)
                .orElseThrow(() -> new RuntimeException("Pemesanan tidak ditemukan"));

        User user = getCurrentUser();

        if (!pemesanan.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Anda tidak memiliki akses ke pemesanan ini");
        }

        double totalDibayar = pemesanan.getJumlahDibayar() + jumlahBayar;
        double minimalPembayaran = pemesanan.getTotalHarga() * 0.2;

        if (totalDibayar < minimalPembayaran) {
            throw new RuntimeException("Pembayaran minimal 20% dari total harga. Minimal: Rp " + minimalPembayaran);
        }

        pemesanan.setJumlahDibayar(totalDibayar);

        if (totalDibayar >= minimalPembayaran && pemesanan.getStatus() == StatusPemesanan.MENUNGGU) {
            pemesanan.setStatus(StatusPemesanan.AKTIF);
        }

        return pemesananRepo.save(pemesanan);
    }

    public Pemesanan updateTanggalPemesanan(Long id, LocalDate mulai, LocalDate selesai,
            Authentication authentication) {
        Pemesanan pemesanan = pemesananRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Pemesanan tidak ditemukan"));

        User currentUser = getCurrentUser();

        if (!pemesanan.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Anda tidak memiliki akses ke pemesanan ini");
        }

        if (pemesanan.getStatus() != StatusPemesanan.AKTIF) {
            throw new RuntimeException("Hanya pemesanan dengan status AKTIF yang dapat diupdate");
        }

        if (mulai.isAfter(selesai) || mulai.isEqual(selesai)) {
            throw new RuntimeException("Tanggal check-out harus setelah tanggal check-in");
        }

        if (mulai.isBefore(LocalDate.now())) {
            throw new RuntimeException("Tanggal check-in tidak boleh di masa lalu");
        }

        long jumlahHari = ChronoUnit.DAYS.between(mulai, selesai);
        double totalHarga = pemesanan.getHotel().getHargaPerMalam() * jumlahHari;

        pemesanan.setTanggalMulai(mulai);
        pemesanan.setTanggalSelesai(selesai);
        pemesanan.setTotalHarga(totalHarga);

        return pemesananRepo.save(pemesanan);
    }

    @Transactional
    public Pemesanan cancelPemesanan(Long id, Authentication authentication) {
        Pemesanan pemesanan = pemesananRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Pemesanan tidak ditemukan"));

        User currentUser = getCurrentUser();

        if (!pemesanan.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Anda tidak memiliki akses ke pemesanan ini");
        }

        pemesanan.setStatus(StatusPemesanan.DIBATALKAN);

        Hotel hotel = pemesanan.getHotel();
        hotel.setTersedia(true);
        hotelRepo.save(hotel);

        return pemesananRepo.save(pemesanan);
    }

    public List<Pemesanan> getAllPemesanan() {
        return pemesananRepo.findAll();
    }

    public Pemesanan getOnePemesanan(Long id) {
        return pemesananRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Pemesanan dengan id " + id + " tidak ditemukan"));
    }

    @Transactional
    public int updateExpiredBookings() {
        LocalDate today = LocalDate.now();
        List<Pemesanan> expiredBookings = pemesananRepo.findExpiredBookings(today);
        int updatedCount = 0;

        for (Pemesanan p : expiredBookings) {
            if (p.getJumlahDibayar() >= p.getTotalHarga()) {
                p.setStatus(StatusPemesanan.SELESAI);
            } else {
                p.setStatus(StatusPemesanan.DIBATALKAN);
            }
            pemesananRepo.save(p);
            updatedCount++;
        }
        return updatedCount;
    }

    public List<Pemesanan> getLaporan() {
        return pemesananRepo.findByStatusIn(
            Arrays.asList(StatusPemesanan.SELESAI, StatusPemesanan.DIBATALKAN)
        );
    }
    

    

}
