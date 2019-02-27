package com.netease.snailreader.service.readtime.api.entity.mall.yanxuan;

/**
 * @author baizhichao
 */
public class YanXuanRefundResponse extends BaseYanXuanStringResponse<YanXuanRefundResult> {
    private static final long serialVersionUID = -1737853029682186322L;

    private YanXuanRefundResult parsedResult;

    public YanXuanRefundResult getParsedResult() {
        return parsedResult;
    }

    @Override
    public void setParsedResult(YanXuanRefundResult parsedResult) {
        this.parsedResult = parsedResult;
    }

    @Override
    public Class<YanXuanRefundResult> getResultClass() {
        return YanXuanRefundResult.class;
    }
}
