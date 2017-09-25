package com.netease.snailreader.service.readtime;

import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.netease.snailreader.service.readtime.impl.task.CalcBookCostCoinsTask;

/**
 * Created On 09/12 2017
 *
 * @author hzpengjunjian@corp.netease.com
 */
public class CalcBookCostCoins extends BaseTest {

    @Autowired
    private CalcBookCostCoinsTask calcBookCostCoinsTask;

    @Test
    public void test() {
        calcBookCostCoinsTask.execute();
    }
}
