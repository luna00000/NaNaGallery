package com.netease.snailreader.service.readtime.impl.dao.mapper;

import com.netease.snailreader.common.component.sql.mapper.PartiallySelectCommonMapper;
import com.netease.snailreader.common.component.util.Pair;
import com.netease.snailreader.common.ext.mybatis.annotation.Table;

/**
 * @author xuqiang
 */
@Table("ReadTimeTrade")
public interface ReadTimeTradeLongLongPairMapper extends PartiallySelectCommonMapper<Pair<Long, Long>> {
}
