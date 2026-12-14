package com.example.food.restaurant;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class MenuInitializer implements CommandLineRunner {
    private final MenuRepository menu;
    public MenuInitializer(MenuRepository menu) { this.menu = menu; }
    @Override public void run(String... args) {
        if (!menu.existsById("pizza")) menu.save(new MenuItem("pizza", 120.0));
        if (!menu.existsById("burger")) menu.save(new MenuItem("burger", 90.0));
    }
}
