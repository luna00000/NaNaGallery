package com.netease.snailreader.service.readtime.impl.dao.mapper;

import com.netease.snailreader.common.component.sql.mapper.SelectCommonMapper;
import com.netease.snailreader.common.ext.mybatis.annotation.Table;
import com.netease.snailreader.service.readtime.impl.entity.ReadTimeGrant;

/**
 * @author baizhichao
 */
@Table("ReadTimeGrant")
public interface ReadTimeGrantMapper extends SelectCommonMapper<ReadTimeGrant> {

    int addGrant(ReadTimeGrant grant);
}
