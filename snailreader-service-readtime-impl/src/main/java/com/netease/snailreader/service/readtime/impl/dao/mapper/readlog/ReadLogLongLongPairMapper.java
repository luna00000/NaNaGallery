package com.netease.snailreader.service.readtime.impl.dao.mapper.readlog;

import com.netease.snailreader.common.component.sql.mapper.PartiallySelectCommonMapper;
import com.netease.snailreader.common.component.util.Pair;
import com.netease.snailreader.common.ext.mybatis.annotation.Table;

/**
 * Created On 03/28 2018
 *
 * @author hzpengjunjian@corp.netease.com
 */
@Table("ReadLog")
public interface ReadLogLongLongPairMapper extends PartiallySelectCommonMapper<Pair<Long, Long>> {
}
