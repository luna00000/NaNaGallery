package com.netease.snailreader.service.readtime.impl.entity.mall;

import java.io.Serializable;

import org.joda.time.DateTime;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;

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
        // todo: expTime and confirmTime
        return mallOrderPackage;
    }

    public static void main(String[] args) {
        String time = "2019-02-28 17:39:20";
        DateTimeFormatter formatter = DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss");
        DateTime dt = formatter.parseDateTime(time);
        System.out.println(dt.getMillis());
    }
}
