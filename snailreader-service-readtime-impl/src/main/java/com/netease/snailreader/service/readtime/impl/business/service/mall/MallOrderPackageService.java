package com.netease.snailreader.service.readtime.impl.business.service.mall;

import java.util.Collection;
import java.util.List;

import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.page.SqlPageQuery;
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
        SqlInsert sqlInsert = new SqlInsert().mappingAllFields(MallOrderPackage.class, "id").mappingLiteral("id", "seq")
                                             .onDuplicatedKey()
                                             .updateValues("expressCompany", "expressNo", "expCreateTime",
                                                           "confirmTime", "packageStatus");
        mallOrderPackageMapper.insertCollection(sqlInsert, packages);
    }

    public void updatePackageAsDelivered(MallOrderPackage orderPackage) {
        SqlUpdate sqlUpdate = new SqlUpdate().setFields("packageStatus", "expCreateTime")
                                             .whereEquals("packageId", orderPackage.getPackageId())
                                             .andEquals("orderId", orderPackage.getOrderId())
                                             .andEquals("packageStatus", YanXuanPackageStatus.WAITING_DELIVERY);
        int count = mallOrderPackageMapper.update(sqlUpdate, orderPackage);
        if (count != 1) {
            logger.error("update packageStatus as 'START_DELIVERY' error, packageId: {}, updateCount: {}",
                         orderPackage.getPackageId(), count);
            throw new IllegalStateException("update packageStatus as 'START_DELIVERY' error");
        }
    }

    public void updatePackageAsConfirmed(MallOrderPackage orderPackage) {
        SqlUpdate sqlUpdate = new SqlUpdate().setFields("packageStatus", "confirmTime")
                                             .whereEquals("packageId", orderPackage.getPackageId())
                                             .andEquals("orderId", orderPackage.getOrderId())
                                             .andEquals("packageStatus", YanXuanPackageStatus.START_DELIVERY);
        int count = mallOrderPackageMapper.update(sqlUpdate, orderPackage);
        if (count != 1) {
            logger.error("update packageStatus as 'WAITING_COMMENT' error, packageId: {}, updateCount: {}",
                         orderPackage.getPackageId(), count);
            throw new IllegalStateException("update packageStatus as 'WAITING_COMMENT' error");
        }
    }

    public MallOrderPackage getPackage(long packageId) {
        SqlQuery sqlQuery = new SqlQuery().whereEquals("packageId", packageId);
        return mallOrderPackageMapper.selectOne(sqlQuery);
    }

    public List<MallOrderPackage> getPackages(long orderId) {
        SqlQuery sqlQuery = new SqlQuery().whereEquals("orderId", orderId);
        return mallOrderPackageMapper.partiallySelectListNoLimit(sqlQuery);
    }

    public List<MallOrderPackage> partiallyGetPackages(SqlPageQuery sqlPageQuery) {
        return mallOrderPackageMapper.partiallySelectList(sqlPageQuery);
    }
}
