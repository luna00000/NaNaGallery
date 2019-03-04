package com.netease.snailreader.service.readtime.impl.business.service.mall;

import java.util.Collection;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.service.readtime.impl.dao.mapper.mall.MallOrderExpressMapper;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallOrderExpress;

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
}
