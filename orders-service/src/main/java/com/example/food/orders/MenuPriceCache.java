package com.example.food.orders;

import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@Component
public class MenuPriceCache {
    private final RestaurantClient restaurant;
    private volatile Map<String, Double> prices = Map.of();

    public MenuPriceCache(RestaurantClient restaurant) { this.restaurant = restaurant; }

    @Scheduled(fixedDelayString = "${restaurant.menu-cache-refresh-ms:30000}")
    public synchronized void refresh() {
        prices = Map.copyOf(restaurant.getMenu());
    }

    public double priceFor(String item) {
        Double price = prices.get(item);
        if (price == null) {
            refresh();
            price = prices.get(item);
        }
        if (price == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Item is not on the menu");
        return price;
    }
}
