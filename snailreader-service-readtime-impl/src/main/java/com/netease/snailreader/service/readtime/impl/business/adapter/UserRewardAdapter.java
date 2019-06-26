package com.netease.snailreader.service.readtime.impl.business.adapter;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.service.account.api.AccountService;
import com.netease.snailreader.service.common.api.YunXinService;
import com.netease.snailreader.service.readtime.impl.business.service.UserService;
import com.netease.snailreader.service.readtime.impl.business.service.reward.UserRewardCashOutTradeService;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.reward.CashOutStatus;
import com.netease.snailreader.service.readtime.impl.constant.reward.IdentityStatus;
import com.netease.snailreader.service.readtime.impl.constant.reward.WeiXinRemitErrCode;
import com.netease.snailreader.service.readtime.impl.entity.User;
import com.netease.snailreader.service.readtime.impl.entity.reward.UserRewardCashOutTrade;
import com.netease.snailreader.service.readtime.impl.util.PrivateMessageBuilder;
import com.netease.snailreader.service.readtime.impl.util.SchemeUriBuilder;

@Service
public class UserRewardAdapter {

    private static final String CashOutUrl =
            CommonConfig.DEV_MODE ? "https://test.du.163.com/fe/client/recommend-reward/dist/index.html#/withdraw"
                                  : "https://du.163.com/fe/client/recommend-reward/dist/index.html#/withdraw";

    @Autowired
    private YunXinService yunXinService;

    @Autowired
    private UserRewardCashOutTradeService userRewardCashOutTradeService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private UserService userService;

    @Transactional(rollbackFor = Exception.class)
    public void cashOutFail(UserRewardCashOutTrade cashOutTrade, String operator, WeiXinRemitErrCode errCode) {
        cashOutTrade.setStatus(CashOutStatus.DENY);
        cashOutTrade.setOperator(operator);
        cashOutTrade.setRemark("姓名校验不通过");
        userRewardCashOutTradeService.updateCacheOut(cashOutTrade);
        accountService.updateIdentityStatus(cashOutTrade.getUserId(), IdentityStatus.Fail.getIntValue());
        User user = userService.getUser(cashOutTrade.getUserId());
        if(user == null) {
            return;
        }
        String link = SchemeUriBuilder.webview(CashOutUrl, true);
        String msg = PrivateMessageBuilder.newTextLinkBuilder(errCode.getMessage())
                                          .newLine().link("点我前往提现页面", link).build();
        try {
            yunXinService.sendMessage(CommonConfig.UserId.UUID_WXN, user.getUuid(), msg, errCode.getMessage());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
