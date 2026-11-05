package com.projects.AirbnbApp.controller;


import com.projects.AirbnbApp.dto.HotelDTO;
import com.projects.AirbnbApp.dto.HotelInfoDTO;
import com.projects.AirbnbApp.dto.HotelPriceDTO;
import com.projects.AirbnbApp.dto.HotelSearchRequestDTO;
import com.projects.AirbnbApp.service.HotelService;
import com.projects.AirbnbApp.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/hotels")
@RequiredArgsConstructor
public class HotelBrowseController {

    private final InventoryService inventoryService;
    private final HotelService hotelService;

    @PostMapping("/search")
    public ResponseEntity<Page<HotelPriceDTO> > searchHotels(@RequestBody HotelSearchRequestDTO hotelSearchRequestDTO){

        var pages=inventoryService.searchHotels(hotelSearchRequestDTO);

        return ResponseEntity.ok(pages);

    }

    @GetMapping("/{hotelId}/info")
    public ResponseEntity<HotelInfoDTO> getHotelInfoById(@PathVariable Long hotelId){

        return ResponseEntity.ok(hotelService.getHotelInfoById(hotelId));

    }

}
