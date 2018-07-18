package com.netease.snailreader.service.readtime.impl.dao.mapper.freelocation;

import java.util.Collection;

import org.apache.ibatis.annotations.Param;

import com.netease.snailreader.common.component.intercept.Interceptable;
import com.netease.snailreader.common.component.intercept.InterceptableComponent;
import com.netease.snailreader.common.component.intercept.prevalid.annotation.NotEmpty;
import com.netease.snailreader.common.component.intercept.split.annotation.SplitParam;
import com.netease.snailreader.service.readtime.impl.entity.free.FreeLocationStatis;

public interface FreeLocationStatisMapper extends InterceptableComponent{

    @Interceptable
    public void addFreeLogs(@NotEmpty @SplitParam @Param("freeLogs") Collection<FreeLocationStatis> freeLogs);
}
