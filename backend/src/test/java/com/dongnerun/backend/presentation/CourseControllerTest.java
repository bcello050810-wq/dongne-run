package com.dongnerun.backend.presentation;

import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dongnerun.backend.data.CourseType;
import com.dongnerun.backend.data.RunningCourse;
import com.dongnerun.backend.service.CourseNotFoundException;
import com.dongnerun.backend.service.CourseRecommendService;
import com.dongnerun.backend.service.CourseService;
import com.dongnerun.backend.service.RunPlan;
import com.dongnerun.backend.service.dto.CourseRecommendResponse;
import java.util.List;

import com.dongnerun.backend.service.dto.CourseResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class CourseControllerTest {

    private CourseService courseService;
    private CourseRecommendService recommendService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        courseService = mock(CourseService.class);
        recommendService = mock(CourseRecommendService.class);
        CourseController controller = new CourseController(courseService, recommendService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("위치와 목표 거리(km)를 받아 m로 바꿔 추천 결과를 돌려준다")
    void recommend() throws Exception {
        RunningCourse track = new RunningCourse("400m 트랙", CourseType.LOOP, 37.5252, 126.9295,
                400, true, "테스트용 평지", "테스트용 안내");
        CourseRecommendResponse response =
                CourseRecommendResponse.of(track, 476.9, RunPlan.of(CourseType.LOOP, 400, 5000));
        when(recommendService.recommend(37.5284, 126.9331, 5000)).thenReturn(List.of(response));

        mockMvc.perform(get("/api/courses/recommend")
                        .param("lat", "37.5284")
                        .param("lng", "126.9331")
                        .param("targetKm", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("400m 트랙"))
                .andExpect(jsonPath("$[0].distanceToStartMeters").value(477))
                .andExpect(jsonPath("$[0].runPlan.description").value("12바퀴 + 200m"));
    }

    @Test
    @DisplayName("목표 거리가 0 이하이면 400과 에러 메시지를 돌려준다")
    void rejectsNonPositiveTarget() throws Exception {
        mockMvc.perform(get("/api/courses/recommend")
                        .param("lat", "37.5284")
                        .param("lng", "126.9331")
                        .param("targetKm", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("목표 거리는 1~50km 사이여야 합니다."));

        verify(recommendService, never()).recommend(anyDouble(), anyDouble(), anyInt());
    }

    @Test
    @DisplayName("위도가 범위를 벗어나면 400을 돌려준다")
    void rejectsInvalidLatitude() throws Exception {
        mockMvc.perform(get("/api/courses/recommend")
                        .param("lat", "91")
                        .param("lng", "126.9331")
                        .param("targetKm", "5"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("위도·경도 범위가 올바르지 않습니다."));
    }

    @Test
    @DisplayName("필수 파라미터가 빠지면 어떤 값이 없는지 알려준다")
    void rejectsMissingParameter() throws Exception {
        mockMvc.perform(get("/api/courses/recommend")
                        .param("lat", "37.5284")
                        .param("lng", "126.9331"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("필수 값 'targetKm'이(가) 없습니다."));
    }

    @Test
    @DisplayName("숫자 자리에 문자가 오면 400을 돌려준다")
    void rejectsWrongType() throws Exception {
        mockMvc.perform(get("/api/courses/recommend")
                        .param("lat", "37.5284")
                        .param("lng", "126.9331")
                        .param("targetKm", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("'targetKm' 값의 형식이 올바르지 않습니다."));
    }

    @Test
    @DisplayName("예상하지 못한 오류는 500과 일반 메시지로 감춘다")
    void hidesUnexpectedError() throws Exception {
        when(recommendService.recommend(anyDouble(), anyDouble(), anyInt()))
                .thenThrow(new IllegalStateException("DB 연결 실패"));

        mockMvc.perform(get("/api/courses/recommend")
                        .param("lat", "37.5284")
                        .param("lng", "126.9331")
                        .param("targetKm", "5"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("서버에서 오류가 발생했습니다."));
    }

    @Test
    @DisplayName("코스 상세를 id로 조회한다")
    void getCourse() throws Exception {
        RunningCourse track = new RunningCourse("400m 트랙", CourseType.LOOP, 37.5252, 126.9295,
                400, true, "현장 확인", "같은 방향으로 돌아요.");
        when(courseService.findById(1L)).thenReturn(CourseResponse.of(track));

        mockMvc.perform(get("/api/courses/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("400m 트랙"))
                .andExpect(jsonPath("$.flatEvidence").value("현장 확인"));
    }

    @Test
    @DisplayName("없는 코스를 조회하면 404와 에러 메시지를 돌려준다")
    void courseNotFound() throws Exception {
        when(courseService.findById(999L)).thenThrow(new CourseNotFoundException(999L));

        mockMvc.perform(get("/api/courses/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("999번 코스를 찾을 수 없습니다."));
    }
}