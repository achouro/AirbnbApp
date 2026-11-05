package com.projects.AirbnbApp.controller;

import com.projects.AirbnbApp.service.PricingUpdateService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/debug")
@RequiredArgsConstructor
public class DebugController {

    private final PricingUpdateService pricingUpdateService;

    @GetMapping("/run-pricing")
    public String runPricing() {
        pricingUpdateService.updatePrices();
        return "Pricing update triggered manually!";
    }

     // Make sure to inject this if not already present

    @GetMapping("/run-pricing-sync")
    public ResponseEntity<String> runPricingSync() {
        pricingUpdateService.updatePrices();
        return ResponseEntity.ok("Pricing update triggered successfully!");
    }
}