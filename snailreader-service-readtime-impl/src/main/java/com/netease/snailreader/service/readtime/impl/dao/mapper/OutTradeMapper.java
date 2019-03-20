package com.netease.snailreader.service.readtime.impl.dao.mapper;

import com.netease.snailreader.common.component.sql.mapper.SelectCommonMapper;
import com.netease.snailreader.common.ext.mybatis.annotation.Table;
import com.netease.snailreader.service.readtime.impl.entity.OutTrade;

/**
 * @author xuqiang
 */
@Table("Out_Trade")
public interface OutTradeMapper extends SelectCommonMapper<OutTrade> {

    int addOutTrade(OutTrade trade);
}
