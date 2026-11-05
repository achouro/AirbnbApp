package com.projects.AirbnbApp.strategy;

import com.projects.AirbnbApp.entity.Inventory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

//@Service
public class HolidayPricingStrategy implements PricingStrategy{


    private final PricingStrategy wrappedInstance;

    public HolidayPricingStrategy(
            //@Qualifier("urgencyPricingStrategy")
            PricingStrategy wrappedInstance) {
        this.wrappedInstance = wrappedInstance;
    }

    @Override
    public BigDecimal calculatePrice(Inventory inventory) {

        BigDecimal price= wrappedInstance.calculatePrice(inventory);
        boolean isTodayHoliday= false;// call calendar API

        double multiplier=1.5; //can be estimated using price elasticity.

        if(isTodayHoliday){
            return price.multiply(BigDecimal.valueOf(multiplier));
            //can also use hyperbolic smoothing
        }

        return price;



    }
}