package com.netease.snailreader.service.readtime.impl.dao.mapper.mall;

import org.apache.ibatis.annotations.Param;

import com.netease.snailreader.common.component.sql.mapper.SelectCommonMapper;
import com.netease.snailreader.common.ext.mybatis.annotation.Table;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallSku;

/**
 * @author xuqiang
 * @since 2019-02-27
 */
@Table("Mall_Sku")
public interface MallSkuMapper extends SelectCommonMapper<MallSku> {

    public int decInventory(@Param("skuId") String skuId, @Param("count") int count);

    public int incInventory(@Param("skuId") String skuId, @Param("count") int count);

    public int syncInventory(@Param("skuId") String skuId, @Param("count") int count);
}
