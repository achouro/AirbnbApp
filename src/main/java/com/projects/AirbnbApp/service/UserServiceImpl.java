package com.projects.AirbnbApp.service;

import com.projects.AirbnbApp.dto.ProfileRequestDTO;
import com.projects.AirbnbApp.dto.UserDTO;
import com.projects.AirbnbApp.entity.User;
import com.projects.AirbnbApp.entity.enums.Role;
import com.projects.AirbnbApp.exception.ResourceNotFoundException;
import com.projects.AirbnbApp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Set;

import static com.projects.AirbnbApp.util.AppUtils.getCurrentUser;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl implements UserService{

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;


    @Override
    public User getUserById(Long id){
        return userRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("User not found with ID: "+ id));
    }

    @Override
    public UserDTO getUserProfile() {
        User user = getCurrentUser();
        log.info("Getting the profile for user with id: {}", user.getId());
        return modelMapper.map(user, UserDTO.class);
    }

    @Override
    public void updateProfile(ProfileRequestDTO profileRequestDTO) {
        User user = getCurrentUser();

        if (profileRequestDTO.getDateOfBirth() != null) {
            user.setDateOfBirth(profileRequestDTO.getDateOfBirth());
        }
        if (profileRequestDTO.getGender() != null) {
            user.setGender(profileRequestDTO.getGender());
        }
        if (profileRequestDTO.getName() != null) {
            user.setName(profileRequestDTO.getName());
        }
        userRepository.save(user);
    }

    @Override
    public UserDTO makeUserHotelManager() {
        User user=getCurrentUser();
        log.info("Promoting current authenticated user with id: {} to HOTEL_MANAGER", user.getId());

        Set<Role> roles=user.getRoles();

        roles.add(Role.HOTEL_MANAGER);

        User savedUser=userRepository.save(user);

        return modelMapper.map(savedUser, UserDTO.class);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByEmail(username).orElseThrow(()->new ResourceNotFoundException("User not found with username:"+ username));
    }
}
