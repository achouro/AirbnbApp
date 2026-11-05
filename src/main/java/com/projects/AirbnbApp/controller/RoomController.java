package com.projects.AirbnbApp.controller;

import com.projects.AirbnbApp.dto.HotelDTO;
import com.projects.AirbnbApp.dto.RoomDTO;
import com.projects.AirbnbApp.service.RoomService;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/hotels/{hotelId}/rooms")
@RequiredArgsConstructor
//@Slf4j
public class RoomController {

    private final RoomService roomService;

    @PostMapping
    public ResponseEntity<RoomDTO> createNewRoom(@PathVariable Long hotelId , @RequestBody RoomDTO roomDTO){

        //log.info("Attempt to create a new room in hotel with ID: " + hotelId);

        RoomDTO room= roomService.createNewRoom(hotelId, roomDTO);

        return new ResponseEntity<>(room, HttpStatus.CREATED);
    }
    @GetMapping
    public ResponseEntity<List<RoomDTO>> getAllRoomsInHotel(@PathVariable Long hotelId){

        return ResponseEntity.ok(roomService.getAllRoomsInHotel(hotelId));

    }

    @GetMapping("/{roomId}")
    public ResponseEntity<RoomDTO> getRoomById(@PathVariable Long roomId){

        RoomDTO roomDTO= roomService.getRoomById(roomId);

        return ResponseEntity.ok(roomDTO);

    }



    @DeleteMapping("/{roomId}")
    public ResponseEntity<Void> deleteRoomById(@PathVariable Long roomID){

        roomService.deleteRoomById(roomID);

        return ResponseEntity.noContent().build();

    }



}
