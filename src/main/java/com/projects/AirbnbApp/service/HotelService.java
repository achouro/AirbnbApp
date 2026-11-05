package com.projects.AirbnbApp.service;

import com.projects.AirbnbApp.dto.HotelDTO;
import com.projects.AirbnbApp.dto.HotelInfoDTO;
import com.projects.AirbnbApp.entity.Hotel;

import java.util.List;

public interface HotelService {

    HotelDTO createNewHotel(HotelDTO hotelDTO);

    HotelDTO getHotelById(Long id);

    HotelInfoDTO getHotelInfoById(Long hotelId);

    HotelDTO updateHotelById(Long id, HotelDTO hotelDTO);

    void deleteHotelById(Long id);

    void activateHotel(Long hotelID);


    List<HotelDTO> getAllHotels();
}
