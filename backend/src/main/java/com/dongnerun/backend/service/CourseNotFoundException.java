package com.dongnerun.backend.service;

/**
 * 요청한 id의 코스가 없을 때 던진다. GlobalExceptionHandler가 404로 바꿔 응답한다.
 */
public class CourseNotFoundException extends RuntimeException {

    public CourseNotFoundException(Long id) {
        super("%d번 코스를 찾을 수 없습니다.".formatted(id));
    }
}