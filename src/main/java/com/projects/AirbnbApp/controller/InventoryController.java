package com.projects.AirbnbApp.controller;

import com.projects.AirbnbApp.dto.HotelDTO;
import com.projects.AirbnbApp.dto.InventoryDTO;
import com.projects.AirbnbApp.dto.InventoryRequestDTO;
import com.projects.AirbnbApp.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/admin/inventory")
@RequiredArgsConstructor
@Slf4j
public class InventoryController {

    private final InventoryService inventoryService;


    @GetMapping("/rooms/{roomId}")
    public ResponseEntity<List<InventoryDTO>> getAllInventoryByRoom(@PathVariable Long roomId){

        List<InventoryDTO> inventoryDTOList= inventoryService.getAllInventoryByRoom(roomId);

        return ResponseEntity.ok(inventoryDTOList);

    }

    @PatchMapping("/rooms/{roomId}")

    public ResponseEntity<InventoryRequestDTO> updateInventory(@PathVariable Long roomId, @RequestBody InventoryRequestDTO inventoryRequestDTO){

        InventoryRequestDTO inventoryDTO= inventoryService.updateInventory(roomId, inventoryRequestDTO);

        return ResponseEntity.ok(inventoryDTO);

    }

}
