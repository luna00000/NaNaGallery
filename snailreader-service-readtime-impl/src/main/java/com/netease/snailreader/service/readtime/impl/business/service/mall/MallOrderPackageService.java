package com.netease.snailreader.service.readtime.impl.business.service.mall;

import java.util.Collection;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.service.readtime.impl.dao.mapper.mall.MallOrderPackageMapper;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallOrderPackage;

/**
 * @author xuqiang
 * @since 2019-02-28
 */
@Service
public class MallOrderPackageService {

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
}
