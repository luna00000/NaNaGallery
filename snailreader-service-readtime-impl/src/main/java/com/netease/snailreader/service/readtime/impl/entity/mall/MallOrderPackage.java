package com.netease.snailreader.service.readtime.impl.entity.mall;

import java.io.Serializable;

import com.netease.snailreader.common.ext.mybatis.annotation.KeyProperty;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderPackage;
import lombok.Getter;
import lombok.Setter;

/**
 * @author xuqiang
 * @since 2019-02-28
 */
@Getter
@Setter
public class MallOrderPackage implements Serializable {

    private static final long serialVersionUID = 1323199932473423928L;

    @KeyProperty
    private long id;

    private String packageId;

    private long userId;

    private long orderId;

    private String expressCompany;

    private String expressNo;

    private long expCreateTime;

    private long confirmTime;

    private String packageStatus;

    private long createTime;

    private long updateTime;

    public static MallOrderPackage newInstance(MallOrder mallOrder, YanXuanOrderPackage orderPackage) {
        MallOrderPackage mallOrderPackage = new MallOrderPackage();
        long time = System.currentTimeMillis();
        mallOrderPackage.setUserId(mallOrder.getUserId());
        mallOrderPackage.setOrderId(mallOrder.getOrderId());
        mallOrderPackage.setPackageId(orderPackage.getPackageId());
        mallOrderPackage.setExpressCompany(orderPackage.getExpressCompany());
        mallOrderPackage.setExpressNo(orderPackage.getExpressNo());
        mallOrderPackage.setPackageStatus(orderPackage.getPackageStatus());
        mallOrderPackage.setCreateTime(time);
        mallOrderPackage.setUpdateTime(time);
        mallOrderPackage.setConfirmTime(orderPackage.getConfirmTimeMills());
        mallOrderPackage.setExpCreateTime(orderPackage.getExpCreateTimeMills());
        return mallOrderPackage;
    }
}
