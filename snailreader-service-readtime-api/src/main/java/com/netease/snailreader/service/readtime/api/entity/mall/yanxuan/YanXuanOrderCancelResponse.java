package com.netease.snailreader.service.readtime.api.entity.mall.yanxuan;

/**
 * @author baizhichao
 */
public class YanXuanOrderCancelResponse extends BaseYanXuanResponse {
    private static final long serialVersionUID = 7258352496406441374L;

    private YanXuanOrderCancelResult result;

    public YanXuanOrderCancelResult getResult() {
        return result;
    }

    public void setResult(YanXuanOrderCancelResult result) {
        this.result = result;
    }
}
