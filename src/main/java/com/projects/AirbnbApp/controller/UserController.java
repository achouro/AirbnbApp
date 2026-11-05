package com.projects.AirbnbApp.controller;

import com.projects.AirbnbApp.dto.BookingDTO;
import com.projects.AirbnbApp.dto.ProfileRequestDTO;
import com.projects.AirbnbApp.dto.UserDTO;
import com.projects.AirbnbApp.service.BookingService;
import com.projects.AirbnbApp.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    private final BookingService bookingService;

    @GetMapping("/profile")
    public ResponseEntity<UserDTO> getUserProfile(){
        return ResponseEntity.ok(userService.getUserProfile());
    }
    @PatchMapping("/profile")
    public ResponseEntity<Void> updateProfile(@RequestBody ProfileRequestDTO profileRequestDTO){
        userService.updateProfile(profileRequestDTO);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/bookings")
    public ResponseEntity<List<BookingDTO>> getUserBookings(){
        return ResponseEntity.ok(bookingService.getUserBookings());
    }

    @PatchMapping("/make-manager")
    public ResponseEntity<UserDTO> makeUserHotelManager() {
        UserDTO updatedUser = userService.makeUserHotelManager();
        return ResponseEntity.ok(updatedUser);
    }
}
