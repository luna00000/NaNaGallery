package com.netease.snailreader.service.readtime.impl.entity.mall;

import java.io.Serializable;

import com.netease.snailreader.common.ext.mybatis.annotation.KeyProperty;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanExpressDetailInfo;
import lombok.Getter;
import lombok.Setter;

/**
 * @author xuqiang
 * @since 2019-03-04
 */
@Getter
@Setter
public class MallOrderExpress implements Serializable {

    private static final long serialVersionUID = 1685763104047866359L;

    @KeyProperty
    private long id;

    private long userId;

    private long orderId;

    private String packageId;

    private String expressCompany;

    private String expressNo;

    private String expressTrack;

    private long createTime;

    private long updateTime;

    public static MallOrderExpress newInstance(MallOrderPackage orderPackage,
                                               YanXuanExpressDetailInfo expressDetailInfo) {
        MallOrderExpress orderExpress = new MallOrderExpress();
        long time = System.currentTimeMillis();
        orderExpress.setUserId(orderPackage.getUserId());
        orderExpress.setOrderId(orderPackage.getOrderId());
        orderExpress.setPackageId(orderPackage.getPackageId());
        orderExpress.setExpressCompany(expressDetailInfo.getExpressCompany());
        orderExpress.setExpressNo(expressDetailInfo.getExpressNo());
        orderExpress.setCreateTime(time);
        orderExpress.setUpdateTime(time);
        return orderExpress;
    }
}
