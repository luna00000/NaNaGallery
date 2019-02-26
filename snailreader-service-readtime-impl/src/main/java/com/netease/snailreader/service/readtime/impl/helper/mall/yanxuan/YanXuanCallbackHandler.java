package com.netease.snailreader.service.readtime.impl.helper.mall.yanxuan;

import java.util.Map;
import java.util.Set;

/**
 * @author baizhichao
 */
public interface YanXuanCallbackHandler {

    Set<String> getSupportMethods();

    void handle(String method, Map<String, String> map);
}
