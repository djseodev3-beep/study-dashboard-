package com.study.dashboard.common.response;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

// 모든 API 응답을 통일된 구조로 감싸는 래퍼
// → 클라이언트가 일관된 방식으로 응답을 처리할 수 있음
@Getter
@RequiredArgsConstructor
public class ApiResponse<T> {

    private final boolean success;
    private final String message;
    private final T data;

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, "Success", data);
    }

    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data);
    }

    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null);
    }
}
