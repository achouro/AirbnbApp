package com.projects.AirbnbApp.strategy;

import com.projects.AirbnbApp.entity.Inventory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@Qualifier("basePricingStrategy")
public class BasePricingStrategy implements PricingStrategy{

    @Override
    public BigDecimal calculatePrice(Inventory inventory){

        return inventory.getRoom().getBasePrice();

    }
}
