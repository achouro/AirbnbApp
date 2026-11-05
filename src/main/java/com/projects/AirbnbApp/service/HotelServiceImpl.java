package com.projects.AirbnbApp.service;

import com.projects.AirbnbApp.dto.HotelDTO;
import com.projects.AirbnbApp.dto.HotelInfoDTO;
import com.projects.AirbnbApp.dto.RoomDTO;
import com.projects.AirbnbApp.entity.Hotel;
import com.projects.AirbnbApp.entity.Room;
import com.projects.AirbnbApp.entity.User;
import com.projects.AirbnbApp.exception.ResourceNotFoundException;
import com.projects.AirbnbApp.exception.UnauthorizedException;
import com.projects.AirbnbApp.repository.HotelRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.nio.file.ReadOnlyFileSystemException;
import java.util.List;
import java.util.stream.Collectors;

import static com.projects.AirbnbApp.util.AppUtils.getCurrentUser;

@Service
@Slf4j
@RequiredArgsConstructor
public class HotelServiceImpl implements HotelService{


    private final HotelRepository hotelRepository;

    private final ModelMapper modelMapper;
    private final InventoryService inventoryService;
    private final PricingUpdateService pricingUpdateService;

    @Override
    public HotelDTO createNewHotel(HotelDTO hotelDTO){

        log.info("Creating new hotel with name: {}", hotelDTO.getName());

        Hotel hotel=modelMapper.map(hotelDTO , Hotel.class);

        hotel.setIsActive(false);

        User user= (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        hotel.setOwner(user);


        hotel= hotelRepository.save(hotel);

        return modelMapper.map(hotel, HotelDTO.class);


    }

    @Override
    public HotelDTO getHotelById(Long id){

        log.info("Getting hotel with ID: {}", id);

        Hotel hotel= hotelRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Hotel not found with ID: "+id));


        User user= (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if(!user.equals(hotel.getOwner())){ throw new UnauthorizedException("User is not owner of hotel with ID: "+id );
        }

        return modelMapper.map(hotel , HotelDTO.class);

    }

    public HotelInfoDTO getHotelInfoById(Long hotelId){
        log.info("Getting hotel information with ID: {}", hotelId);

        Hotel hotel= hotelRepository.findById(hotelId)
                .orElseThrow(()->new ResourceNotFoundException("Hotel not found with ID: "+hotelId));

        List<RoomDTO> rooms=hotel.getRooms().stream()
                .map(room -> modelMapper.map(room, RoomDTO.class))
                .toList();

        HotelInfoDTO hotelInfo=new HotelInfoDTO(modelMapper.map(hotel, HotelDTO.class), rooms);


        return hotelInfo;

    }

    @Override
    public HotelDTO updateHotelById(Long id, HotelDTO hotelDTO){

        log.info("Updating hotel with ID: {}", id);

        Hotel hotel= hotelRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Hotel not found with ID: "+id));

        User user= (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if(!user.equals(hotel.getOwner())){ throw new UnauthorizedException("User is not owner of hotel with ID: "+id ); }


        modelMapper.map( hotelDTO, hotel);

        hotel.setId(id);

        hotel=hotelRepository.save(hotel);

       return modelMapper.map(hotel, HotelDTO.class);

    }

    @Transactional
    @Override
    public void deleteHotelById(Long id){

        log.info("Deleting hotel with ID: {}", id);

        Hotel hotel= hotelRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Hotel not found with ID: "+id));


        User user= (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if(!user.equals(hotel.getOwner())){ throw new UnauthorizedException("User is not owner of hotel with ID: "+id ); }


        hotelRepository.deleteById(id);

        //need to delete rooms
        for(Room room : hotel.getRooms()){
            inventoryService.deleteAllInventories(room);
        }

    }

    public void activateHotel(Long hotelID){

        log.info("Deleting hotel with ID: {}", hotelID);

        Hotel hotel= hotelRepository.findById(hotelID)
                .orElseThrow(()->new ResourceNotFoundException("Hotel not found with ID: "+hotelID));

        hotel.setIsActive(true);

        //activate rooms

        for(Room room :hotel.getRooms()){

            inventoryService.initializeRoomForAYear(room);
        }

        //injecting inital update service right after creating inventory
        pricingUpdateService.updateHotelPrices(hotel);

    }

    //extra
    @Override
    public List<HotelDTO> getAllHotels() {
        User user = getCurrentUser();
        log.info("Getting all hotels for the admin user with ID: {}", user.getId());
        List<Hotel> hotels = hotelRepository.findByOwner(user);

        return hotels
                .stream()
                .map((element) -> modelMapper.map(element, HotelDTO.class))
                .collect(Collectors.toList());
    }




}
