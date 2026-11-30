package com.dongnerun.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.dongnerun.backend.data.CourseType;
import com.dongnerun.backend.data.RecommendLog;
import com.dongnerun.backend.data.RecommendLogRepository;
import com.dongnerun.backend.data.RunningCourse;
import com.dongnerun.backend.data.RunningCourseRepository;
import com.dongnerun.backend.service.dto.CourseRequest;
import com.dongnerun.backend.service.dto.CourseResponse;
import com.dongnerun.backend.service.dto.StatsResponse;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AdminCourseServiceTest {

    private RunningCourseRepository courseRepository;
    private RecommendLogRepository logRepository;
    private AdminCourseService service;

    @BeforeEach
    void setUp() {
        courseRepository = mock(RunningCourseRepository.class);
        logRepository = mock(RecommendLogRepository.class);
        service = new AdminCourseService(courseRepository, logRepository);
    }

    @Test
    @DisplayName("요청 내용으로 코스를 저장한다")
    void create() {
        when(courseRepository.save(any(RunningCourse.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CourseResponse response = service.create(request("한강 트랙", 400));

        assertThat(response.name()).isEqualTo("한강 트랙");
        assertThat(response.distanceMeters()).isEqualTo(400);
        verify(courseRepository).save(any(RunningCourse.class));
    }

    @Test
    @DisplayName("수정하면 엔티티 값이 바뀐다 (저장은 트랜잭션 커밋 때 변경 감지로 처리)")
    void update() {
        RunningCourse course = new RunningCourse("옛 이름", CourseType.LOOP, 37.5, 126.9,
                400, true, "근거", "안내");
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));

        CourseResponse response = service.update(1L, request("새 이름", 500));

        assertThat(response.name()).isEqualTo("새 이름");
        assertThat(course.getName()).isEqualTo("새 이름");
        assertThat(course.getDistanceMeters()).isEqualTo(500);
    }

    @Test
    @DisplayName("없는 코스를 삭제하면 CourseNotFoundException을 던진다")
    void deleteNotFound() {
        when(courseRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(999L))
                .isInstanceOf(CourseNotFoundException.class);
    }

    @Test
    @DisplayName("통계: 코스 수, 최근 7일 날짜별 요청 수(빈 날은 0), 목표 거리별 요청 수")
    void stats() {
        when(courseRepository.count()).thenReturn(3L);
        when(courseRepository.countByFlatTrue()).thenReturn(2L);
        when(courseRepository.countByType(CourseType.LOOP)).thenReturn(1L);
        when(courseRepository.countByType(CourseType.OUT_AND_BACK)).thenReturn(2L);
        when(logRepository.findByCreatedAtGreaterThanEqual(any())).thenReturn(List.of(
                new RecommendLog(5, 2), new RecommendLog(5, 2), new RecommendLog(3, 2)));

        StatsResponse stats = service.stats();

        assertThat(stats.totalCourses()).isEqualTo(3);
        assertThat(stats.flatCourses()).isEqualTo(2);
        assertThat(stats.dailyRequests()).hasSize(7);
        assertThat(stats.dailyRequests().getFirst().count()).isZero();
        assertThat(stats.dailyRequests().getLast().date()).isEqualTo(LocalDate.now().toString());
        assertThat(stats.dailyRequests().getLast().count()).isEqualTo(3);
        assertThat(stats.targetKmCounts())
                .containsExactly(new StatsResponse.TargetKmCount(3, 1), new StatsResponse.TargetKmCount(5, 2));
    }

    private static CourseRequest request(String name, int distanceMeters) {
        return new CourseRequest(name, CourseType.LOOP, 37.52, 126.93,
                distanceMeters, true, "현장 확인", "출발선에서 시계 방향");
    }
}