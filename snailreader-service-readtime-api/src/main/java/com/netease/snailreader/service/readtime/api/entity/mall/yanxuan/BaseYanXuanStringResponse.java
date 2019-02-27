package com.netease.snailreader.service.readtime.api.entity.mall.yanxuan;

/**
 * @author baizhichao
 */
public class BaseYanXuanStringResponse<T> extends BaseYanXuanResponse {
    private static final long serialVersionUID = -8099705784185533970L;

    private String result;

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public Class<T> getResultClass() {
        return null;
    }

    public void setParsedResult(T t) {
    }
}
