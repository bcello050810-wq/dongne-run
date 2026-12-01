package com.dongnerun.backend.presentation;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dongnerun.backend.service.WeatherService;
import com.dongnerun.backend.service.dto.WeatherResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class WeatherControllerTest {

    private WeatherService weatherService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        weatherService = mock(WeatherService.class);
        WeatherController controller = new WeatherController(weatherService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("유효한 좌표로 날씨를 조회하면 200과 날씨 정보를 돌려준다")
    void getWeather() throws Exception {
        when(weatherService.getCurrentWeather(37.5284, 126.9331))
                .thenReturn(WeatherResponse.from(18.2, 50, 7.5, 0));

        mockMvc.perform(get("/api/weather")
                        .param("lat", "37.5284")
                        .param("lng", "126.9331"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(true))
                .andExpect(jsonPath("$.condition").value("맑음"))
                .andExpect(jsonPath("$.temperatureC").value(18.2));
    }

    @Test
    @DisplayName("위도·경도 범위를 벗어나면 400을 돌려준다")
    void rejectsInvalidCoordinates() throws Exception {
        mockMvc.perform(get("/api/weather")
                        .param("lat", "95")
                        .param("lng", "126.9331"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("위도·경도 범위가 올바르지 않습니다."));

        verify(weatherService, never()).getCurrentWeather(95, 126.9331);
    }
}
