package com.netease.snailreader.service.readtime.impl;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.math.RandomUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.Service;
import org.joda.time.DateTime;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationAdapter;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.kv.KvService;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.component.uri.UriBuilder;
import com.netease.snailreader.service.common.api.YunXinService;
import com.netease.snailreader.service.readtime.api.PayService;
import com.netease.snailreader.service.readtime.api.entity.pay.AppleIapCallbackRequest;
import com.netease.snailreader.service.readtime.api.entity.pay.ContractCallbackResult;
import com.netease.snailreader.service.readtime.api.entity.pay.IapReceiptInfo;
import com.netease.snailreader.service.readtime.api.entity.pay.PayCallbackResult;
import com.netease.snailreader.service.readtime.api.entity.pay.PayInfo;
import com.netease.snailreader.service.readtime.api.entity.pay.PayInspireRequest;
import com.netease.snailreader.service.readtime.api.entity.pay.PayInspireResult;
import com.netease.snailreader.service.readtime.api.entity.pay.PayRequest;
import com.netease.snailreader.service.readtime.api.entity.pay.PayUrlRequest;
import com.netease.snailreader.service.readtime.api.entity.pay.ReadTimeGood;
import com.netease.snailreader.service.readtime.api.entity.pay.RefundRequest;
import com.netease.snailreader.service.readtime.api.entity.pay.WithholdInfo;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;
import com.netease.snailreader.service.readtime.impl.business.facade.ContractFacade;
import com.netease.snailreader.service.readtime.impl.business.message.listener.pay.PayMessageListener;
import com.netease.snailreader.service.readtime.impl.business.service.IapBindService;
import com.netease.snailreader.service.readtime.impl.business.service.ItunesService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalUserCoinService;
import com.netease.snailreader.service.readtime.impl.business.service.PayInspireService;
import com.netease.snailreader.service.readtime.impl.business.service.ReadTimeGoodService;
import com.netease.snailreader.service.readtime.impl.business.service.ReadTimeTradeService;
import com.netease.snailreader.service.readtime.impl.business.service.RefundTradeService;
import com.netease.snailreader.service.readtime.impl.business.service.UserService;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.TradeType;
import com.netease.snailreader.service.readtime.impl.constant.UserCoinGainWay;
import com.netease.snailreader.service.readtime.impl.constant.UserCoinType;
import com.netease.snailreader.service.readtime.impl.entity.IapBind;
import com.netease.snailreader.service.readtime.impl.entity.PayInspire;
import com.netease.snailreader.service.readtime.impl.entity.PayInspireConfig;
import com.netease.snailreader.service.readtime.impl.entity.PayTrade;
import com.netease.snailreader.service.readtime.impl.entity.RefundTrade;
import com.netease.snailreader.service.readtime.impl.entity.User;
import com.netease.snailreader.service.readtime.impl.entity.trade.ReadTimeTrade;
import com.netease.snailreader.service.readtime.impl.helper.pay.PayHelper;
import com.netease.snailreader.service.readtime.impl.helper.pay.TradeGenerator;

/**
 * @author baizhichao
 */
@Service
public class PayServiceImpl extends PayCallbackSupport implements PayService, PayMessageListener {

    private final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(getClass());

    @Autowired
    @Qualifier("redisKvService")
    private KvService kvService;

    @Autowired
    private YunXinService yunXinService;

    @Autowired
    private UserService userService;

    @Autowired
    private ReadTimeGoodService readTimeGoodService;

    @Autowired
    private ReadTimeTradeService readTimeTradeService;

    @Autowired
    private IapBindService iapBindService;

    @Autowired
    private ItunesService itunesService;

    @Autowired
    private ContractFacade contractFacade;

    @Autowired
    private RefundTradeService refundTradeService;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private PayInspireService payInspireService;

    @Autowired
    private LocalUserCoinService localUserCoinService;

    @Autowired(required = false)
    private List<TradeGenerator> tradeGenerators;

    @Override
    public List<ReadTimeGood> getGoods() throws ReadTimeServiceException {
        return readTimeGoodService.getAvailableGoods();
    }

    @Override
    public List<ReadTimeGood> getGoods(String itunesId) throws ReadTimeServiceException {
        return readTimeGoodService.getAvailableGoods(itunesId);
    }

    @Override
    public ReadTimeGood getGood(long goodId) throws ReadTimeServiceException {
        return readTimeGoodService.getGood(goodId);
    }

    @Override
    public Map<Long, ReadTimeGood> getGoodMap(Collection<Long> goodIds) {
        return readTimeGoodService.getGoodMap(goodIds);
    }

    @Override
    public PayInfo getPayParams(long userId, ReadTimeGood good, String payMethod, String clientPlatform,
                                String deviceId, String ip, String notifyUrl,
                                Map<String, String> extraMap) throws ReadTimeServiceException {
        return getPayParamsV2(userId, good, payMethod, clientPlatform, deviceId, null, ip, notifyUrl, extraMap);
    }

    @Override
    public PayInfo getPayUrl(long userId, ReadTimeGood good, String payMethod, String clientPlatform, String deviceId,
                             String ip, String notifyUrl, String returnUrl,
                             Map<String, String> extraMap) throws ReadTimeServiceException {
        return getPayUrlV2(userId, good, payMethod, clientPlatform, deviceId, null, ip, notifyUrl, returnUrl, extraMap);
    }

    @Override
    public PayInfo getPayParamsV2(long userId, ReadTimeGood good, String payMethod, String clientPlatform,
                                  String deviceId, String channelId, String ip, String notifyUrl,
                                  Map<String, String> extraMap) throws ReadTimeServiceException {
        ReadTimeTrade trade = newReadTimeTrade(userId, good, payMethod, clientPlatform, deviceId, channelId, ip);
        return getPayParams(trade, good, notifyUrl, extraMap);
    }

    @Override
    public PayInfo getPayUrlV2(long userId, ReadTimeGood good, String payMethod, String clientPlatform, String deviceId,
                               String channelId, String ip, String notifyUrl, String returnUrl,
                               Map<String, String> extraMap) throws ReadTimeServiceException {
        ReadTimeTrade trade = newReadTimeTrade(userId, good, payMethod, clientPlatform, deviceId, channelId, ip);
        if (StringUtils.isNotEmpty(returnUrl)) {
            UriBuilder uri = new UriBuilder(returnUrl);
            uri.set("tradeNo", trade.getTradeNo());
            returnUrl = uri.toUri();
        }
        return getPayUrl(trade, notifyUrl, returnUrl, extraMap);
    }

    @Override
    public PayInfo getPayParamsV3(PayRequest request) throws ReadTimeServiceException {
        PayTrade payTrade = generatePayTrade(request);
        return getPayParams(payTrade, null, request.getNotifyUrl(), request.getExtraMap());
    }

    @Override
    public PayInfo getPayUrlV3(PayUrlRequest request) {
        PayTrade payTrade = generatePayTrade(request);
        if (StringUtils.isNotEmpty(request.getReturnUrl())) {
            UriBuilder uri = new UriBuilder(request.getReturnUrl());
            uri.set("tradeNo", payTrade.getPlatformTradeNo());
            request.setReturnUrl(uri.toUri());
        }
        return getPayUrl(payTrade, request.getNotifyUrl(), request.getReturnUrl(), request.getExtraMap());
    }

    private PayTrade generatePayTrade(PayRequest request) {
        TradeType tradeType = TradeType.parse(request.getTradeType());
        if (tradeType == null) {
            throw new IllegalStateException("tradeType not provided");
        }
        PayTrade payTrade = null;
        if (tradeGenerators != null) {
            for (TradeGenerator tradeGenerator : tradeGenerators) {
                if (tradeGenerator.isSupportedType(tradeType)) {
                    payTrade = tradeGenerator.newTrade(request);
                    break;
                }
            }
        }
        if (payTrade == null) {
            throw new IllegalStateException("unsupported tradeType for " + tradeType);
        }
        return payTrade;
    }

    private ReadTimeTrade newReadTimeTrade(long userId, ReadTimeGood good, String payMethod, String clientPlatform,
                                           String deviceId, String channelId, String ip) {
        PayMethod payMethodEnum = parsePayMethod(payMethod);
        ReadTimeTrade trade = ReadTimeTrade
                .newInstance(userId, good, payMethodEnum, clientPlatform, deviceId, channelId, ip);
        try {
            readTimeTradeService.addReadTimeTrade(trade);
        } catch (Exception e) {
            logger.error("add readtime trade error", e);
            throw new ReadTimeServiceException(e);
        }
        return trade;
    }

    @Override
    public PayCallbackResult payCallback(Object callback, String payPlatform) throws ReadTimeServiceException {
        return super.payCallback(callback, payPlatform);
    }

    @Override
    public ContractCallbackResult contractCallback(Object callback, String platform) throws ReadTimeServiceException {
        return super.contractCallback(callback, platform);
    }

    @Override
    public IapReceiptInfo appleIapCallbackV3(String receipt, long userId, String clientPlatform, String deviceId,
                                             String channelId, String ip) throws ReadTimeServiceException {
        AppleIapCallbackRequest request = new AppleIapCallbackRequest();
        request.setReceipt(receipt);
        request.setUserId(userId);
        request.setClientPlatform(clientPlatform);
        request.setDeviceId(deviceId);
        request.setChannelId(channelId);
        request.setIp(ip);
        return appleIapCallback(request);
    }

    @Override
    public IapReceiptInfo appleIapCallback(AppleIapCallbackRequest request) throws ReadTimeServiceException {
        ItunesService.ReceiptInfo receiptInfo = super
                .appleIapCallback(request.getReceipt(), request.getUserId(), request.getClientPlatform(),
                                  request.getDeviceId(), request.getChannelId(), request.getIp(),
                                  request.getGiftToken());
        return toIapReceiptInfo(request.getReceipt(), receiptInfo);
    }

    @Override
    @SuppressWarnings({ "deprecation" })
    public void appleIapFinish(long userId, Set<String> transactionIds) throws ReadTimeServiceException {
        super.appleIapFinish(userId, transactionIds);
    }

    @Override
    public void appleIapNotify(String callback) throws ReadTimeServiceException {
        /*
        JsonNode rootNode = JacksonUtil.readTree(callback);
        String notificationType = rootNode.get("notification_type").asText();
        if (StringUtil.in(notificationType, "INITIAL_BUY", "RENEWAL", "INTERACTIVE_RENEWAL")) {
            JsonNode latestReceiptNode = rootNode.get("latest_receipt");
            if (latestReceiptNode == null) {
                return;
            }

            ItunesService.ReceiptInfo receiptInfo = null;
            try {
                receiptInfo = itunesService.verifyReceipt(latestReceiptNode.asText(), false);
            } catch (Exception e) {
                logger.error("verify receipt error, receipt:{}", latestReceiptNode.asText(), e);
                throw new ReadTimeServiceException("verify receipt error, message:" + e.getMessage());
            }
            if (receiptInfo == null) {
                logger.warn("verify receipt fail, callback:{}", callback);
                return;
            }

            String clientPlatform = ClientPlatform.IPHONE.getStringValue();
            readTimeFacade.addIapTrades(0, receiptInfo, clientPlatform, null, null, null);
        } else if (StringUtil.in(notificationType, "CANCEL")) {
            //TODO 取消订阅
        }
        */
    }

    @Override
    public IapReceiptInfo getAppleIapInfo(String receipt) throws ReadTimeServiceException {
        ItunesService.ReceiptInfo receiptInfo = null;
        try {
            receiptInfo = itunesService.verifyReceipt(receipt, false);
        } catch (Exception e) {
            logger.error("verify receipt error, receipt:{}", receipt, e);
            throw new ReadTimeServiceException("verify receipt error, message:" + e.getMessage());
        }
        return toIapReceiptInfo(receipt, receiptInfo);
    }

    private IapReceiptInfo toIapReceiptInfo(String receipt, ItunesService.ReceiptInfo receiptInfo) {
        if (receiptInfo == null) {
            logger.warn("receiptInfo is null, receipt:{}", receipt);
            return null;
        }

        IapReceiptInfo result = new IapReceiptInfo();
        if (receiptInfo.isSingle()) {
            ItunesService.SingleReceiptInfo singleReceiptInfo = (ItunesService.SingleReceiptInfo) receiptInfo;
            if (singleReceiptInfo.hasLatestInfo()) {
                parseInfo(result, singleReceiptInfo.getLatestReceiptInfo());
            }
            if (singleReceiptInfo.hasLatestExpiredInfo()) {
                parseInfo(result, singleReceiptInfo.getLatestExpiredReceiptInfo());
            }
            parseInfo(result, singleReceiptInfo.getCurrentReceiptInfo());
        } else {
            ItunesService.MultiReceiptInfo multiReceiptInfo = (ItunesService.MultiReceiptInfo) receiptInfo;
            List<ItunesService.PurchaseInfo> infos =
                    multiReceiptInfo.hasLatestInfo() ? multiReceiptInfo.getLatestReceiptInfos()
                                                     : multiReceiptInfo.getCurrentReceiptInfos();
            for (ItunesService.PurchaseInfo info : infos) {
                parseInfo(result, info);
            }
        }

        return result;
    }

    private void parseInfo(IapReceiptInfo iapReceiptInfo, ItunesService.PurchaseInfo info) {
        iapReceiptInfo.addTransactionId(info.getTransactionId());

        if (!info.isRenewableTransaction()) {
            return;
        }

        long time = System.currentTimeMillis();
        boolean expired = info.getExpireTime() <= time;

        if (info.isTrialPeriod()) {
            if (!expired && iapReceiptInfo.getInTrialProductId() == null) {
                iapReceiptInfo.setInTrialProductId(info.getProductId());
            }
            if (!iapReceiptInfo.isTrialled()) {
                iapReceiptInfo.setTrialled(true);
            }
        }
        if (info.isInIntroOfferPeriod()) {
            if (!expired && iapReceiptInfo.getInIntroductoryProductId() == null) {
                iapReceiptInfo.setInIntroductoryProductId(info.getProductId());
            }
            if (!iapReceiptInfo.isIntroduced()) {
                iapReceiptInfo.setIntroduced(true);
            }
        }
    }

    @Override
    public long getAppleIapExpireTime(long userId) throws ReadTimeServiceException {
        List<IapBind> iapBinds = iapBindService.getIapBinds(userId);
        if (CollectionUtils.isEmpty(iapBinds)) {
            return 0;
        }
        return iapBinds.get(0).getExpireTime();
    }

    @Override
    public WithholdInfo getWithholdInfo(long userId) throws ReadTimeServiceException {
        return contractFacade.getWithholdInfo(userId);
    }

    @Override
    @Transactional
    public boolean refund(RefundRequest refundRequest) {
        PayMethod payMethod = PayMethod.parse(refundRequest.getPayMethod());
        if (payMethod == null) {
            throw new IllegalStateException("payMethod not found");
        }
        RefundTrade refundTrade = RefundTrade.newInstance(refundRequest, payMethod.getPayPlatform().getStringValue());
        refundTradeService.insert(refundTrade);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {
            @Override
            public void afterCommit() {
                Map<String, String> messageMap = new HashMap<>(3);
                messageMap.put("refundNo", refundTrade.getRefundNo());
                messageMap.put("payMethod", payMethod.getStringValue());
                messageMap.put("totalMoney", String.valueOf(refundRequest.getTotalMoney()));
                rabbitTemplate.convertAndSend(CommonConfig.MQ.DEFAULT_EXCHANGE, "pay.common.refund", messageMap);
            }
        });
        return true;
    }

    @Override
    public String weixinpayRefundCallback(String content) {
        return super.weixinpayRefundCallback(content);
    }

    @Override
    public void refund(RefundTrade refundTrade, PayMethod payMethod, int totalMoney) {
        PayHelper payHelper = getPayHelper(payMethod);
        try {
            boolean result = payHelper.refund(refundTrade, payMethod, totalMoney);
            if (!result) {
                throw new IllegalStateException("refund request return failed, refundNo: " + refundTrade.getRefundNo());
            }
        } catch (Exception e) {
            logger.error("refund error", e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public void onPayInspireUsed(PayInspire payInspire) {
        String key = keyMaker.make("usePayInspire", payInspire.getId());
        if (!kvService.getLock(key, DateConstants.SECONDS_PER_MINUTE)) {
            throw new IllegalStateException("get lock fail");
        }

        try {
            long userId = payInspire.getUserId();
            UserCoinGainWay gainWay = UserCoinGainWay.PAY_INSPIRE;
            SqlQuery sqlQuery = new SqlQuery().whereEquals("userId", userId).andEquals("gainWay", gainWay)
                                              .andEquals("relatedId", payInspire.getRelatedId());
            if (localUserCoinService.countRecord(sqlQuery) > 0) {
                return;
            }

            localUserCoinService.addUserCoins(userId, payInspire.getPlatform(), UserCoinType.FREELY.getIntValue(),
                                              payInspire.getCoins(), gainWay.getIntValue(), payInspire.getRelatedId(),
                                              null);

            //要保证payInspire.getCoins()是100的整数倍
            sendMessage(userId,
                        String.format("感谢你购买蜗牛Turbo会员，额外赠送你的%s个蜗牛壳已到账。\n[点我查看](%s)", payInspire.getCoins() / 100,
                                      CommonConfig.DEV_MODE ? "https://test.du.163.com/coin/index"
                                                            : "https://du.163.com/coin/index"));
        } finally {
            kvService.remove(key);
        }
    }

    private void sendMessage(long userId, String message) {
        if (StringUtils.isBlank(message)) {
            return;
        }

        try {
            User user = userService.getUser(userId);
            yunXinService.sendMessage(CommonConfig.UserId.UUID_WXN, user.getUuid(), message);
        } catch (Exception ignore) {
        }
    }

    @Override
    public PayInspireResult getPayInspire(PayInspireRequest request) {
        String key = keyMaker.make("payInspire", request.getUserId());
        if (!kvService.getLock(key, DateConstants.SECONDS_PER_MINUTE)) {
            return null;
        }

        try {
            DateTime dayZeroTime = new DateTime().withMillisOfDay(0);
            DateTime fromTime = dayZeroTime.withDayOfWeek(1);
            DateTime toTime = fromTime.plusDays(7);
            SqlQuery sqlQuery = new SqlQuery().whereEquals("userId", request.getUserId())
                                              .andGreaterThanEquals("createTime", fromTime.getMillis())
                                              .andLessThan("createTime", toTime.getMillis()).orderDesc("createTime");
            PayInspire oldPayInspire = payInspireService.getBySqlQuery(sqlQuery);
            PayInspire newPayInspire = null;
            if (oldPayInspire == null) {
                newPayInspire = newPayInspire(request);
            } else if (oldPayInspire.getCreateTime() < dayZeroTime.getMillis()) {
                if (RandomUtils.nextInt(3) == 0) {
                    newPayInspire = newPayInspire(request);
                }
            } else if (CommonConfig.DEV_MODE) {
                newPayInspire = newPayInspire(request);
            }

            if (newPayInspire == null) {
                return null;
            }

            payInspireService.addInspire(newPayInspire);
            PayInspireResult result = new PayInspireResult();
            result.setToken(newPayInspire.getToken());
            result.setGoodId(newPayInspire.getGoodId());
            result.setCoins(newPayInspire.getCoins());
            return result;
        } finally {
            kvService.remove(key);
        }
    }

    private static Map<Integer, PayInspireConfig> configMap = new HashMap<>();

    static {
        configMap.put(1, new PayInspireConfig(1, 100, 300));
        configMap.put(7, new PayInspireConfig(7, 100, 300));
        configMap.put(30, new PayInspireConfig(30, 600, 1200));
        configMap.put(180, new PayInspireConfig(180, 3700, 7400));
        configMap.put(365, new PayInspireConfig(365, 7500, 15000));
    }

    private PayInspire newPayInspire(PayInspireRequest request) {
        ReadTimeGood good = request.getGood();
        PayInspireConfig config = configMap.get(good.getDays());
        if (config == null) {
            return null;
        }
        int coins = config.randomCoins();
        return PayInspire.newInstance(request.getUserId(), request.getPlatform(), good.getGoodId(), coins);
    }
}
