package com.netease.snailreader.service.readtime.impl.dao.mapper;

import com.netease.snailreader.common.component.sql.mapper.InsertCommonMapper;
import com.netease.snailreader.common.component.sql.mapper.SelectCommonMapper;
import com.netease.snailreader.common.component.sql.mapper.UpdateCommonMapper;
import com.netease.snailreader.common.ext.mybatis.annotation.Table;
import com.netease.snailreader.service.readtime.impl.entity.RefundTrade;

/**
 * @author xuqiang
 * @since 2019-03-07
 */
@Table("RefundTrade")
public interface RefundTradeMapper extends SelectCommonMapper<RefundTrade>, InsertCommonMapper<RefundTrade>, UpdateCommonMapper<RefundTrade> {
}
