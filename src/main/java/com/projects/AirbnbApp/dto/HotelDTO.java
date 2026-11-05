package com.projects.AirbnbApp.dto;

import com.projects.AirbnbApp.entity.HotelContactInfo;
import com.projects.AirbnbApp.entity.Room;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class HotelDTO {

    private Long id;

    private String name;

    private String city;

    private String[] photos;

    private String[] ameneties;

    private HotelContactInfo contactInfo;

    private Boolean isActive;



}
