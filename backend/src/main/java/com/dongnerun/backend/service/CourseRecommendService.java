package com.dongnerun.backend.service;

import com.dongnerun.backend.data.RecommendLog;
import com.dongnerun.backend.data.RecommendLogRepository;
import com.dongnerun.backend.data.RunningCourseRepository;
import com.dongnerun.backend.service.dto.CourseRecommendResponse;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CourseRecommendService {

    private final RunningCourseRepository courseRepository;
    private final RecommendLogRepository logRepository;

    public CourseRecommendService(RunningCourseRepository courseRepository,
                                  RecommendLogRepository logRepository) {
        this.courseRepository = courseRepository;
        this.logRepository = logRepository;
    }

    /**
     * 평지 코스를 사용자 위치에서 출발점까지 가까운 순으로 정렬하고,
     * 목표 거리를 채우는 방법(바퀴 수·왕복 횟수)을 함께 돌려준다.
     * 요청 기록(목표 거리, 결과 수)도 남기므로 쓰기 트랜잭션으로 묶는다.
     */
    @Transactional
    public List<CourseRecommendResponse> recommend(double latitude, double longitude, int targetMeters) {
        List<CourseRecommendResponse> result = courseRepository.findByFlatTrue().stream()
                .map(course -> CourseRecommendResponse.of(
                        course,
                        DistanceCalculator.metersBetween(
                                latitude, longitude, course.getStartLatitude(), course.getStartLongitude()),
                        RunPlan.of(course.getType(), course.getDistanceMeters(), targetMeters)))
                .sorted(Comparator.comparingInt(CourseRecommendResponse::distanceToStartMeters))
                .toList();

        logRepository.save(new RecommendLog(targetMeters / 1000, result.size()));
        return result;
    }
}