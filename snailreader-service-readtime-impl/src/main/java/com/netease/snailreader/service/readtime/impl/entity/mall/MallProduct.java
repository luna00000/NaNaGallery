package com.netease.snailreader.service.readtime.impl.entity.mall;

import java.io.Serializable;

import com.netease.snailreader.common.ext.mybatis.annotation.KeyProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * @author xuqiang
 * @since 2019-02-27
 */
@Getter
@Setter
public class MallProduct implements Serializable {

    private static final long serialVersionUID = -3304445445892662111L;

    @KeyProperty
    private long productId;

    private String name;

    private String description;

    private String mainImage;

    private String listImages;

    private int status;

    private long categoryId;

    private String author;

    private String publisher;

    private long createTime;

    private long updateTime;
}
