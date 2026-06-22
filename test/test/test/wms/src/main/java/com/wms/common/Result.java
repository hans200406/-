package com.wms.common;

import lombok.Data;

@Data
public class Result {
    private int code;//编码
    private String msg;//成功、失败
    private Long total;//总记录数
    private Object data;
    private Object value;

    public static Result fail(){
        return result(400,"失败",0L,null);
    }

    public static Result fail(String msg){
        return result(400,msg,0L,null);
    }

    public static Result suc(){
        return result(200,"成功",0L,null);
    }

    public static Result suc(Object data){
        return result(200,"成功",0L,data);
    }

    public static Result suc(Object data,Long total){
        return result(200,"成功",total,data);
    }

    public static Result suc(String msg){
        return result(200,msg,0L,null);
    }

    private static Result result(int code,String msg, Long total,Object data){
        Result res = new Result();
        res.setData(data);
        res.setValue(data);
        res.setMsg(msg);
        res.setCode(code);
        res.setTotal(total);
        return res;
    }
}
