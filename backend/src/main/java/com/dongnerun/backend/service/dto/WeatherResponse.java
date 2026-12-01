package com.dongnerun.backend.service.dto;

/**
 * 현재 위치 기준 러닝 날씨 응답.
 * 외부 날씨 API(Open-Meteo) 호출이 실패해도 서비스가 멈추지 않도록 available=false로 안전하게 반환한다.
 */
public record WeatherResponse(
        boolean available,
        Double temperatureC,
        Integer humidityPercent,
        Double windSpeedKmh,
        String condition,
        String runningAdvice
) {

    public static WeatherResponse from(double temperatureC, int humidityPercent, double windSpeedKmh, int weatherCode) {
        String condition = mapCondition(weatherCode);
        String advice = buildAdvice(temperatureC, windSpeedKmh, weatherCode);
        return new WeatherResponse(true, temperatureC, humidityPercent, windSpeedKmh, condition, advice);
    }

    public static WeatherResponse unavailable() {
        return new WeatherResponse(false, null, null, null, null, "현재 날씨 정보를 불러오지 못했어요.");
    }

    private static String mapCondition(int code) {
        if (code == 0) {
            return "맑음";
        }
        if (code <= 3) {
            return "구름 조금";
        }
        if (code == 45 || code == 48) {
            return "안개";
        }
        if ((code >= 51 && code <= 67) || (code >= 80 && code <= 82)) {
            return "비";
        }
        if ((code >= 71 && code <= 77) || code == 85 || code == 86) {
            return "눈";
        }
        if (code >= 95) {
            return "뇌우";
        }
        return "흐림";
    }

    private static String buildAdvice(double temperatureC, double windSpeedKmh, int code) {
        if (code >= 95) {
            return "천둥·번개 예보가 있어요. 실내 러닝을 권장합니다.";
        }
        if ((code >= 51 && code <= 67) || (code >= 71 && code <= 86)) {
            return "노면이 미끄러울 수 있어요. 방수·미끄럼에 주의하세요.";
        }
        if (temperatureC < 0) {
            return "영하권 날씨예요. 보온 복장과 충분한 워밍업이 필요해요.";
        }
        if (temperatureC >= 30) {
            return "기온이 높아요. 수분 보충과 그늘 위주 러닝을 권장해요.";
        }
        if (windSpeedKmh >= 25) {
            return "바람이 강해요. 체온 유지와 바람막이를 챙기세요.";
        }
        return "러닝하기 좋은 날씨예요!";
    }
}
