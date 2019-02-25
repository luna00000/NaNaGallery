package com.netease.snailreader.service.readtime.api.entity.mall.yanxuan;

/**
 * @author baizhichao
 */
public class YanXuanRefundResponse extends BaseYanXuanResponse {
    private static final long serialVersionUID = -1737853029682186322L;

    private YanXuanRefundResult result;

    public YanXuanRefundResult getResult() {
        return result;
    }

    public void setResult(YanXuanRefundResult result) {
        this.result = result;
    }
}
