package com.netease.snailreader.service.readtime.impl.dao.mapper.mall;

import com.netease.snailreader.common.component.sql.mapper.InsertCommonMapper;
import com.netease.snailreader.common.component.sql.mapper.PartiallySelectCommonMapper;
import com.netease.snailreader.common.component.sql.mapper.SelectCommonMapper;
import com.netease.snailreader.common.component.sql.mapper.UpdateCommonMapper;
import com.netease.snailreader.common.ext.mybatis.annotation.Table;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallOrder;

/**
 * @author xuqiang
 * @since 2019-02-26
 */
@Table("Mall_Order")
public interface MallOrderMapper extends SelectCommonMapper<MallOrder>, PartiallySelectCommonMapper<MallOrder>, InsertCommonMapper<MallOrder>, UpdateCommonMapper<MallOrder> {
}
