package com.netease.snailreader.service.readtime.api.entity.mall.yanxuan;

import java.io.Serializable;
import java.util.Map;

/**
 * @author baizhichao
 */
public class BaseYanXuanResponse implements Serializable {

    private static final long serialVersionUID = 8375139993824048085L;

    private int code;

    private String msg;

    private String subErrCode;

    private Map<String, Object> subErrParam;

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

    public String getSubErrCode() {
        return subErrCode;
    }

    public void setSubErrCode(String subErrCode) {
        this.subErrCode = subErrCode;
    }

    public Map<String, Object> getSubErrParam() {
        return subErrParam;
    }

    public void setSubErrParam(Map<String, Object> subErrParam) {
        this.subErrParam = subErrParam;
    }

    public boolean isSuccess() {
        return getCode() == 200;
    }
}
