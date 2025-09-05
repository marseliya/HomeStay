package com.hotel.hotelbooking.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.hotel.hotelbooking.dto.res.GenericRes;
import com.hotel.hotelbooking.dto.res.PageRes;
import com.hotel.hotelbooking.model.Hotel;
import com.hotel.hotelbooking.service.HotelServ;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/hotel")
@RequiredArgsConstructor
public class HotelCtrl {
    private final HotelServ hotelServ;

    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public GenericRes<Hotel> create(@RequestBody Hotel Hotel) {
    return hotelServ.create(Hotel);
    }

    @PutMapping("/update/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public GenericRes<Hotel> update(@PathVariable Long id, @RequestBody Hotel Hotel) {
        return hotelServ.update(id, Hotel);
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public GenericRes<String> delete(@PathVariable Long id) {
        return hotelServ.delete(id);
    }

    // ===== USER & ADMIN =====
    @GetMapping("/findById/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public GenericRes<Hotel> findById(@PathVariable Long id) {
        return hotelServ.findById(id);
    }

    @GetMapping("/findByNamaHotel/{namaHotel}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public GenericRes<Hotel> findByNamaHotel(@PathVariable String namaHotel) {
        return hotelServ.findByNamaHotel(namaHotel);
    }

    @GetMapping("/findAll")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public PageRes<Hotel> findAll(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return hotelServ.findAll(page, size);
    }
}
