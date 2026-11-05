package com.projects.AirbnbApp.dto;

import com.projects.AirbnbApp.entity.Hotel;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class RoomDTO {

    private Long id;



    private String type;

    private BigDecimal basePrice;

    private Integer totalCount;

    private Integer capacity;

    private HotelDTO hotel;

}
