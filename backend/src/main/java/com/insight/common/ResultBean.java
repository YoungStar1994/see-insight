package com.insight.common;

import java.io.Serializable;

/**
 * 统一响应结果封装类
 * 用于规范化 API 响应格式
 */
public class ResultBean implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 状态码
     */
    private String code;

    /**
     * 消息
     */
    private String message;

    /**
     * 数据（支持任意类型）
     */
    private Object data;

    public ResultBean() {
    }

    public ResultBean(String code, String message, Object data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    /**
     * 成功响应（带数据）
     */
    public static ResultBean success(Object data) {
        return new ResultBean("200", "success", data);
    }

    /**
     * 成功响应（带数据和消息）
     */
    public static ResultBean success(Object data, String message) {
        return new ResultBean("200", message, data);
    }

    /**
     * 失败响应
     */
    public static ResultBean error(String code, String message) {
        return new ResultBean(code, message, null);
    }

    /**
     * 失败响应（默认 500）
     */
    public static ResultBean error(String message) {
        return new ResultBean("500", message, null);
    }

    /**
     * 参数错误（400）
     */
    public static ResultBean badRequest(String message) {
        return new ResultBean("400", message, null);
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }
}
