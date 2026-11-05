package com.projects.AirbnbApp.service;


import com.projects.AirbnbApp.dto.HotelDTO;
import com.projects.AirbnbApp.dto.RoomDTO;
import com.projects.AirbnbApp.entity.Hotel;
import com.projects.AirbnbApp.entity.Room;
import com.projects.AirbnbApp.entity.User;
import com.projects.AirbnbApp.exception.ResourceNotFoundException;
import com.projects.AirbnbApp.exception.UnauthorizedException;
import com.projects.AirbnbApp.repository.HotelRepository;
import com.projects.AirbnbApp.repository.InventoryRepository;
import com.projects.AirbnbApp.repository.RoomRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor

public class RoomServiceImpl implements RoomService{


    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;

    private final InventoryRepository inventoryRepository;
    private final ModelMapper modelMapper;

    private final InventoryService inventoryService;



    @Override
    public RoomDTO createNewRoom(Long hotelID , RoomDTO roomDTO){

        log.info("Creating new room in hotel with ID: {}", hotelID);

        Hotel hotel= hotelRepository.findById(hotelID)
                .orElseThrow(()->new ResourceNotFoundException("Hotel not found with ID: "+hotelID));

        User user= (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if(!user.equals(hotel.getOwner())){ throw new UnauthorizedException("User is not owner of hotel with ID: "+hotelID );
        }


        Room room=modelMapper.map(roomDTO , Room.class);

        room.setHotel(hotel);

        room=roomRepository.save(room);

        //initialise rooms
        if(hotel.getIsActive()){
            inventoryService.initializeRoomForAYear(room);
        }

        return modelMapper.map(room, RoomDTO.class);


    }

    @Override
    public List<RoomDTO> getAllRoomsInHotel(Long hotelID){

        log.info("Creating new room in hotel with ID: {}", hotelID);

        Hotel hotel= hotelRepository.findById(hotelID)
                .orElseThrow(()->new ResourceNotFoundException("Hotel not found with ID: "+hotelID));

//        User user= (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
//
//        if(!user.equals(hotel.getOwner())){ throw new UnauthorizedException("User is not owner of hotel with ID: "+hotelID );
//        }

        return hotel.getRooms()
                .stream()
                .map((room)->modelMapper.map(room, RoomDTO.class))
                .collect(Collectors.toList());


    }

    @Override
    public RoomDTO getRoomById(Long roomID){

        log.info("Getting room with ID: {}", roomID);

        Room room= roomRepository.findById(roomID)
                .orElseThrow(()->new ResourceNotFoundException("Room not found with ID: "+roomID));

        return modelMapper.map(room, RoomDTO.class);


    }




    @Transactional
    @Override
    public void deleteRoomById(Long id){

        log.info("Deleting room with ID: {}", id);

        Room room= roomRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Room not found with ID: "+id));

        User user= (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Hotel hotel=room.getHotel();

        if(!user.equals(hotel.getOwner())){ throw new UnauthorizedException("User is not owner of hotel with ID: "+hotel.getId());}


        inventoryService.deleteAllInventories(room);

        roomRepository.deleteById(id);

    }


//
}
