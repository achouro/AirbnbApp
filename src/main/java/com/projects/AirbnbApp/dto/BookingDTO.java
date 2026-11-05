package com.projects.AirbnbApp.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.projects.AirbnbApp.entity.Guest;
import com.projects.AirbnbApp.entity.enums.BookingStatus;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Data
public class BookingDTO {

    private Long id;

    private Integer roomsCount;

    private LocalDate checkInDate;

    private LocalDate checkOutDate;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private BookingStatus bookingStatus;

    //@JsonIgnore
    private Set<Guest> guests;

//    private Hotel hotel;
//
//    private Room room;
//
//    private User user;


}
