package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.kv.KvService;
import com.netease.snailreader.common.util.CollectionUtil;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.dao.mapper.UserMapper;
import com.netease.snailreader.service.readtime.impl.entity.User;

/**
 * @author hzbaizhichao
 */
@Service
public class UserService {
    private static final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(UserService.class);

    private static final String NAMESPACE_USER_ID = "userByUserId";

    @Autowired
    private UserMapper userMapper;

    @Autowired
    @Qualifier("unionKvService")
    private KvService kvService;

    public User getUser(Long userId) {
        if (userId == null || userId <= 0) {
            return null;
        }
        return getUserMap(CollectionUtil.createSet(userId)).get(userId);
    }

    public List<User> getUsers(Collection<Long> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return new ArrayList<User>();
        }

        Map<Long, User> userMap = getUserMap(userIds);
        List<User> result = new ArrayList<User>(userIds.size());
        for (Long userId : userIds) {
            User user = userMap.get(userId);
            if (user != null) {
                result.add(user);
            }
        }
        return result;
    }

    public Map<Long, User> getUserMap(Collection<Long> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return new HashMap<Long, User>();
        }

        List<String> keys = new ArrayList<String>(userIds.size());
        for (Long userId : userIds) {
            keys.add(keyMaker.make(NAMESPACE_USER_ID, userId));
        }
        List<Object> cachedUsers = kvService.getMulti(keys);

        Map<Long, User> result = new HashMap<Long, User>(userIds.size());
        for (Object obj : cachedUsers) {
            User user = (User) obj;
            result.put(user.getUserId(), user);
        }

        Set<Long> userIdsNotCached = new HashSet<Long>(userIds);
        userIdsNotCached.removeAll(result.keySet());
        if (!userIdsNotCached.isEmpty()) {
            Map<Long, User> notCachedUsers = userMapper.getUserMap(userIdsNotCached);
            for (User user : notCachedUsers.values()) {
                setUserCache(user);
            }
            result.putAll(notCachedUsers);
        }

        return result;
    }

    private void setUserCache(User user) {
        String userIdKey = keyMaker.make(NAMESPACE_USER_ID, user.getUserId());
        kvService.set(userIdKey, user, DateConstants.SECONDS_PER_MINUTE);
    }
}
