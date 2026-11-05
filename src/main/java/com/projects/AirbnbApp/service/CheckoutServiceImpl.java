package com.projects.AirbnbApp.service;

import com.projects.AirbnbApp.entity.Booking;
import com.projects.AirbnbApp.entity.User;
import com.projects.AirbnbApp.repository.BookingRepository;
import com.stripe.exception.StripeException;
import com.stripe.model.Customer;
import com.stripe.model.checkout.Session;
import com.stripe.param.CustomerCreateParams;
import com.stripe.param.checkout.SessionCreateParams;
import lombok.RequiredArgsConstructor;
//import lombok.Value;
import org.springframework.beans.factory.annotation.Value;
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.misc.LogManager;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@Slf4j
@RequiredArgsConstructor
public class CheckoutServiceImpl implements CheckoutService{

    private final BookingRepository bookingRepository;

//    @Value("${stripe.secret.key}")
//    private String stripeSecretKey;


    @Override
    public String getCheckoutSession(Booking booking, String successUrl, String failureUrl){

        User user= (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        try{
            log.info("Checkout session created successfully with ID: "+ booking.getId());

            CustomerCreateParams customerCreateParams= CustomerCreateParams.builder()
                    .setName(user.getName())
                    .setEmail(user.getEmail())
                    .build();

            Customer customer= Customer.create(customerCreateParams);

            SessionCreateParams.LineItem lineItem=SessionCreateParams.LineItem.builder()
                    .setQuantity(1L)
                    .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
                            .setCurrency("gbp")
                            .setUnitAmount(booking.getAmount().multiply(BigDecimal.valueOf(100)).longValue())
                            .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                    .setName("Hotel: "+booking.getHotel().getName()+"."+ "/n"+"Room: "+booking.getRoom().getType())
                                    .setDescription("Booking ID: "+booking.getId())
                                    .build())
                            .build())
                    .build();

            SessionCreateParams sessionCreateParams= SessionCreateParams.builder()
                    .setMode(SessionCreateParams.Mode.PAYMENT)
                    .setBillingAddressCollection(SessionCreateParams.BillingAddressCollection.REQUIRED)
                    .setCustomer(customer.getId())
                    .setSuccessUrl(successUrl)
                    .setCancelUrl(failureUrl)
                    .addLineItem(lineItem)
                    .putMetadata("bookingId", booking.getId().toString())
                    .build();

            Session session= Session.create(sessionCreateParams);

            booking.setPaymentSessionId(session.getId());

            bookingRepository.save(booking);

            log.info("Checkout session created successfully with ID: "+ booking.getId());
            return session.getUrl();

        }
        catch (StripeException e){
            throw new RuntimeException(e);

        }
    };
}
