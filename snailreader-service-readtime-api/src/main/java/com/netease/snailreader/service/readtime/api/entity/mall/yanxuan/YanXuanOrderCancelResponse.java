package com.netease.snailreader.service.readtime.api.entity.mall.yanxuan;

/**
 * @author baizhichao
 */
public class YanXuanOrderCancelResponse extends BaseYanXuanStringResponse<YanXuanOrderCancelResult> {
    private static final long serialVersionUID = 7258352496406441374L;

    private YanXuanOrderCancelResult parsedResult;

    public YanXuanOrderCancelResult getParsedResult() {
        return parsedResult;
    }

    @Override
    public void setParsedResult(YanXuanOrderCancelResult parsedResult) {
        this.parsedResult = parsedResult;
    }

    @Override
    public Class<YanXuanOrderCancelResult> getResultClass() {
        return YanXuanOrderCancelResult.class;
    }
}
