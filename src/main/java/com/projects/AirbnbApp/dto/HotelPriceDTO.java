package com.projects.AirbnbApp.dto;

import com.projects.AirbnbApp.entity.Hotel;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO for {@link com.projects.AirbnbApp.entity.HotelMinPrice}
 */
@Value
@Data
@RequiredArgsConstructor
public class HotelPriceDTO {

    private Hotel hotel;

    private Double price;

}