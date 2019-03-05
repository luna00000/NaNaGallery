package com.netease.snailreader.service.readtime.impl.dao.mapper.mall;

import com.netease.snailreader.common.component.sql.mapper.InsertCommonMapper;
import com.netease.snailreader.common.component.sql.mapper.PartiallySelectCommonMapper;
import com.netease.snailreader.common.component.sql.mapper.SelectCommonMapper;
import com.netease.snailreader.common.component.sql.mapper.UpdateCommonMapper;
import com.netease.snailreader.common.ext.mybatis.annotation.Table;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallOrderPackage;

/**
 * @author xuqiang
 */
@Table("Mall_OrderPackage")
public interface MallOrderPackageMapper extends SelectCommonMapper<MallOrderPackage>, PartiallySelectCommonMapper<MallOrderPackage>, InsertCommonMapper<MallOrderPackage>, UpdateCommonMapper<MallOrderPackage> {
}
