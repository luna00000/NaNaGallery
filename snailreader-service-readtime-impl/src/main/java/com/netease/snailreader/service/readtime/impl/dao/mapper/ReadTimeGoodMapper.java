package com.netease.snailreader.service.readtime.impl.dao.mapper;

import com.netease.snailreader.common.component.sql.mapper.SelectCommonMapper;
import com.netease.snailreader.common.ext.mybatis.annotation.Table;
import com.netease.snailreader.service.readtime.api.entity.pay.ReadTimeGood;

/**
 * @author baizhichao
 */
@Table("ReadTimeGood")
public interface ReadTimeGoodMapper extends SelectCommonMapper<ReadTimeGood> {
}
