package com.hotel.hotelbooking.service;

import com.hotel.hotelbooking.dto.res.GenericRes;
import com.hotel.hotelbooking.dto.res.PageRes;
import com.hotel.hotelbooking.model.Hotel;

public interface HotelServ {
    GenericRes<Hotel> create(Hotel hotel);
    GenericRes<Hotel> update(Long id, Hotel hotel);
    GenericRes<String> delete(Long id);
    GenericRes<Hotel> findById(Long id);
    GenericRes<Hotel> findByNamaHotel(String namaHotel);
    PageRes<Hotel> findAll(int page, int size);

}
