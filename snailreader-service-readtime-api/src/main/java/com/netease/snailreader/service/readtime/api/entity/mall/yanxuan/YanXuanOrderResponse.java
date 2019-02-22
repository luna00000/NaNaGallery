package com.netease.snailreader.service.readtime.api.entity.mall.yanxuan;

/**
 * @author baizhichao
 */
public class YanXuanOrderResponse extends BaseYanXuanResponse {
    private static final long serialVersionUID = 5883272385639234043L;

    private YanXuanOrderResult result;

    public YanXuanOrderResult getResult() {
        return result;
    }

    public void setResult(YanXuanOrderResult result) {
        this.result = result;
    }
}
