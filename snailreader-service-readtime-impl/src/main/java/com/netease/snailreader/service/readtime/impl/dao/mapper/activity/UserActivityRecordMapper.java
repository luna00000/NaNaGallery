package com.netease.snailreader.service.readtime.impl.dao.mapper.activity;

import com.netease.snailreader.common.component.sql.mapper.InsertCommonMapper;
import com.netease.snailreader.common.component.sql.mapper.PartiallySelectCommonMapper;
import com.netease.snailreader.common.component.sql.mapper.SelectCommonMapper;
import com.netease.snailreader.service.readtime.impl.entity.activity.UserActivityRecord;

/**
 * Created On 08/09 2017
 *
 * @author hzpengjunjian@corp.netease.com
 */
public interface UserActivityRecordMapper extends InsertCommonMapper<UserActivityRecord>, PartiallySelectCommonMapper<UserActivityRecord>, SelectCommonMapper<UserActivityRecord> {

}
