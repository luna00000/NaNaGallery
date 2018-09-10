package com.netease.snailreader.service.readtime.impl.dao.mapper.readlog;

import com.netease.snailreader.common.component.sql.mapper.InsertCommonMapper;
import com.netease.snailreader.common.ext.mybatis.annotation.Table;
import com.netease.snailreader.service.readtime.impl.entity.ReadLogStatis;

/**
 * Created On 01/09 2018
 *
 * @author hzpengjunjian@corp.netease.com
 */
@Table("BookReadLogStatis")
public interface BookReadLogStatisMapper extends InsertCommonMapper<ReadLogStatis> {
}
