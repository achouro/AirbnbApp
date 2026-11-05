package com.projects.AirbnbApp.dto;

import lombok.Data;


@Data
public class LoginDTO {

        //can add custom validation
        private String email;
        private String password;

}
