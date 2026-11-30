package com.dongnerun.backend.presentation;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dongnerun.backend.service.AdminCourseService;
import com.dongnerun.backend.service.CourseNotFoundException;
import com.dongnerun.backend.service.dto.CourseRequest;
import com.dongnerun.backend.service.dto.CourseResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class AdminCourseControllerTest {

    private static final String KEY = "test-key";
    private static final String VALID_BODY = """
            {"name":"한강 트랙","type":"LOOP","startLatitude":37.52,"startLongitude":126.93,
             "distanceMeters":400,"flat":true,"flatEvidence":"현장 확인","directions":"출발선에서 시계 방향"}
            """;

    private AdminCourseService adminCourseService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        adminCourseService = mock(AdminCourseService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new AdminCourseController(adminCourseService))
                .addInterceptors(new AdminKeyInterceptor(KEY))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("관리자 키가 없으면 401을 돌려주고 서비스는 실행하지 않는다")
    void rejectsWithoutKey() throws Exception {
        mockMvc.perform(post("/api/admin/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("관리자 키가 올바르지 않습니다."));

        verifyNoInteractions(adminCourseService);
    }

    @Test
    @DisplayName("코스를 등록하면 201과 저장된 코스를 돌려준다")
    void create() throws Exception {
        when(adminCourseService.create(any(CourseRequest.class))).thenAnswer(invocation ->
                CourseResponse.of(invocation.<CourseRequest>getArgument(0).toEntity()));

        mockMvc.perform(post("/api/admin/courses")
                        .header(AdminKeyInterceptor.HEADER, KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("한강 트랙"));
    }

    @Test
    @DisplayName("코스 이름이 비어 있으면 400과 검증 메시지를 돌려준다")
    void rejectsBlankName() throws Exception {
        mockMvc.perform(post("/api/admin/courses")
                        .header(AdminKeyInterceptor.HEADER, KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY.replace("\"한강 트랙\"", "\"\"")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("코스 이름을 입력해 주세요."));
    }

    @Test
    @DisplayName("코스 유형에 없는 값이 오면 400을 돌려준다")
    void rejectsUnknownType() throws Exception {
        mockMvc.perform(post("/api/admin/courses")
                        .header(AdminKeyInterceptor.HEADER, KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY.replace("\"LOOP\"", "\"RUN\"")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("요청 형식이 올바르지 않습니다."));
    }

    @Test
    @DisplayName("없는 코스를 수정하면 404를 돌려준다")
    void updateNotFound() throws Exception {
        when(adminCourseService.update(eq(999L), any(CourseRequest.class)))
                .thenThrow(new CourseNotFoundException(999L));

        mockMvc.perform(put("/api/admin/courses/999")
                        .header(AdminKeyInterceptor.HEADER, KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("코스를 삭제하면 204를 돌려준다")
    void deleteCourse() throws Exception {
        mockMvc.perform(delete("/api/admin/courses/1")
                        .header(AdminKeyInterceptor.HEADER, KEY))
                .andExpect(status().isNoContent());

        verify(adminCourseService).delete(1L);
    }
}