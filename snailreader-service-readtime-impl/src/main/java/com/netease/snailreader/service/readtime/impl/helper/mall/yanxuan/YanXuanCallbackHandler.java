package com.netease.snailreader.service.readtime.impl.helper.mall.yanxuan;

import java.util.Map;

/**
 * @author baizhichao
 */
public interface YanXuanCallbackHandler {

    boolean support(String method);

    void handle(Map<String, String> map);
}
