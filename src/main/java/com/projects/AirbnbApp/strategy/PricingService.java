package com.projects.AirbnbApp.strategy;

import com.projects.AirbnbApp.entity.Inventory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;


@Service
public class PricingService {

    //Decorator Design Pattern
    public BigDecimal calculateDynamicPricing(Inventory inventory){

        PricingStrategy pricingStrategy= new BasePricingStrategy();

        pricingStrategy=new SurgePricingStrategy(pricingStrategy);

        pricingStrategy= new OccupancyPricingStrategy(pricingStrategy);

        pricingStrategy= new UrgencyPricingStrategy(pricingStrategy);

        pricingStrategy= new HolidayPricingStrategy(pricingStrategy);

        return pricingStrategy.calculatePrice(inventory);



    }
}
