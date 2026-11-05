package com.projects.AirbnbApp.service;

import com.projects.AirbnbApp.entity.Hotel;
import com.projects.AirbnbApp.entity.HotelMinPrice;
import com.projects.AirbnbApp.entity.Inventory;
import com.projects.AirbnbApp.repository.HotelMinPriceRepository;
import com.projects.AirbnbApp.repository.HotelRepository;
import com.projects.AirbnbApp.repository.InventoryRepository;
import com.projects.AirbnbApp.strategy.PricingService;
import com.projects.AirbnbApp.strategy.PricingStrategy;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PricingUpdateService {


    private final HotelRepository hotelRepository;
    private final InventoryRepository inventoryRepository;
    private final HotelMinPriceRepository hotelMinPriceRepository;

    //@Qualifier("basePricingStrategy")
    private final PricingStrategy pricingStrategy;

    private final PricingService pricingService;

    //scheduler crone job to update inventory prices
    @Scheduled(cron="0 */5 * * * *")
    @Transactional
    @PostConstruct
    public void updatePrices(){
        int page=0;
        int batchSize=100;

        while(true){
            Page<Hotel> hotelPage=hotelRepository.findAll(PageRequest.of(page,batchSize));
            if(hotelPage.isEmpty()){break;}

            hotelPage.getContent().forEach(hotel -> updateHotelPrices(hotel));


            page++;
        }

    }

    @Transactional
    public void updateHotelPrices(Hotel hotel) {

    try{
        log.info("Updating prices for hotel with ID:" + hotel.getId());
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = LocalDate.now().plusYears(1);

        List<Inventory> inventoryList = inventoryRepository.findByHotelAndDateBetween(hotel, startDate, endDate);

        updateInventoryPrices(inventoryList);

        updateHotelMinPrices(hotel, inventoryList, startDate, endDate);
    }
    catch (Exception e) {
        log.error("Failed to update prices for hotel ID: {}. Error: {}", hotel.getId(), e.getMessage(), e);
    }


    }

    private void updateHotelMinPrices(Hotel hotel, List<Inventory> inventoryList, LocalDate startDate, LocalDate endDate) {

        // 1. Calculate daily minimum prices using a Map
        Map<LocalDate, BigDecimal> dailyMinPrices = new HashMap<>();

        for (var inventory : inventoryList) {

            LocalDate date = inventory.getDate();

            if (!date.isBefore(startDate) && !date.isAfter(endDate)) {

                dailyMinPrices.merge(date, inventory.getPrice(),
                        (existing, incoming) -> existing.min(incoming));
            }
        }

        List<HotelMinPrice> hotelPrices = new ArrayList<>();
        LocalDate currentDate = startDate;

        while (!currentDate.isAfter(endDate)) {
            BigDecimal price = dailyMinPrices.get(currentDate);

            if (price != null) {
                HotelMinPrice hotelPrice = hotelMinPriceRepository.findByHotelAndDate(hotel, currentDate).orElse(null);

                if (hotelPrice == null) {
                    hotelPrice = new HotelMinPrice(hotel, currentDate);
                }

                hotelPrice.setPrice(price);
                hotelPrices.add(hotelPrice);
            }

            currentDate = currentDate.plusDays(1);
        }

        if (!hotelPrices.isEmpty()) {
            hotelMinPriceRepository.saveAll(hotelPrices);
        }
    }

    private void updateInventoryPrices(List<Inventory> inventoryList) {

        inventoryList.forEach(inventory -> {
            BigDecimal dynamicPrice = pricingService.calculateDynamicPricing(inventory);
            inventory.setPrice(dynamicPrice);
        });

        inventoryRepository.saveAll(inventoryList);
    }
}
