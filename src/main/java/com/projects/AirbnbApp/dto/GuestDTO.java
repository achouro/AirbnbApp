package com.projects.AirbnbApp.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.projects.AirbnbApp.entity.User;
import com.projects.AirbnbApp.entity.enums.Gender;
import lombok.Data;

@Data
public class GuestDTO {
    private Long id;
    @JsonIgnore
    private User user;
    private String name;
    private Gender gender;
    private Integer age;
}
