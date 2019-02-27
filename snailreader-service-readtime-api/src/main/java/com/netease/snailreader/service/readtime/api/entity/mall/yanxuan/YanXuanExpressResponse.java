package com.netease.snailreader.service.readtime.api.entity.mall.yanxuan;

/**
 * @author baizhichao
 */
public class YanXuanExpressResponse extends BaseYanXuanStringResponse<YanXuanExpressResult> {
    private static final long serialVersionUID = 129251549077886313L;

    private YanXuanExpressResult parsedResult;

    public YanXuanExpressResult getParsedResult() {
        return parsedResult;
    }

    @Override
    public void setParsedResult(YanXuanExpressResult parsedResult) {
        this.parsedResult = parsedResult;
    }

    @Override
    public Class<YanXuanExpressResult> getResultClass() {
        return YanXuanExpressResult.class;
    }
}
