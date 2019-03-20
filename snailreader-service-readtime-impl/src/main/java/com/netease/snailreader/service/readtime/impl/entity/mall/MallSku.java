package com.netease.snailreader.service.readtime.impl.entity.mall;

import java.io.Serializable;

import lombok.Getter;
import lombok.Setter;

/**
 * @author xuqiang
 * @since 2019-02-27
 */
@Getter
@Setter
public class MallSku implements Serializable {

    private static final long serialVersionUID = 3875215813697686392L;

    private String skuId;

    private long productId;

    private String name;

    private String mainImage;

    private int money;

    private int originalMoney;

    private int inventory;

    private int status;

    private String attachInfo;

    private int orderIndex;

    private long createTime;

    private long updateTime;
}