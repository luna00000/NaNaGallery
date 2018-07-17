package com.netease.snailreader.service.readtime.impl.business.service.freelocation;

import java.util.Collection;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.impl.dao.mapper.freelocation.FreeLocationStatisMapper;
import com.netease.snailreader.service.readtime.impl.entity.free.FreeLocationStatis;

@Service
public class FreeLocationStatisService {

    @Autowired
    private FreeLocationStatisMapper mapper;
    
    public void addOrUpdate(Collection<FreeLocationStatis> freeLogs) {
        if(CollectionUtils.isEmpty(freeLogs)) {
            return;
        }
        mapper.addFreeLogs(freeLogs);
    }
}
