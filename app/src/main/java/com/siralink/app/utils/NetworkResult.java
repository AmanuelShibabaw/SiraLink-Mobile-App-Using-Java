package com.siralink.app.utils;

public class NetworkResult<T> {
    public enum Status { SUCCESS, ERROR, LOADING }

    private T data;
    private String message;
    private Status status;
    private Exception exception;

    private NetworkResult() {}

    public static <T> NetworkResult<T> loading() {
        NetworkResult<T> result = new NetworkResult<>();
        result.status = Status.LOADING;
        return result;
    }

    public static <T> NetworkResult<T> success(T data) {
        NetworkResult<T> result = new NetworkResult<>();
        result.status = Status.SUCCESS;
        result.data = data;
        return result;
    }

    public static <T> NetworkResult<T> error(String message, Exception e) {
        NetworkResult<T> result = new NetworkResult<>();
        result.status = Status.ERROR;
        result.message = message;
        result.exception = e;
        return result;
    }

    public boolean isSuccess() { return status == Status.SUCCESS; }
    public boolean isLoading() { return status == Status.LOADING; }
    public boolean isError() { return status == Status.ERROR; }

    public T getData() { return data; }
    public String getMessage() { return message; }
}