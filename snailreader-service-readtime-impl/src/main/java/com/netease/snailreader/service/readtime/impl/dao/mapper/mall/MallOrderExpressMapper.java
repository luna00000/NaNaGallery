package com.netease.snailreader.service.readtime.impl.dao.mapper.mall;

import com.netease.snailreader.common.component.sql.mapper.InsertCommonMapper;
import com.netease.snailreader.common.component.sql.mapper.PartiallySelectCommonMapper;
import com.netease.snailreader.common.component.sql.mapper.SelectCommonMapper;
import com.netease.snailreader.common.component.sql.mapper.UpdateCommonMapper;
import com.netease.snailreader.common.ext.mybatis.annotation.Table;
import com.netease.snailreader.service.readtime.api.entity.mall.MallOrderExpress;

/**
 * @author xuqiang
 * @since 2019-03-04
 */
@Table("Mall_OrderExpress")
public interface MallOrderExpressMapper extends SelectCommonMapper<MallOrderExpress>, PartiallySelectCommonMapper<MallOrderExpress>, InsertCommonMapper<MallOrderExpress>, UpdateCommonMapper<MallOrderExpress> {
}
