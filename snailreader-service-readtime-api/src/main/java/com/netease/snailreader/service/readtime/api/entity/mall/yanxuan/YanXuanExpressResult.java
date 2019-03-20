package com.netease.snailreader.service.readtime.api.entity.mall.yanxuan;

import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.netease.snailreader.service.readtime.api.util.Util;

/**
 * @author baizhichao
 */
public class YanXuanExpressResult implements Serializable {
    private static final long serialVersionUID = 2808328456264721510L;

    private String company;

    private String number;

    private List<ExpressTrack> content;

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public List<ExpressTrack> getContent() {
        return content;
    }

    public void setContent(List<ExpressTrack> content) {
        this.content = content;
    }

    public static class ExpressTrack implements Serializable {

        private static final long serialVersionUID = -6613179401647829056L;

        private String time;

        private String desc;

        public String getTime() {
            return time;
        }

        @JsonIgnore
        public long getTimeMills() {
            return Util.parseTime(time, "yyyy-MM-dd HH:mm:ss");
        }

        public void setTime(String time) {
            this.time = time;
        }

        public String getDesc() {
            return desc;
        }

        public void setDesc(String desc) {
            this.desc = desc;
        }
    }
}
