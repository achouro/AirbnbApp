package com.projects.AirbnbApp.service;

import com.projects.AirbnbApp.entity.Booking;
import org.springframework.stereotype.Service;


public interface CheckoutService {

    String getCheckoutSession(Booking booking, String successUrl, String failureUrl);
}
