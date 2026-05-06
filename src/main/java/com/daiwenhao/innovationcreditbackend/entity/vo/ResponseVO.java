package com.daiwenhao.innovationcreditbackend.entity.vo;

public class ResponseVO {

    private int code;
    private String msg;
    private Object data;

    public static ResponseVO success() {
        ResponseVO vo = new ResponseVO();
        vo.setCode(200);
        vo.setMsg("success");
        vo.setData(null);
        return vo;
    }

    public static ResponseVO success(Object data) {
        ResponseVO vo = new ResponseVO();
        vo.setCode(200);
        vo.setMsg("success");
        vo.setData(data);
        return vo;
    }

    public static ResponseVO error(int code, String msg) {
        ResponseVO vo = new ResponseVO();
        vo.setCode(code);
        vo.setMsg(msg);
        vo.setData(null);
        return vo;
    }

    public static ResponseVO error(String msg) {
        ResponseVO vo = new ResponseVO();
        vo.setCode(400);
        vo.setMsg(msg);
        vo.setData(null);
        return vo;
    }

    public static ResponseVO serverError(String msg) {
        ResponseVO vo = new ResponseVO();
        vo.setCode(500);
        vo.setMsg(msg);
        vo.setData(null);
        return vo;
    }

    public static ResponseVO forbidden(String msg) {
        ResponseVO vo = new ResponseVO();
        vo.setCode(403);
        vo.setMsg(msg);
        vo.setData(null);
        return vo;
    }

    // Getters and Setters
    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }
}
