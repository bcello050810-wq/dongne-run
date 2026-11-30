package com.dongnerun.backend.service.dto;

import java.util.List;

/**
 * 관리자 차트용 통계.
 *
 * @param dailyRequests  최근 7일 날짜별 추천 요청 수 (요청이 없는 날은 0)
 * @param targetKmCounts 최근 7일 목표 거리별 요청 수
 */
public record StatsResponse(
        long totalCourses,
        long flatCourses,
        long loopCourses,
        long outAndBackCourses,
        List<DailyCount> dailyRequests,
        List<TargetKmCount> targetKmCounts
) {

    public record DailyCount(String date, long count) {
    }

    public record TargetKmCount(int targetKm, long count) {
    }
}