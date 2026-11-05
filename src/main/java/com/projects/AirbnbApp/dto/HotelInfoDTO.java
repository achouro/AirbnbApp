package com.projects.AirbnbApp.dto;

import com.projects.AirbnbApp.entity.Room;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class HotelInfoDTO {

    private HotelDTO hotel;
    private List<RoomDTO> rooms;
}
