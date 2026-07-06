package com.example.xupt.pojo;

import lombok.Data;

@Data
public class Result<T> {
    private Integer code;
    private String msg;
    private T data;

    public static Result success() {
        Result result = new Result();
        result.setCode(1);
        result.setMsg("success");
        return result;
    }

    public static Result success(Object data) {
        Result result = new Result();
        result.setCode(1);
        result.setMsg("success");
        result.setData(data);
        return result;
    }

    public static Result success(Object data, String msg) {
        Result result = new Result();
        result.setCode(1);
        result.setMsg(msg);
        result.setData(data);
        return result;
    }

    public static Result error(String msg) {
        Result result = new Result();
        result.setCode(0);
        result.setMsg(msg);
        return result;
    }

    public static <E> Result<E> successGeneric() {
        Result<E> result = new Result<>();
        result.setCode(1);
        result.setMsg("success");
        return result;
    }

    public static <E> Result<E> successGeneric(E data) {
        Result<E> result = new Result<>();
        result.setCode(1);
        result.setMsg("success");
        result.setData(data);
        return result;
    }

    public static <E> Result<E> successGeneric(E data, String msg) {
        Result<E> result = new Result<>();
        result.setCode(1);
        result.setMsg(msg);
        result.setData(data);
        return result;
    }

    public static <E> Result<E> errorGeneric(String msg) {
        Result<E> result = new Result<>();
        result.setCode(0);
        result.setMsg(msg);
        return result;
    }
}