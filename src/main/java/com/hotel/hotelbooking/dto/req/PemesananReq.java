package com.hotel.hotelbooking.dto.req;

import java.time.LocalDate;

public class PemesananReq {
    private LocalDate tanggalMulai;
    private LocalDate tanggalSelesai;
    private Long hotelId;
    private int jumlahTamu;
    private Long userId;
    private Double jumlahUangDibayar;

    public Double getJumlahUangDibayar() {
        return jumlahUangDibayar;
    }
    public void setJumlahUangDibayar(Double jumlahUangDibayar) {
        this.jumlahUangDibayar = jumlahUangDibayar;
    }
    public int getJumlahTamu() {
        return jumlahTamu;
    }
    public void setJumlahTamu(int jumlahTamu) {
        this.jumlahTamu = jumlahTamu;
    }
    // Getter dan Setter
    public LocalDate getTanggalMulai() { return tanggalMulai; }
    public void setTanggalMulai(LocalDate tanggalMulai) { this.tanggalMulai = tanggalMulai; }
    
    public LocalDate getTanggalSelesai() { return tanggalSelesai; }
    public void setTanggalSelesai(LocalDate tanggalSelesai) { this.tanggalSelesai = tanggalSelesai; }
    
    public Long getHotelId() { return hotelId; }
    public void setHotelId(Long hotelId) { this.hotelId = hotelId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
}


