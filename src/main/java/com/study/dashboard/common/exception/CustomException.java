package com.study.dashboard.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

// HTTP 상태 코드를 담은 비즈니스 예외
// → @RestControllerAdvice에서 잡아 일관된 에러 응답으로 변환
@Getter
public class CustomException extends RuntimeException {

    private final HttpStatus status;

    public CustomException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }
}
