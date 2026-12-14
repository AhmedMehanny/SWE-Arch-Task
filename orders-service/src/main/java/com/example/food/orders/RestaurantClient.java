package com.example.food.orders;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@Component
public class RestaurantClient {
    private final RestClient client;

    public RestaurantClient(RestClient.Builder builder,
                            @Value("${restaurant.base-url:http://localhost:8081}") String baseUrl) {
        this.client = builder.baseUrl(baseUrl).build();
    }

    public Map<String, Double> getMenu() {
        try {
            Map<String, Double> menu = client.get().uri("/menu").retrieve().body(
                    new org.springframework.core.ParameterizedTypeReference<>() {});
            if (menu == null) throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Restaurant returned no menu");
            return menu;
        } catch (HttpClientErrorException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Could not refresh the menu", ex);
        } catch (org.springframework.web.client.ResourceAccessException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Restaurant service is unavailable", ex);
        }
    }
}
