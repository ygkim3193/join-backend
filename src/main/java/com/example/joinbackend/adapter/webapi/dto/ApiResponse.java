package com.example.joinbackend.adapter.webapi.dto;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ApiResponse<T> {
    private final int status;
    private final boolean isSuccess;
    private final String message;
    private final T data;

    private ApiResponse(int status, boolean isSuccess, String message, T data) {
        this.status = status;
        this.isSuccess = isSuccess;
        this.message = message;
        this.data = data;
    }

    public static <T> ApiResponse<T> of(HttpStatus httpStatus, boolean isSuccess, String message, T data) {
        return new ApiResponse<>(
                httpStatus.value(),
                isSuccess,
                message,
                data
        );
    }

    public static <T> ApiResponse<T> of(HttpStatus httpStatus, boolean isSuccess, T data) {
        return of(httpStatus, isSuccess, null, data);
    }

    public static <T> ApiResponse<T> of(HttpStatus httpStatus, boolean isSuccess, String message) {
        return of(httpStatus, isSuccess, message, null);
    }

    public static <T> ApiResponse<T> ok(boolean isSuccess, String message, T data) {
        return of(HttpStatus.OK, isSuccess, message, data);
    }

    public static <T> ApiResponse<T> ok(boolean isSuccess, T data) {
        return of(HttpStatus.OK, isSuccess, data);
    }

    public static <T> ApiResponse<T> ok(boolean isSuccess, String message) {
        return of(HttpStatus.OK, isSuccess, message);
    }

    public static <T> ApiResponse<T> created(boolean isSuccess, String message, T data) {
        return of(HttpStatus.CREATED, isSuccess, message, data);
    }

    public static <T> ApiResponse<T> created(boolean isSuccess, T data) {
        return of(HttpStatus.CREATED, isSuccess, data);
    }

    public static <T> ApiResponse<T> delete(boolean isSuccess, String message) {
        return of(HttpStatus.NO_CONTENT, isSuccess, message);
    }
}