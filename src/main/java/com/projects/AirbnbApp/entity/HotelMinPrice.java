package com.projects.AirbnbApp.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

//Used solely to display the min price in the front end when browsing only so as to lighten up the load
@Entity
//@Data
@Getter
@Setter
//@RequiredArgsConstructor
@NoArgsConstructor
@Table(name = "hotel_min_price", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"hotel_id", "date"}) })
public class HotelMinPrice {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hotel_id", nullable = false)
    private Hotel hotel;


    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable=false, precision=10, scale=2)
    private BigDecimal price; //returns cheapest room as per Pricing Service

    public HotelMinPrice(Hotel hotel, LocalDate date) {
        this.hotel = hotel;
        this.date = date;
    }


    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;


}
