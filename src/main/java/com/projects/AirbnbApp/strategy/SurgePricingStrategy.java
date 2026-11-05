package com.projects.AirbnbApp.strategy;

import com.projects.AirbnbApp.entity.Inventory;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

//@Service
//@RequiredArgsConstructor
public class SurgePricingStrategy implements PricingStrategy{

    private final PricingStrategy wrappedInstance;

    public SurgePricingStrategy(
            //@Qualifier("basePricingStrategy")
            PricingStrategy wrappedInstance) {
        this.wrappedInstance = wrappedInstance;
    }

    @Override
    public BigDecimal calculatePrice(Inventory inventory){

        BigDecimal price=wrappedInstance.calculatePrice(inventory);

        return price.multiply(inventory.getSurgeFactor());

    }
}