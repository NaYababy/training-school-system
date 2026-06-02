package com.ft.common.core.pojo;

import lombok.Data;
import com.ft.common.core.constant.Constants;
import com.ft.common.core.enums.ResultCodeEnum;

import java.io.Serializable;
import java.util.List;

@Data
public class ResultMsg<T> implements Serializable {

    public static final int SUCCESS = Constants.SUCCESS;

    public static final int ERROR = Constants.ERROR;

    private Integer code;

    private String message;

    private T data;

    public ResultMsg() {}

    public ResultMsg(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public ResultMsg(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> ResultMsg<T> success() {
        return new ResultMsg<T>(ResultCodeEnum.SUCCESS.getCode(), ResultCodeEnum.SUCCESS.getMessage());
    }

    public static <T> ResultMsg<T> success(String message) {
        return new ResultMsg<T>(ResultCodeEnum.SUCCESS.getCode(), message);
    }

    public static <T> ResultMsg<T> success(T data) {
        return new ResultMsg<T>(ResultCodeEnum.SUCCESS.getCode(), ResultCodeEnum.SUCCESS.getMessage(), data);
    }

    public static <T> ResultMsg<T> success(String message, T data) {
        return new ResultMsg<T>(ResultCodeEnum.SUCCESS.getCode(), message, data);
    }

    public static <T> ResultMsg<T> error() {
        return new ResultMsg<T>(ResultCodeEnum.ERROR.getCode(), ResultCodeEnum.ERROR.getMessage());
    }

    public static <T> ResultMsg<T> error(String message) {
        return new ResultMsg<T>(ResultCodeEnum.ERROR.getCode(), message);
    }

    public static <T> ResultMsg<T> error(T data) {
        return new ResultMsg<T>(ResultCodeEnum.ERROR.getCode(), ResultCodeEnum.ERROR.getMessage(), data);
    }

    public static <T> ResultMsg<T> error(String message, T data) {
        return new ResultMsg<T>(ResultCodeEnum.ERROR.getCode(), message, data);
    }

    public static <T> ResultMsg<T> error(Integer code, String message) {
        return new ResultMsg<T>(code, message, null);
    }

    public static ResultMsg<?> pageDataSucceed(Integer count, List<?> list) {
        return success(new PageBean(count, list));
    }

    public static ResultMsg<?> pageDataError() {
        return error(new PageBean(0, null));
    }

    public String codeStr() {
        if (this.code != null) {
            return this.code.toString();
        }
        return "";
    }

    public boolean isSuccess() {
        return codeStr().equals(Constants.SUCCESS.toString());
    }
}