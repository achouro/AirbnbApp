package com.projects.AirbnbApp.dto;

import com.projects.AirbnbApp.entity.enums.Gender;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ProfileRequestDTO {
    private String name;
    private LocalDate dateOfBirth;
    private Gender gender;
}
