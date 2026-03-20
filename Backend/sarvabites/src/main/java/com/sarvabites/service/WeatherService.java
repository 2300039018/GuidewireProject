package com.sarvabites.service;

import com.sarvabites.dto.WeatherDTO;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class WeatherService {

    // You can get a free API key from https://openweathermap.org/api
    private final String API_KEY = "YOUR_OPENWEATHER_API_KEY"; // Replace with your actual API key
    private final String BASE_URL = "https://api.openweathermap.org/data/2.5/weather";

    public WeatherDTO getWeatherForLocation(String location) {
        // For demo purposes, returning mock data
        // If you want to use the real API, uncomment the API call below
        
        WeatherDTO weather = new WeatherDTO();
        weather.setLocation(location);
        weather.setTemperature(24.5);
        weather.setCondition("Partly Cloudy");
        weather.setHumidity(65);
        weather.setWindSpeed(12.5);
        weather.setIcon("☁️");
        
        return weather;
        
        /* Real API implementation (uncomment when you have API key):
        try {
            RestTemplate restTemplate = new RestTemplate();
            String url = String.format("%s?q=%s&appid=%s&units=metric", BASE_URL, location, API_KEY);
            
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            if (response != null) {
                WeatherDTO weather = new WeatherDTO();
                
                Map<String, Object> main = (Map<String, Object>) response.get("main");
                Map<String, Object> wind = (Map<String, Object>) response.get("wind");
                List<Map<String, Object>> weatherList = (List<Map<String, Object>>) response.get("weather");
                
                weather.setLocation(location);
                weather.setTemperature(((Number) main.get("temp")).doubleValue());
                weather.setHumidity(((Number) main.get("humidity")).intValue());
                weather.setWindSpeed(((Number) wind.get("speed")).doubleValue());
                weather.setCondition((String) weatherList.get(0).get("description"));
                weather.setIcon((String) weatherList.get(0).get("icon"));
                
                return weather;
            }
        } catch (Exception e) {
            e.printStackTrace();
            // Return mock data if API fails
            return getMockWeather(location);
        }
        return getMockWeather(location);
        */
    }
    
    private WeatherDTO getMockWeather(String location) {
        WeatherDTO weather = new WeatherDTO();
        weather.setLocation(location);
        weather.setTemperature(24.5);
        weather.setCondition("Partly Cloudy");
        weather.setHumidity(65);
        weather.setWindSpeed(12.5);
        weather.setIcon("☁️");
        return weather;
    }
}