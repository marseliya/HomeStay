package com.hotel.hotelbooking.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hotel.hotelbooking.dto.req.ApiResponse;
import com.hotel.hotelbooking.dto.req.PembayaranReq;
import com.hotel.hotelbooking.dto.req.PemesananReq;
import com.hotel.hotelbooking.model.Pemesanan;
import com.hotel.hotelbooking.model.StatusPemesanan;
import com.hotel.hotelbooking.repository.PemesananRepo;
import com.hotel.hotelbooking.service.PemesananServ;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/pemesanan")
@RequiredArgsConstructor
public class PemesananCtrl {

    @Autowired
    private PemesananServ pemesananServ;

    @Autowired
    private PemesananRepo pemesananRepo;

    @PostMapping("/create")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> createPemesanan(@RequestBody PemesananReq request, Authentication authentication) {
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new ApiResponse(false, "Anda harus login terlebih dahulu", null));
            }

            Pemesanan pemesanan = pemesananServ.createPemesanan(
                    request.getTanggalMulai(),
                    request.getTanggalSelesai(),
                    request.getHotelId(),
                    request.getJumlahTamu(),
                    request.getJumlahUangDibayar(),
                    authentication);

            String message = pemesanan.getStatus() == StatusPemesanan.AKTIF
                    ? "Pemesanan berhasil dibuat! Status: AKTIF"
                    : "Pemesanan berhasil dibuat! Menunggu pembayaran lengkap.";

            return ResponseEntity.ok(new ApiResponse(true, message, pemesanan));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    @PutMapping("/{id}/pay")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> payPemesanan(
            @PathVariable Long id,
            @RequestBody PembayaranReq request,
            Authentication authentication) {
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new ApiResponse(false, "Anda harus login terlebih dahulu", null));
            }

            if (request.getJumlahBayar() == null || request.getJumlahBayar() <= 0) {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse(false, "jumlahBayar harus lebih besar dari 0", null));
            }

            Pemesanan updated = pemesananServ.prosesPembayaran(id, request.getJumlahBayar(), authentication);

            String msg = updated.getStatus() == StatusPemesanan.AKTIF
                    ? "Pembayaran berhasil, status AKTIF"
                    : "Pembayaran berhasil, status MENUNGGU";

            return ResponseEntity.ok(new ApiResponse(true, msg, updated));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    @GetMapping("/admin/findAll")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAllPemesanan() {
        try {
            List<Pemesanan> semuaPemesanan = pemesananServ.getAllPemesanan();
            return ResponseEntity.ok(new ApiResponse(true, "Semua data pemesanan berhasil diambil", semuaPemesanan));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    @GetMapping("/admin/findById/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getOnePemesanan(@PathVariable Long id) {
        try {
            Pemesanan satuPemesanan = pemesananServ.getOnePemesanan(id);
            return ResponseEntity.ok(new ApiResponse(true, "Data pemesanan berhasil diambil", satuPemesanan));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    @PutMapping("/cancel/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> cancelPemesanan(@PathVariable Long id, Authentication authentication) {
        try {
            Pemesanan pemesanan = pemesananServ.cancelPemesanan(id, authentication);
            return ResponseEntity.ok(new ApiResponse(true, "Pemesanan berhasil dibatalkan", pemesanan));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage(), null));
        }
    }


}
