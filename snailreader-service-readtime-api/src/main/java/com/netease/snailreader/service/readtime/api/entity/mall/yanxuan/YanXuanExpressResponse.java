package com.netease.snailreader.service.readtime.api.entity.mall.yanxuan;

/**
 * @author baizhichao
 */
public class YanXuanExpressResponse extends BaseYanXuanResponse {
    private static final long serialVersionUID = 129251549077886313L;

    private YanXuanExpressResult result;

    public YanXuanExpressResult getResult() {
        return result;
    }

    public void setResult(YanXuanExpressResult result) {
        this.result = result;
    }
}
