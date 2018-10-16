package com.netease.snailreader.service.readtime.impl.business.facade;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.api.entity.pay.WithholdInfo;
import com.netease.snailreader.service.readtime.impl.business.service.ReadTimeTradeService;
import com.netease.snailreader.service.readtime.impl.business.service.UserWithholdContractService;
import com.netease.snailreader.service.readtime.impl.entity.ReadTimeTrade;
import com.netease.snailreader.service.readtime.impl.entity.UserWithholdContract;

/**
 * @author xuqiang
 */
@Service
public class UserWithholdFacade {

    @Autowired
    private UserWithholdContractService userWithholdContractService;

    @Autowired
    private ReadTimeTradeService readTimeTradeService;

    public WithholdInfo getWithholdInfo(long userId) {
        WithholdInfo withholdInfo = new WithholdInfo();
        UserWithholdContract contract = userWithholdContractService.getUserContract(userId);
        if (contract != null) {
            withholdInfo.setWithhold(true);
            withholdInfo.setContractTime(contract.getContractTime());
            withholdInfo.setContractType(contract.getType());
            ReadTimeTrade trade = readTimeTradeService.getLastWithholdTrade(userId);
            if (trade != null) {
                withholdInfo.setLastWithholdTime(trade.getPayTime());
            }
        } else {
            withholdInfo.setWithhold(false);
        }
        return withholdInfo;
    }
}
