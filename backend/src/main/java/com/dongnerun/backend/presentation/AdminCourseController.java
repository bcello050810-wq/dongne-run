package com.dongnerun.backend.presentation;

import com.dongnerun.backend.service.AdminCourseService;
import com.dongnerun.backend.service.dto.CourseRequest;
import com.dongnerun.backend.service.dto.CourseResponse;
import com.dongnerun.backend.service.dto.StatsResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * 관리자 API. 모든 요청은 AdminKeyInterceptor가 X-Admin-Key 헤더를 먼저 검사한다.
 * 코스 목록은 공개 API인 GET /api/courses를 함께 쓴다.
 */
@RestController
@RequestMapping("/api/admin")
public class AdminCourseController {

    private final AdminCourseService adminCourseService;

    public AdminCourseController(AdminCourseService adminCourseService) {
        this.adminCourseService = adminCourseService;
    }

    @PostMapping("/courses")
    @ResponseStatus(HttpStatus.CREATED)
    public CourseResponse create(@Valid @RequestBody CourseRequest request) {
        return adminCourseService.create(request);
    }

    @PutMapping("/courses/{id}")
    public CourseResponse update(@PathVariable Long id, @Valid @RequestBody CourseRequest request) {
        return adminCourseService.update(id, request);
    }

    @DeleteMapping("/courses/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        adminCourseService.delete(id);
    }

    @GetMapping("/stats")
    public StatsResponse stats() {
        return adminCourseService.stats();
    }
}