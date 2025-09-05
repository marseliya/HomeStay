package com.hotel.hotelbooking.model;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "pemesanan")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Pemesanan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate tanggalMulai;
    private LocalDate tanggalSelesai;
    private double totalHarga;
    private double jumlahDibayar;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    private StatusPemesanan status = StatusPemesanan.MENUNGGU;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "hotel_id")
    private Hotel hotel;

    @Transient
    @JsonProperty("sisaBayar")
    public double getSisaBayar() {
        return totalHarga - jumlahDibayar;
    }
}
