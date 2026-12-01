package com.dongnerun.backend.service;

import com.dongnerun.backend.service.dto.WeatherResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

/**
 * Open-Meteo 무료 오픈 API를 호출해 출발점 기준 현재 날씨와 러닝 가이드를 제공한다.
 */
@Service
public class WeatherService {

    private final RestClient restClient;

    public WeatherService() {
        this.restClient = RestClient.builder()
                .baseUrl("https://api.open-meteo.com")
                .build();
    }

    public WeatherResponse getCurrentWeather(double latitude, double longitude) {
        try {
            OpenMeteoPayload payload = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/v1/forecast")
                            .queryParam("latitude", latitude)
                            .queryParam("longitude", longitude)
                            .queryParam("current", "temperature_2m,relative_humidity_2m,wind_speed_10m,weather_code")
                            .queryParam("timezone", "Asia/Seoul")
                            .build())
                    .retrieve()
                    .body(OpenMeteoPayload.class);

            if (payload == null || payload.current() == null) {
                return WeatherResponse.unavailable();
            }

            Current current = payload.current();
            return WeatherResponse.from(
                    current.temperatureC(),
                    current.humidityPercent(),
                    current.windSpeedKmh(),
                    current.weatherCode());
        } catch (Exception e) {
            return WeatherResponse.unavailable();
        }
    }

    private record OpenMeteoPayload(Current current) {
    }

    private record Current(
            @JsonProperty("temperature_2m") double temperatureC,
            @JsonProperty("relative_humidity_2m") int humidityPercent,
            @JsonProperty("wind_speed_10m") double windSpeedKmh,
            @JsonProperty("weather_code") int weatherCode
    ) {
    }
}
