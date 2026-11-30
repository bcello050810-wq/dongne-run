package com.dongnerun.backend.presentation;

/**
 * 관리자 키가 없거나 틀렸을 때 던진다. GlobalExceptionHandler가 401로 바꿔 응답한다.
 */
public class AdminAuthException extends RuntimeException {

    public AdminAuthException() {
        super("관리자 키가 올바르지 않습니다.");
    }
}