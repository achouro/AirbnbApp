package com.projects.AirbnbApp.config;

import com.projects.AirbnbApp.dto.SignUpRequestDTO;
import com.projects.AirbnbApp.entity.User;
import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MapperConfig {

    @Bean
    public ModelMapper modelMapper(){
        ModelMapper mapper = new ModelMapper();
//        mapper.typeMap(SignUpRequestDTO.class, User.class)
//                .addMappings(m -> m.skip(User::setId));

        return mapper;
    }



}
