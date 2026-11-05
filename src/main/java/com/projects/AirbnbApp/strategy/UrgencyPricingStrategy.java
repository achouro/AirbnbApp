package com.projects.AirbnbApp.strategy;

import com.projects.AirbnbApp.entity.Inventory;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

//@Service
//@RequiredArgsConstructor
public class UrgencyPricingStrategy implements PricingStrategy{

    private final PricingStrategy wrappedInstance;

    public UrgencyPricingStrategy(
            //@Qualifier("occupancyPricingStrategy")
            PricingStrategy wrappedInstance) {
        this.wrappedInstance = wrappedInstance;
    }

    @Override
    public BigDecimal calculatePrice(Inventory inventory){

        BigDecimal price=wrappedInstance.calculatePrice(inventory);

        LocalDate today=LocalDate.now();

        LocalDate horizon=LocalDate.now().plusDays(14);

        long totalDays= ChronoUnit.DAYS.between(today, horizon) +1;

        if(!inventory.getDate().isBefore(today) && inventory.getDate().isBefore(horizon)){


            long dayCount=ChronoUnit.DAYS.between(today, inventory.getDate());

            //scaler
            double k= 0.5;

            double multiplier= 1.0 /(1.0- k*(1.0 - dayCount/totalDays));

            return price.multiply( BigDecimal.valueOf(multiplier));

        }

        return price;
    }
}