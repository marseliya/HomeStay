package com.hotel.hotelbooking.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hotel.hotelbooking.dto.res.GenericRes;
import com.hotel.hotelbooking.model.Pemesanan;
import com.hotel.hotelbooking.model.StatusPemesanan;
import com.hotel.hotelbooking.repository.PemesananRepo;
import com.hotel.hotelbooking.service.LaporanServ;
import com.hotel.hotelbooking.service.PemesananServ;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class LaporanCtrl {

    private final LaporanServ laporanServ;
    private final PemesananRepo pemesananRepo;
    private final PemesananServ pemesananServ;

    @GetMapping("/api/laporan")
    @PreAuthorize("hasRole('ADMIN')")
    public GenericRes<List<Pemesanan>> getLaporan() {
        List<Pemesanan> laporan = pemesananServ.getLaporan();
        return GenericRes.success(laporan);
    }

    @GetMapping("/api/laporan/download")
    @PreAuthorize("hasRole('ADMIN')")
    public void downloadLaporan(HttpServletResponse response) throws IOException {
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=laporan.pdf");

        List<Pemesanan> data = pemesananRepo.findByStatusIn(
                List.of(StatusPemesanan.SELESAI, StatusPemesanan.DIBATALKAN));

        laporanServ.exportLaporan(response, data);
    }
}
