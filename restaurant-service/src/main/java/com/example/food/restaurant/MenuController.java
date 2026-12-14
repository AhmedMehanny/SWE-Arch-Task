package com.example.food.restaurant;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/menu")
public class MenuController {
    private final MenuRepository menu;

    public MenuController(MenuRepository menu) { this.menu = menu; }

    @GetMapping("/price")
    public PriceResponse price(@RequestParam String item) {
        MenuItem found = menu.findById(normalize(item))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item is not on the menu"));
        return new PriceResponse(found.getName(), found.getPrice(), "EGP");
    }

    @GetMapping
    public Map<String, Double> menu() {
        return menu.findAll().stream().collect(Collectors.toUnmodifiableMap(MenuItem::getName, MenuItem::getPrice));
    }

    // Menu ownership stays with the Restaurant team.
    @PutMapping("/{item}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void setPrice(@PathVariable String item, @Valid @RequestBody PriceUpdate update) {
        String name = normalize(item);
        MenuItem menuItem = menu.findById(name).orElseGet(() -> new MenuItem(name, update.price()));
        menuItem.setPrice(update.price());
        menu.save(menuItem);
    }

    private String normalize(String item) {
        return item.trim().toLowerCase();
    }

    public record PriceResponse(String item, double price, String currency) {}
    public record PriceUpdate(@DecimalMin(value = "0.01", message = "Price must be greater than zero") double price) {}
}
