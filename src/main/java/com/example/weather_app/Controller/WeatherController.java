package com.example.weather_app.Controller;

import com.example.weather_app.Model.WeatherResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Controller
public class WeatherController {

    @Value("${api.key}") // ✅ Load API key from application.properties
    private String apiKey;

    @GetMapping("/")
    public String getIndex() {
        return "index"; // your main page
    }

    @GetMapping("/weather")
    public String getWeather(@RequestParam String city, Model model) {
        if (city == null || city.trim().isEmpty()) {
            model.addAttribute("error", "Please provide a city name.");
            return "index";
        }

        // Build the URI safely (handles spaces and encoding)
        String url = UriComponentsBuilder.fromHttpUrl("https://api.openweathermap.org/data/2.5/weather")
                .queryParam("q", city)
                .queryParam("appid", apiKey)
                .queryParam("units", "metric")
                .toUriString();

        RestTemplate restTemplate = new RestTemplate();
        try {
            WeatherResponse weatherResponse = restTemplate.getForObject(url, WeatherResponse.class);

            if (weatherResponse != null && weatherResponse.getWeather() != null && !weatherResponse.getWeather().isEmpty()) {
                // Safe extraction with null checks
                String name = weatherResponse.getName() != null ? weatherResponse.getName() : city;
                String country = (weatherResponse.getSys() != null && weatherResponse.getSys().getCountry() != null)
                        ? weatherResponse.getSys().getCountry() : "";

                WeatherResponse.Weather w = weatherResponse.getWeather().get(0);
                String description = (w != null && w.getDescription() != null) ? w.getDescription() : "";
                int id = (w != null) ? w.getId() : 0;

                Double temp = (weatherResponse.getMain() != null) ? weatherResponse.getMain().getTemp() : null;
                Integer humidity = (weatherResponse.getMain() != null) ? weatherResponse.getMain().getHumidity() : null;
                Double windSpeed = (weatherResponse.getWind() != null) ? weatherResponse.getWind().getSpeed() : null;

                model.addAttribute("city", name);
                model.addAttribute("country", country);
                model.addAttribute("weatherdescription", description);
                model.addAttribute("temperature", temp);
                model.addAttribute("humidity", humidity);
                model.addAttribute("windSpeed", windSpeed);

                // Corrected weather icon format
                String weatherIcon = "wi wi-owm-" + id;
                model.addAttribute("weatherIcon", weatherIcon);

            } else {
                model.addAttribute("error", "Could not retrieve weather data for " + city);
            }
        } catch (RestClientException ex) {
            model.addAttribute("error", "Failed to retrieve weather data: " + ex.getMessage());
        }

        return "weather"; // make sure you have weather.html
    }
}
