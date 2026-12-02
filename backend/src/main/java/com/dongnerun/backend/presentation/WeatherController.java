package com.dongnerun.backend.presentation;

import com.dongnerun.backend.service.WeatherService;
import com.dongnerun.backend.service.dto.WeatherResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 현재 위치 기준 실시간 러닝 날씨 조회 API.
 */
@RestController
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @GetMapping("/api/weather")
    public WeatherResponse getWeather(@RequestParam double lat, @RequestParam double lng) {
        if (lat < -90 || lat > 90 || lng < -180 || lng > 180) {
            throw new IllegalArgumentException("위도·경도 범위가 올바르지 않습니다.");
        }
        return weatherService.getCurrentWeather(lat, lng);
    }
}
