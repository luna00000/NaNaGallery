package com.netease.snailreader.service.readtime.impl.business.service.mall;

import java.util.Collection;
import java.util.List;
import java.util.Set;

import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.common.collect.Sets;
import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.component.sql.SqlUpdate;
import com.netease.snailreader.service.readtime.impl.constant.YanXuanPackageStatus;
import com.netease.snailreader.service.readtime.impl.dao.mapper.mall.MallOrderPackageMapper;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallOrderPackage;

/**
 * @author xuqiang
 * @since 2019-02-28
 */
@Service
public class MallOrderPackageService {

    private static final Logger logger = LoggerFactory.getLogger("MALL");

    @Autowired
    private MallOrderPackageMapper mallOrderPackageMapper;

    public void addOrderPackages(Collection<MallOrderPackage> packages) {
        if (CollectionUtils.isEmpty(packages)) {
            return;
        }
        SqlInsert sqlInsert = new SqlInsert().mappingAllFields(MallOrderPackage.class).onDuplicatedKey()
                                             .updateValues("expressCompany", "expressNo", "expCreateTime",
                                                           "confirmTime", "packageStatus");
        mallOrderPackageMapper.insertCollection(sqlInsert, packages);
    }

    public void updatePackageStatus(MallOrderPackage orderPackage, YanXuanPackageStatus targetStatus,
                                    Collection<YanXuanPackageStatus> updatableStatues, boolean checkCount) {
        orderPackage.setPackageStatus(targetStatus.getStringValue());
        SqlUpdate sqlUpdate = new SqlUpdate().setFields("packageStatus")
                                             .whereEquals("packageId", orderPackage.getPackageId())
                                             .andEquals("orderId", orderPackage.getOrderId())
                                             .andIn("packageStatus", updatableStatues);
        int count = mallOrderPackageMapper.update(sqlUpdate, orderPackage);
        if (checkCount && count != 1) {
            logger.error("update packageStatus error, targetStatus: {}, sourceStatuses: {}, updateCount: {}",
                         targetStatus, updatableStatues, count);
            throw new IllegalStateException("update packageStatus error");
        }
    }

    public void updatePackageAsDelivered(MallOrderPackage orderPackage) {
        Set<YanXuanPackageStatus> updatableStatuses = Sets.newHashSet(YanXuanPackageStatus.WAITING_DELIVERY,
                                                                      YanXuanPackageStatus.START_DELIVERY);
        updatePackageStatus(orderPackage, YanXuanPackageStatus.START_DELIVERY, updatableStatuses, true);
    }

    public MallOrderPackage getPackage(long packageId) {
        SqlQuery sqlQuery = new SqlQuery().whereEquals("packageId", packageId);
        return mallOrderPackageMapper.selectOne(sqlQuery);
    }

    public List<MallOrderPackage> getPackages(long orderId) {
        SqlQuery sqlQuery = new SqlQuery().whereEquals("orderId", orderId);
        return mallOrderPackageMapper.partiallySelectListNoLimit(sqlQuery);
    }
}
