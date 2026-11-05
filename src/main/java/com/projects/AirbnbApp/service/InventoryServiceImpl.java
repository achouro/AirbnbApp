package com.projects.AirbnbApp.service;

import com.projects.AirbnbApp.dto.*;
import com.projects.AirbnbApp.entity.Inventory;
import com.projects.AirbnbApp.entity.Room;
import com.projects.AirbnbApp.entity.User;
import com.projects.AirbnbApp.exception.ResourceNotFoundException;
import com.projects.AirbnbApp.repository.HotelMinPriceRepository;
import com.projects.AirbnbApp.repository.InventoryRepository;
import com.projects.AirbnbApp.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.projects.AirbnbApp.util.AppUtils.getCurrentUser;

@Service
@Slf4j
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService{

    private final InventoryRepository inventoryRepository;
    private final RoomRepository roomRepository;

    private final ModelMapper modelMapper;
    private final HotelMinPriceRepository hotelMinPriceRepository;


    @Override
    public void initializeRoomForAYear(Room room){

        log.info("Initialising room with ID: "+room.getId());

        LocalDate today=LocalDate.now();

        LocalDate endDate=today.plusYears(1);

        for( ; !today.isAfter(endDate); today=today.plusDays(1)){

            Inventory inventory= Inventory.builder()
                    .hotel(room.getHotel())
                    .room(room)
                    .bookedCount(0)
                    .reservedCount(0)
                    .city(room.getHotel().getCity())
                    .date(today)
                    .price(room.getBasePrice())
                    .surgeFactor(BigDecimal.ONE)
                    .totalCount(room.getTotalCount())
                    .closed(false)
                    . build();

            inventoryRepository.save(inventory);
        }


    }

    @Override
    public void deleteAllInventories(Room room){
        log.info("Deleting inventory of room with ID: "+room.getId() );

        inventoryRepository.deleteByRoom( room);

        //LocalDate today=LocalDate.now();
        //inventoryRepository.deleteByDateAfterAndRoom(today, room);

    }

    @Override
    public Page<HotelPriceDTO> searchHotels(HotelSearchRequestDTO hotelSearchRequestDTO){

        log.info("Searching Hotels for: {} between {} and {}", hotelSearchRequestDTO.getCity(), hotelSearchRequestDTO.getStartDate(), hotelSearchRequestDTO.getEndDate());

        long dateCount= ChronoUnit.DAYS.between(hotelSearchRequestDTO.getStartDate(), hotelSearchRequestDTO.getEndDate()) +1;

        Pageable pageable= PageRequest.of(hotelSearchRequestDTO.getPage(), hotelSearchRequestDTO.getSize());

        Page<HotelPriceDTO> hotelPage=hotelMinPriceRepository.findHotelsWithAvailableInventory(hotelSearchRequestDTO.getCity(),
                                                                                    hotelSearchRequestDTO.getStartDate(),
                                                                                    hotelSearchRequestDTO.getEndDate(),
                                                                                    //hotelSearchRequestDTO.getRoomsCount(),
                                                                                    //dateCount,
                                                                                     pageable);

        return hotelPage;

        //return hotelPage.map((hotel)->modelMapper.map(hotel, HotelPriceDTO.classDTO.class));

    }

    @Override
    public List<InventoryDTO> getAllInventoryByRoom(Long roomId) {
        log.info("Getting All inventory by room for room with id: {}", roomId);
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: "+roomId));

        User user = getCurrentUser();
        if(!user.getId().equals(room.getHotel().getOwner().getId())) throw new AccessDeniedException("You are not the owner of room with id: "+roomId);

        return inventoryRepository.findByRoomOrderByDate(room).stream()
                .map((element) -> modelMapper.map(element,
                        InventoryDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public InventoryRequestDTO updateInventory(Long roomId, InventoryRequestDTO inventoryRequestDTO) {
        log.info("Updating All inventory by room for room with id: {} between date range: {} - {}", roomId,
                inventoryRequestDTO.getStartDate(), inventoryRequestDTO.getEndDate());

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + roomId));

        User user = getCurrentUser();
        if (!user.getId().equals(room.getHotel().getOwner().getId()))
            throw new AccessDeniedException("You are not the owner of room with id: " + roomId);

        inventoryRepository.getInventoryAndLockBeforeUpdate(roomId, inventoryRequestDTO.getStartDate(),
                inventoryRequestDTO.getEndDate());

        inventoryRepository.updateInventory(roomId, inventoryRequestDTO.getStartDate(),
                inventoryRequestDTO.getEndDate(), inventoryRequestDTO.getClosed(),
                inventoryRequestDTO.getSurgeFactor());


        return inventoryRequestDTO;
    }


}
