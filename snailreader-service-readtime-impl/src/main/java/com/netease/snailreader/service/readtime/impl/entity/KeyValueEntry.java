package com.netease.snailreader.service.readtime.impl.entity;

import java.util.Map;

/**
 * Created On 09/12 2017
 *
 * @author hzpengjunjian@corp.netease.com
 */
public class KeyValueEntry<K, V> implements Map.Entry<K, V> {

    private K key;

    private V value;

    public K getKey() {
        return key;
    }

    public void setKey(K key) {
        this.key = key;
    }

    public V getValue() {
        return value;
    }

    public V setValue(V value) {
        return this.value = value;
    }
}
