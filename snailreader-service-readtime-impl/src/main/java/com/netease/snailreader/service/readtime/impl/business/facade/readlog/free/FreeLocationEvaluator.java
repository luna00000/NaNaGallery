package com.netease.snailreader.service.readtime.impl.business.facade.readlog.free;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.netease.snailreader.service.readtime.api.entity.ReadLogResult;
import com.netease.snailreader.service.readtime.impl.business.service.PropertiesService;
import com.netease.snailreader.service.readtime.impl.constant.PropertyName;
import com.netease.snailreader.service.readtime.impl.constant.ReadFreeType;
import com.netease.snailreader.service.readtime.impl.entity.ClientInfo;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;
import com.netease.snailreader.service.readtime.impl.util.SimpleConfig;

/**
 * @author baizhichao
 */
@Service
@Order(10)
public class FreeLocationEvaluator extends AbstractFreeTypeEvaluator {

    @Autowired
    private PropertiesService propertiesService;

    private Supplier<Set<String>> cachedFreeWifiMacAddresses = Suppliers
            .memoizeWithExpiration(new Supplier<Set<String>>() {
                @Override
                public Set<String> get() {
                    SimpleConfig config = propertiesService.getConfig(PropertyName.FREE_WIFI_CONFIG);
                    Set<String> macAddresses = new HashSet<>();
                    for (Map.Entry<String, String> entry : config.entrySet()) {
                        if (entry.getKey().startsWith("mac.") && StringUtils.isNotBlank(entry.getValue())) {
                            macAddresses.add(entry.getValue());
                        }
                    }
                    return Collections.unmodifiableSet(macAddresses);
                }
            }, 1, TimeUnit.MINUTES);

    private boolean isFree(ReadLog readLog) {
        return cachedFreeWifiMacAddresses.get().contains(readLog.getWifiMacAddress());
    }

    @Override
    protected void evaluateInternal(long userId, List<ReadLog> readLogs, ClientInfo clientInfo, String clientIp,
                                    ReadLogResult result) {
        for (ReadLog readLog : readLogs) {
            if (isFree(readLog)) {
                readLog.setFree(ReadFreeType.LOCATION_FREE);
            }
        }
    }
}
