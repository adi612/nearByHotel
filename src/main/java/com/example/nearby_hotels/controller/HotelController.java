package com.example.nearby_hotels.controller;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.nearby_hotels.model.Hotel;
import com.example.nearby_hotels.service.HotelService;

import java.util.List;

@RestController
public class HotelController {

    private final HotelService hotelService;

    public HotelController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    @GetMapping("/api/hotels")
    public List<Hotel> getNearbyHotels(
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam(defaultValue = "1000") int radius) {
        return hotelService.getNearbyHotels(lat, lon, radius);
    }
}
