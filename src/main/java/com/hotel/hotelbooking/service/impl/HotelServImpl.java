package com.hotel.hotelbooking.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.hotel.hotelbooking.dto.res.GenericRes;
import com.hotel.hotelbooking.dto.res.PageRes;
import com.hotel.hotelbooking.model.Hotel;
import com.hotel.hotelbooking.repository.HotelRepo;
import com.hotel.hotelbooking.service.HotelServ;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HotelServImpl implements HotelServ {
    private final HotelRepo hotelRepo;

    @Override
    public GenericRes<Hotel> create(Hotel Hotel) {
        Hotel.setId(null);

        Hotel saved = hotelRepo.save(Hotel);
        return GenericRes.success(saved);
    }

    @Override
    public GenericRes<Hotel> update(Long id, Hotel hotel) {
        Hotel existing = hotelRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Hotel tidak ditemukan"));

        existing.setNamaHotel(hotel.getNamaHotel());
        existing.setDeskripsi(hotel.getDeskripsi());
        existing.setHargaPerMalam(hotel.getHargaPerMalam());
        existing.setKapasitas(hotel.getKapasitas());
        existing.setRating(hotel.getRating());
        existing.setGambarUrl(hotel.getGambarUrl());
        existing.setTersedia(hotel.isTersedia());

        Hotel updated = hotelRepo.save(existing);
        return GenericRes.success(updated);
    }

    @Override
    public GenericRes<String> delete(Long id) {
        Hotel existing = hotelRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Hotel tidak ditemukan"));

        hotelRepo.delete(existing);
        return GenericRes.success("Hotel berhasil dihapus");
    }

    @Override
    public GenericRes<Hotel> findById(Long id) {
        return hotelRepo.findById(id)
                .map(GenericRes::success)
                .orElse(GenericRes.error("Hotel tidak ditemukan"));
    }

    @Override
    public GenericRes<Hotel> findByNamaHotel(String namaHotel) {
        return hotelRepo.findByNamaHotel(namaHotel)
                .map(GenericRes::success)
                .orElse(GenericRes.error("Hotel tidak ditemukan"));
    }

    @Override
    public PageRes<Hotel> findAll(int page, int size) {
        Page<Hotel> HotelPage = hotelRepo.findAll(PageRequest.of(page, size));
        return PageRes.of(HotelPage);
    }
}
