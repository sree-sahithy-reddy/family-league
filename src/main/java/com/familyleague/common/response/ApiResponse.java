package com.familyleague.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    private boolean success;
    private int status;
    private String message;
    private T data;
    private String path;
    private LocalDateTime timestamp;

    public static <T> ApiResponse<T> ok(T data) {
        ApiResponse<T> r = new ApiResponse<>();
        r.success = true;
        r.status = 200;
        r.data = data;
        r.timestamp = java.time.LocalDateTime.now();
        return r;
    }

    public static <T> ApiResponse<T> ok(T data, String message) {
        ApiResponse<T> r = new ApiResponse<>();
        r.success = true;
        r.status = 200;
        r.message = message;
        r.data = data;
        r.timestamp = java.time.LocalDateTime.now();
        return r;
    }

    public static <T> ApiResponse<T> created(T data, String message) {
        ApiResponse<T> r = new ApiResponse<>();
        r.success = true;
        r.status = 201;
        r.message = message;
        r.data = data;
        r.timestamp = java.time.LocalDateTime.now();
        return r;
    }

    public static <T> ApiResponse<T> error(int status, String message, String path) {
        ApiResponse<T> r = new ApiResponse<>();
        r.success = false;
        r.status = status;
        r.message = message;
        r.path = path;
        r.timestamp = java.time.LocalDateTime.now();
        return r;
    }
}
