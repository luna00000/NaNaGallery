package com.netease.snailreader.service.readtime.api.entity.mall.yanxuan;

/**
 * @author baizhichao
 */
public class YanXuanOrderResponse extends BaseYanXuanStringResponse<YanXuanOrderResult> {
    private static final long serialVersionUID = 5883272385639234043L;

    private YanXuanOrderResult parsedResult;

    public YanXuanOrderResult getParsedResult() {
        return parsedResult;
    }

    @Override
    public void setParsedResult(YanXuanOrderResult parsedResult) {
        this.parsedResult = parsedResult;
    }

    @Override
    public Class<YanXuanOrderResult> getResultClass() {
        return YanXuanOrderResult.class;
    }
}
