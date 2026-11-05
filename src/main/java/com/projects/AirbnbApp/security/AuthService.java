package com.projects.AirbnbApp.security;

import com.projects.AirbnbApp.dto.LoginDTO;
import com.projects.AirbnbApp.dto.SignUpRequestDTO;
import com.projects.AirbnbApp.dto.UserDTO;
import com.projects.AirbnbApp.entity.User;
import com.projects.AirbnbApp.entity.enums.Role;
import com.projects.AirbnbApp.exception.ResourceNotFoundException;
import com.projects.AirbnbApp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JWTService jwtService;


    public UserDTO signUp(SignUpRequestDTO signUpRequestDTO){

        User user= userRepository.findByEmail(signUpRequestDTO.getEmail()).orElse(null);

        if(user!=null){
            throw new RuntimeException("User is registered  with email: "+signUpRequestDTO.getEmail());
        }

        User newUser=modelMapper.map(signUpRequestDTO, User.class);

        newUser.setRoles(Set.of(Role.GUEST));
        newUser.setPassword((passwordEncoder.encode(signUpRequestDTO.getPassword())));

        newUser=userRepository.save(newUser);

        return modelMapper.map(newUser, UserDTO.class);

    }

    public String[] login(LoginDTO loginDTO){

        Authentication authentication=authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginDTO.getEmail(), loginDTO.getPassword()));

        User user= (User) authentication.getPrincipal();

        String accessToken= jwtService.generateAccessToken(user);
        String refreshToken=jwtService.generateRefreshToken(user);

        return new String[]{accessToken, refreshToken};


    }
    public String refreshToken(String refreshToken) {
        Long id = jwtService.getUserIdFromToken(refreshToken);

        User user = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found with id: "+id));
        return jwtService.generateAccessToken(user);
    }
}
