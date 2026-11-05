package com.projects.AirbnbApp.strategy;

import com.projects.AirbnbApp.entity.Inventory;

import java.math.BigDecimal;

public interface PricingStrategy {
    BigDecimal calculatePrice(Inventory inventory);
}
