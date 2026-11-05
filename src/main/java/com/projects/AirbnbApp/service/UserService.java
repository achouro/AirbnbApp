package com.projects.AirbnbApp.service;

import com.projects.AirbnbApp.dto.ProfileRequestDTO;
import com.projects.AirbnbApp.dto.UserDTO;
import com.projects.AirbnbApp.entity.User;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface UserService extends UserDetailsService {

    User getUserById(Long id);

    UserDTO getUserProfile();

    void updateProfile(ProfileRequestDTO profileRequestDTO);

    UserDTO makeUserHotelManager();
}
