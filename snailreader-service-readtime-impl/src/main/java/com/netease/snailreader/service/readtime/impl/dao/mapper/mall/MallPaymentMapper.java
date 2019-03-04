package com.netease.snailreader.service.readtime.impl.dao.mapper.mall;

import com.netease.snailreader.common.component.sql.mapper.InsertCommonMapper;
import com.netease.snailreader.common.component.sql.mapper.SelectCommonMapper;
import com.netease.snailreader.common.ext.mybatis.annotation.Table;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallPayment;

/**
 * @author xuqiang
 * @since 2019-02-28
 */
@Table("Mall_Payment")
public interface MallPaymentMapper extends SelectCommonMapper<MallPayment>, InsertCommonMapper<MallPayment> {
}
