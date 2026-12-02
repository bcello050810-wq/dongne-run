package com.dongnerun.backend.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.dongnerun.backend.service.dto.WeatherResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class WeatherServiceTest {

    @Test
    @DisplayName("맑고 온화한 날씨는 러닝하기 좋은 날씨 안내를 돌려준다")
    void goodWeather() {
        WeatherResponse response = WeatherResponse.from(16.5, 45, 8.0, 0);

        assertThat(response.available()).isTrue();
        assertThat(response.condition()).isEqualTo("맑음");
        assertThat(response.runningAdvice()).contains("러닝하기 좋은 날씨");
    }

    @Test
    @DisplayName("비나 눈이 오면 미끄럼 주의 안내를 돌려준다")
    void rainyWeather() {
        WeatherResponse response = WeatherResponse.from(12.0, 88, 10.0, 61);

        assertThat(response.available()).isTrue();
        assertThat(response.condition()).isEqualTo("비");
        assertThat(response.runningAdvice()).contains("미끄러울 수 있어요");
    }

    @Test
    @DisplayName("영하권 날씨에는 보온 안내를 돌려준다")
    void freezingWeather() {
        WeatherResponse response = WeatherResponse.from(-3.5, 40, 6.0, 1);

        assertThat(response.available()).isTrue();
        assertThat(response.condition()).isEqualTo("구름 조금");
        assertThat(response.runningAdvice()).contains("영하권");
    }

    @Test
    @DisplayName("외부 API 실패 시 available=false 응답을 돌려준다")
    void unavailableFallback() {
        WeatherResponse response = WeatherResponse.unavailable();

        assertThat(response.available()).isFalse();
        assertThat(response.runningAdvice()).contains("불러오지 못했어요");
    }
}
