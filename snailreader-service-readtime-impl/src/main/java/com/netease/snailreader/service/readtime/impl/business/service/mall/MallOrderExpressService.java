package com.netease.snailreader.service.readtime.impl.business.service.mall;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.component.sql.SqlUpdate;
import com.netease.snailreader.service.readtime.impl.dao.mapper.mall.MallOrderExpressMapper;
import com.netease.snailreader.service.readtime.api.entity.mall.MallOrderExpress;

/**
 * @author xuqiang
 * @since 2019-03-04
 */
@Service
public class MallOrderExpressService {

    @Autowired
    private MallOrderExpressMapper mallOrderExpressMapper;

    SqlInsert sqlInsert = new SqlInsert().mappingAllFields(MallOrderExpress.class, "id").mappingLiteral("id", "seq")
                                         .onDuplicatedKey()
                                         .updateValues("packageId", "expressCompany", "expressNo", "updateTime");

    public void addMallOrderExpresses(Collection<MallOrderExpress> mallOrderExpresses) {
        if (CollectionUtils.isEmpty(mallOrderExpresses)) {
            return;
        }
        mallOrderExpressMapper.insertCollection(sqlInsert, mallOrderExpresses);
    }

    public void addMallOrderExpress(MallOrderExpress express) {
        mallOrderExpressMapper.insertOne(sqlInsert, express);
    }

    public List<MallOrderExpress> getOrderExpresses(long orderId, long userId) {
        SqlQuery sqlQuery = new SqlQuery().whereEquals("orderId", orderId).andEquals("userId", userId)
                                          .orderAsc("createTime");
        return mallOrderExpressMapper.partiallySelectListNoLimit(sqlQuery);
    }

    public List<MallOrderExpress> getOrderExpresses(Collection<Long> orderIds) {
        if (CollectionUtils.isEmpty(orderIds)) {
            return Collections.emptyList();
        }
        SqlQuery sqlQuery = new SqlQuery().whereIn("orderId", orderIds).orderAsc("createTime");
        return mallOrderExpressMapper.partiallySelectListNoLimit(sqlQuery);
    }

    public List<MallOrderExpress> getExpressesByPackageIds(long userId, Collection<String> packageIds) {
        if (CollectionUtils.isEmpty(packageIds)) {
            return Collections.emptyList();
        }
        SqlQuery sqlQuery = new SqlQuery().whereEquals("userId", userId).andIn("packageId", packageIds)
                                          .orderAsc("createTime");
        return mallOrderExpressMapper.partiallySelectListNoLimit(sqlQuery);
    }

    public void updateExpressTrack(MallOrderExpress express) {
        SqlUpdate sqlUpdate = new SqlUpdate().setFields("expressTrack").whereEquals("id", express.getId());
        mallOrderExpressMapper.update(sqlUpdate, express);
    }
}
