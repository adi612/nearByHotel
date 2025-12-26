package com.example.nearby_hotels.service;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.example.nearby_hotels.model.Hotel;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class HotelService {

    private final WebClient.Builder webClientBuilder;

    public HotelService(WebClient.Builder webClientBuilder) {
        this.webClientBuilder = webClientBuilder;
    }

    public List<Hotel> getNearbyHotels(double lat, double lon, int radius) {
        String url = "https://overpass-api.de/api/interpreter?data=[out:json];"
                   + "node[\"tourism\"=\"hotel\"](around:" + radius + "," + lat + "," + lon + ");out;";

        Map<String, Object> response = webClientBuilder.build()
            .get()
            .uri(url)
            .header("Accept", "application/json")
            .retrieve()
            .bodyToMono(Map.class)
            .block();

        List<Hotel> hotels = new ArrayList<>();
        if (response != null && response.containsKey("elements")) {
            List<Map<String, Object>> results = (List<Map<String, Object>>) response.get("elements");
            for (Map<String, Object> item : results) {
                String id = String.valueOf(item.get("id"));
                Map<String, Object> tags = (Map<String, Object>) item.get("tags");

                //Name 
                String name = "Unknown Hotel";
                if (tags != null) {
                    if (tags.containsKey("name")) {
                        name = (String) tags.get("name");
                    } else if (tags.containsKey("brand")) {
                        name = (String) tags.get("brand");
                    } else if (tags.containsKey("operator")) {
                        name = (String) tags.get("operator");
                    }
                }
                if ("Unknown Hotel".equals(name)) {
                    double latVal = item.containsKey("lat") ? ((Number) item.get("lat")).doubleValue() : 0.0;
                    double lonVal = item.containsKey("lon") ? ((Number) item.get("lon")).doubleValue() : 0.0;
                    name = "Hotel @ " + latVal + "," + lonVal;
                }

                //Address 
                double latVal = item.containsKey("lat") ? ((Number) item.get("lat")).doubleValue() : 0.0;
                double lonVal = item.containsKey("lon") ? ((Number) item.get("lon")).doubleValue() : 0.0;

                String address = "Address not available";
                if (tags != null) {
                    StringBuilder addressBuilder = new StringBuilder();

                    if (tags.containsKey("addr:housenumber")) {
                        addressBuilder.append(tags.get("addr:housenumber")).append(" ");
                    }
                    if (tags.containsKey("addr:street")) {
                        addressBuilder.append(tags.get("addr:street")).append(", ");
                    }
                    if (tags.containsKey("addr:suburb")) {
                        addressBuilder.append(tags.get("addr:suburb")).append(", ");
                    }
                    if (tags.containsKey("addr:city")) {
                        addressBuilder.append(tags.get("addr:city")).append(", ");
                    }
                    if (tags.containsKey("addr:postcode")) {
                        addressBuilder.append(tags.get("addr:postcode"));
                    }

                    address = addressBuilder.toString().trim();

                    if (address.endsWith(",")) {
                        address = address.substring(0, address.length() - 1).trim();
                    }
                }

                // Final fallback
                if (address.isEmpty() || "Address not available".equals(address)) {
                    if (tags != null && tags.containsKey("addr:place")) {
                        address = (String) tags.get("addr:place");
                    } else {
                        address = "Approx location: Lat " + latVal + ", Lon " + lonVal;
                    }
                }

                hotels.add(new Hotel(id, name, address, latVal, lonVal));
            }
        }
        return hotels;
    }
}
