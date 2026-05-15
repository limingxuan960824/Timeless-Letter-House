package com.timeletter.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {

    private int code;
    private String message;
    private T data;

    public static <T> ApiResponse<T> ok(T data) {
        return ApiResponse.<T>builder().code(0).message("ok").data(data).build();
    }

    public static <T> ApiResponse<T> ok(String msg, T data) {
        return ApiResponse.<T>builder().code(0).message(msg).data(data).build();
    }

    public static ApiResponse<Void> okMsg(String msg) {
        return ApiResponse.<Void>builder().code(0).message(msg).data(null).build();
    }

    public static <T> ApiResponse<T> err(int code, String message) {
        return ApiResponse.<T>builder().code(code).message(message).data(null).build();
    }
}
