package com.netease.snailreader.service.readtime.impl.business.facade;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.api.entity.pay.WithholdInfo;
import com.netease.snailreader.service.readtime.impl.business.service.ReadTimeGoodService;
import com.netease.snailreader.service.readtime.impl.business.service.withhold.UserWithholdContractService;
import com.netease.snailreader.service.readtime.impl.business.service.withhold.UserWithholdGoodService;
import com.netease.snailreader.service.readtime.impl.entity.withhold.UserWithholdContract;
import com.netease.snailreader.service.readtime.impl.entity.withhold.UserWithholdGood;

/**
 * @author xuqiang
 */
@Service
public class ContractFacade {

    @Autowired
    private ReadTimeGoodService readTimeGoodService;

    @Autowired
    private UserWithholdContractService userWithholdContractService;

    @Autowired
    private UserWithholdGoodService userWithholdGoodService;

    public WithholdInfo getWithholdInfo(long userId) {
        WithholdInfo withholdInfo = new WithholdInfo();
        UserWithholdContract contract = userWithholdContractService.getUserContract(userId);
        if (contract != null) {
            withholdInfo.setWithhold(true);
            withholdInfo.setContractTime(contract.getContractTime());
            withholdInfo.setContractType(contract.getType());
            UserWithholdGood withholdGood = userWithholdGoodService.getUserWithholdGood(userId);
            if (withholdGood == null) {
                throw new IllegalStateException("userWithholdGood status not meet userWithholdContract");
            }
            withholdInfo.setNextWithholdTime(withholdGood.getNextWithholdTime());
            withholdInfo.setWithholdGood(readTimeGoodService.getGood(withholdGood.getGoodId()));
        } else {
            withholdInfo.setWithhold(false);
        }
        return withholdInfo;
    }
}
