package com.netease.snailreader.service.readtime.impl.business.service.mall;

import java.util.Collection;
import java.util.List;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.component.sql.SqlUpdate;
import com.netease.snailreader.service.readtime.impl.dao.mapper.mall.MallOrderDetailMapper;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallOrderDetail;

/**
 * @author xuqiang
 * @since 2019-02-26
 */
@Service
public class MallOrderDetailService {

    @Autowired
    private MallOrderDetailMapper mallOrderDetailMapper;

    public int insertOrderDetails(Collection<MallOrderDetail> mallOrderDetails) {
        SqlInsert sqlInsert = new SqlInsert()
                .mappingAllFields(MallOrderDetail.class, "id", "packageId", "expressCompany", "expressNo")
                .mappingLiteral("id", "seq");
        return mallOrderDetailMapper.insertCollection(sqlInsert, mallOrderDetails);
    }

    public void updateExpressInfo(long orderId, Collection<String> skuIds, String packageId, String expressCompany,
                                  String expressNo) {
        if (CollectionUtils.isEmpty(skuIds)) {
            return;
        }
        MallOrderDetail orderDetail = MallOrderDetail.newInstance(packageId, expressCompany, expressNo);
        SqlUpdate sqlUpdate = new SqlUpdate().setFields("packageId", "expressCompany", "expressNo")
                                             .whereEquals("orderId", orderId).andIn("skuId", skuIds);
        mallOrderDetailMapper.update(sqlUpdate, orderDetail);
    }

    public void updateRefundStatus(long id, int refundStatus) {
        SqlUpdate sqlUpdate = new SqlUpdate().setLiteral("refundStatus", refundStatus).whereEquals("id", id);
        mallOrderDetailMapper.update(sqlUpdate, null);
    }

    public List<MallOrderDetail> getMallOrderDetails(long userId, long orderId) {
        SqlQuery sqlQuery = new SqlQuery().whereEquals("userId", userId).andEquals("orderId", orderId);
        return mallOrderDetailMapper.partiallySelectListNoLimit(sqlQuery);
    }

    public MallOrderDetail getMallOrderDetail(long userId, long orderId, String skuId) {
        SqlQuery sqlQuery = new SqlQuery().whereEquals("userId", userId).andEquals("orderId", orderId)
                                          .andEquals("skuId", skuId);
        return mallOrderDetailMapper.selectOne(sqlQuery);
    }
}
