package com.projects.AirbnbApp.service;

import com.projects.AirbnbApp.dto.RoomDTO;

import java.util.List;

public interface RoomService {

    RoomDTO createNewRoom(Long hotelID , RoomDTO roomDTO);

    RoomDTO getRoomById(Long roomID);

    List<RoomDTO> getAllRoomsInHotel(Long hotelID);

    void deleteRoomById(Long roomID);




}
