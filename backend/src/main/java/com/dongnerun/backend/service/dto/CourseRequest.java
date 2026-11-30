package com.dongnerun.backend.service.dto;

import com.dongnerun.backend.data.CourseType;
import com.dongnerun.backend.data.RunningCourse;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * 관리자 코스 등록·수정 요청. @Valid가 붙은 컨트롤러에서 아래 규칙을 먼저 검사한다.
 */
public record CourseRequest(
        @NotBlank(message = "코스 이름을 입력해 주세요.")
        @Size(max = 255, message = "코스 이름은 255자 이하로 입력해 주세요.")
        String name,

        @NotNull(message = "코스 유형(LOOP 또는 OUT_AND_BACK)을 선택해 주세요.")
        CourseType type,

        @DecimalMin(value = "-90", message = "위도는 -90~90 사이여야 합니다.")
        @DecimalMax(value = "90", message = "위도는 -90~90 사이여야 합니다.")
        double startLatitude,

        @DecimalMin(value = "-180", message = "경도는 -180~180 사이여야 합니다.")
        @DecimalMax(value = "180", message = "경도는 -180~180 사이여야 합니다.")
        double startLongitude,

        @Positive(message = "기준 거리는 0보다 커야 합니다.")
        int distanceMeters,

        boolean flat,

        @NotBlank(message = "평지로 판단한 근거를 입력해 주세요.")
        @Size(max = 255, message = "평지 근거는 255자 이하로 입력해 주세요.")
        String flatEvidence,

        @NotBlank(message = "출발 위치와 진행 방향 안내를 입력해 주세요.")
        @Size(max = 255, message = "안내 문구는 255자 이하로 입력해 주세요.")
        String directions
) {

    public RunningCourse toEntity() {
        return new RunningCourse(name, type, startLatitude, startLongitude,
                distanceMeters, flat, flatEvidence, directions);
    }
}