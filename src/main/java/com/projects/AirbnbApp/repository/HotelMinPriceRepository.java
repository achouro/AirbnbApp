package com.projects.AirbnbApp.repository;


import com.projects.AirbnbApp.dto.HotelPriceDTO;
import com.projects.AirbnbApp.entity.Hotel;
import com.projects.AirbnbApp.entity.HotelMinPrice;
import com.projects.AirbnbApp.entity.Inventory;
import com.projects.AirbnbApp.entity.Room;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

//import java.lang.ScopedValue;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface HotelMinPriceRepository extends JpaRepository<HotelMinPrice, Long> {


    @Query("""
        SELECT  new com.projects.AirbnbApp.dto.HotelPriceDTO(i.hotel, AVG(i.price)) FROM HotelMinPrice i
        WHERE i.hotel.city=:city
            AND i.date BETWEEN :startDate AND :endDate
            AND i.hotel.isActive=true 
        GROUP BY i.hotel
        
    """)
    Page<HotelPriceDTO> findHotelsWithAvailableInventory(@Param("city") String city, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate,
                                                         //@Param("roomsCount") Integer roomsCount,
                                                         // @Param("dateCount") Long dateCount,
                                                         Pageable pageable);


    Optional<HotelMinPrice> findByHotelAndDate(Hotel hotel, LocalDate date);
}
