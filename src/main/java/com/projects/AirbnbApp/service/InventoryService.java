package com.projects.AirbnbApp.service;

import com.projects.AirbnbApp.dto.*;
import com.projects.AirbnbApp.entity.Room;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;

public interface InventoryService {

    void initializeRoomForAYear(Room room);

    void deleteAllInventories(Room room);

    Page<HotelPriceDTO> searchHotels(HotelSearchRequestDTO hotelSearchRequestDTO);


    List<InventoryDTO> getAllInventoryByRoom(Long roomId);

    InventoryRequestDTO updateInventory(Long roomId, InventoryRequestDTO inventoryRequestDTO);
}
