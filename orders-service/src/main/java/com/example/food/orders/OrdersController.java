package com.example.food.orders;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/orders")
public class OrdersController {
    private final MenuPriceCache menuPrices;
    private final OrderRepository orders;

    public OrdersController(MenuPriceCache menuPrices, OrderRepository orders) {
        this.menuPrices = menuPrices;
        this.orders = orders;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderRecord order(@Valid @RequestBody OrderRequest request) {
        String item = request.item().trim().toLowerCase();
        double price = menuPrices.priceFor(item);
        return orders.save(new OrderRecord(UUID.randomUUID(), request.customer().trim(), item, price,
                "EGP", Instant.now()));
    }

    @GetMapping
    public List<OrderRecord> list() {
        return orders.findAll();
    }

    public record OrderRequest(@NotBlank String customer, @NotBlank String item) {}
}
