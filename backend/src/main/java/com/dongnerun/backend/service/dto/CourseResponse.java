package com.dongnerun.backend.service.dto;

import com.dongnerun.backend.data.CourseType;
import com.dongnerun.backend.data.RunningCourse;

/**
 * 코스 목록·상세 조회 응답. 엔티티를 그대로 내보내지 않고 필요한 값만 담는다.
 */
public record CourseResponse(
        Long id,
        String name,
        CourseType type,
        double startLatitude,
        double startLongitude,
        int distanceMeters,
        boolean flat,
        String flatEvidence,
        String directions
) {

    public static CourseResponse of(RunningCourse course) {
        return new CourseResponse(
                course.getId(),
                course.getName(),
                course.getType(),
                course.getStartLatitude(),
                course.getStartLongitude(),
                course.getDistanceMeters(),
                course.isFlat(),
                course.getFlatEvidence(),
                course.getDirections()
        );
    }
}