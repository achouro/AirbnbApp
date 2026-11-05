package com.projects.AirbnbApp.strategy;

import com.projects.AirbnbApp.entity.Inventory;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

//@Service
//@RequiredArgsConstructor
public class OccupancyPricingStrategy implements PricingStrategy{



    private final PricingStrategy wrappedInstance;

    public OccupancyPricingStrategy(
            //@Qualifier("surgePricingStrategy")
            PricingStrategy wrappedInstance) {
        this.wrappedInstance = wrappedInstance;
    }

    @Override
    public BigDecimal calculatePrice(Inventory inventory){

        BigDecimal price=wrappedInstance.calculatePrice(inventory);

        if(inventory.getTotalCount()==0){throw new IllegalStateException("No rooms to book, cannot implement occupancy based strategy.");}

        double occupancy= (double) (inventory.getBookedCount()+inventory.getReservedCount())/inventory.getTotalCount();

        if(occupancy>=1){throw new IllegalStateException("All rooms are fully booked, cannot price at the moment.");}



        if(occupancy<1 && occupancy>0) {

            //agressivity/velocity factory for price change scaler.
            //can also be inferred through price elasticity modelling
            double k = 1.2;
            //increases when occupancy>0.5, decreases when occupancy<0.5
            double multiplier = 1.0 / (1.0 - k*(occupancy - 0.5));

            return price.multiply(BigDecimal.valueOf(multiplier));

        }
        return price;

    }
}