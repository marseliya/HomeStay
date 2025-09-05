// package com.hotel.hotelbooking.dto.res;

// import java.time.LocalDate;

// import com.hotel.hotelbooking.model.Pemesanan;
// import com.hotel.hotelbooking.model.StatusPemesanan;

// import lombok.Data;

// @Data
// public class PemesananResponse {
//     private Long id;
//     private LocalDate tanggalMulai;
//     private LocalDate tanggalSelesai;
//     private double totalHarga;
//     private StatusPemesanan status;
//     private Long userId; // Hanya kirim ID saja
//     private Long hotelId;
    
//     public static PemesananResponse fromEntity(Pemesanan pemesanan) {
//         PemesananResponse response = new PemesananResponse();
//         response.setId(pemesanan.getId());
//         response.setTanggalMulai(pemesanan.getTanggalMulai());
//         response.setTanggalSelesai(pemesanan.getTanggalSelesai());
//         response.setTotalHarga(pemesanan.getTotalHarga());
//         response.setStatus(pemesanan.getStatus());
//         response.setUserId(pemesanan.getUser() != null ? pemesanan.getUser().getId() : null);
//         response.setHotelId(pemesanan.getHotel() != null ? pemesanan.getHotel().getId() : null);
//         return response;
//     }
// }