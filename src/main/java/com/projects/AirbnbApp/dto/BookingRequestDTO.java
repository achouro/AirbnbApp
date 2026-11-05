package com.projects.AirbnbApp.dto;

import com.projects.AirbnbApp.entity.Guest;
import com.projects.AirbnbApp.entity.enums.BookingStatus;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Data
public class BookingRequestDTO {


    private Long hotelId;

    private Long roomId;

    private Integer roomsCount;

    private LocalDate checkInDate;

    private LocalDate checkOutDate;




}

