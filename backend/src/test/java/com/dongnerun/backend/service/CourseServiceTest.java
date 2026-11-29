package com.dongnerun.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.dongnerun.backend.data.CourseType;
import com.dongnerun.backend.data.RunningCourse;
import com.dongnerun.backend.data.RunningCourseRepository;
import com.dongnerun.backend.service.dto.CourseResponse;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CourseServiceTest {

    private RunningCourseRepository repository;
    private CourseService service;

    @BeforeEach
    void setUp() {
        repository = mock(RunningCourseRepository.class);
        service = new CourseService(repository);
    }

    @Test
    @DisplayName("id로 코스를 찾아 응답 DTO로 돌려준다")
    void findById() {
        RunningCourse track = new RunningCourse("400m 트랙", CourseType.LOOP, 37.5252, 126.9295,
                400, true, "현장 확인", "같은 방향으로 돌아요.");
        when(repository.findById(1L)).thenReturn(Optional.of(track));

        CourseResponse response = service.findById(1L);

        assertThat(response.name()).isEqualTo("400m 트랙");
        assertThat(response.flat()).isTrue();
        assertThat(response.flatEvidence()).isEqualTo("현장 확인");
    }

    @Test
    @DisplayName("없는 id면 CourseNotFoundException을 던진다")
    void throwsWhenNotFound() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(999L))
                .isInstanceOf(CourseNotFoundException.class)
                .hasMessage("999번 코스를 찾을 수 없습니다.");
    }
}