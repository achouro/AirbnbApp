package com.projects.AirbnbApp.dto;

import lombok.Data;

@Data
public class SignUpRequestDTO {

    //can add custom validation
    private String email;
    private String password;
    private String name;
}
