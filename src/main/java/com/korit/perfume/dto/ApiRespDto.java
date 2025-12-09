package com.korit.perfume.dto;

public class ApiRespDto<T> {
    private boolean success;
    private String message;
    private T data;

    public ApiRespDto(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    public static <T> ApiRespDto<T> success(T data) {
        return new ApiRespDto<>(true, null, data);
    }
    public static <T> ApiRespDto<T> failed(String message) {
        return new ApiRespDto<>(false, message, null);
    }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public T getData() { return data; }
    public void setData(T data) { this.data = data; }
}
