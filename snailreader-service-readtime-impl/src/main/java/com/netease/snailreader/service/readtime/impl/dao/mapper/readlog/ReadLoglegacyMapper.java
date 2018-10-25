package com.netease.snailreader.service.readtime.impl.dao.mapper.readlog;

import com.netease.snailreader.common.component.sql.mapper.CommonMapper;
import com.netease.snailreader.common.ext.mybatis.annotation.Table;
import com.netease.snailreader.service.readtime.impl.entity.ReadLogLegacy;

/**
 * @author baizhichao
 */
@Table("ReadLogLegacy")
public interface ReadLoglegacyMapper extends CommonMapper<ReadLogLegacy> {
}
