package com.netease.snailreader.service.readtime.impl.business.service;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.client.HttpClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.JsonNode;
import com.netease.snailreader.common.component.http.HttpClientService;
import com.netease.snailreader.common.component.http.httpclient.CachedHttpResponse;
import com.netease.snailreader.common.component.http.httpclient.HttpClientUtil;
import com.netease.snailreader.common.component.http.httpclient.PrepareRequest;
import com.netease.snailreader.common.component.nos.NosService;
import com.netease.snailreader.common.component.nos.PutObject;
import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;

/**
 * 苹果iap开发文档：https://developer.apple.com/library/content/documentation/NetworkingInternet/Conceptual/StoreKitGuide/Introduction.html
 * 凭证字段释义：https://developer.apple.com/library/content/releasenotes/General/ValidateAppStoreReceipt/Introduction.html
 *
 * @author baizhichao
 */
@Service
public class ItunesService {
    private static final Logger logger = LoggerFactory.getLogger(ItunesService.class);

    private static final String URL_RECEIPT_VERIFY = "https://buy.itunes.apple.com/verifyReceipt";

    private static final String URL_RECEIPT_VERIFY_SANDBOX = "https://sandbox.itunes.apple.com/verifyReceipt";

    private static final String PASSWORD =
            CommonConfig.DEV_MODE ? "f1e8ef5ed67840cd93e0a85a8322b003" : "afe5937e8d9c432190d1b562624e5842";

    private static final String BUNDLE_ID =
            CommonConfig.DEV_MODE ? "com.netease.demo.SnailReader" : "com.netease.SnailReader";

    @Autowired
    @Qualifier("publicNosService")
    private NosService nosService;

    private HttpClientService httpClientService;

    public ItunesService() {
        HttpClient httpClient = HttpClientUtil
                .makeHttpClient(null, null, null, null, null, null, 100, 10, 15, 3, true, true, true);
        httpClientService = new HttpClientService();
        httpClientService.setHttpClient(httpClient);
    }

    public ReceiptInfo verifyReceipt(String receipt, boolean sandbox) throws Exception {
        String url = sandbox ? URL_RECEIPT_VERIFY_SANDBOX : URL_RECEIPT_VERIFY;
        PrepareRequest request = httpClientService.preparePost(url);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("receipt-data", receipt);
        String password = PASSWORD;
        map.put("password", password);
        request.contentType(MediaType.APPLICATION_JSON_VALUE).requestEntity(JacksonUtil.toString(map));

        CachedHttpResponse response = request.send();
        if (!response.isStatusCodeOK()) {
            logger.error("verify receipt error, statusCode:{}", response.getStatusCode());
            throw new IllegalStateException("verify receipt failed");
        }

        JsonNode rootNode = JacksonUtil.readTree(response.getResponseText());
        if (!rootNode.has("status")) {
            return null;
        }

        int status = rootNode.get("status").asInt();
        if (status == 21007) {
            return verifyReceipt(receipt, true);
        } else if (status != 0 && status != 21006) {
            return null;
        }

        PutObject putObject = PutObject.create().uuidKey().input(receipt, "UTF-8").build();
        nosService.putObject(putObject);

        return parse(rootNode, putObject.getKey(), sandbox);
    }

    private ReceiptInfo parse(JsonNode rootNode, String receiptKey, boolean sandbox) {
        JsonNode receiptInfoNode = rootNode.get("receipt");

        //校验bundleId
        String bundleId = null;
        if (receiptInfoNode.has("bundle_id")) {
            bundleId = receiptInfoNode.get("bundle_id").asText();
        } else if (receiptInfoNode.has("bid")) {
            bundleId = receiptInfoNode.get("bid").asText();
        }
        if (bundleId == null || !StringUtils.equals(bundleId, BUNDLE_ID)) {
            return null;
        }

        JsonNode latestReceiptInfoNode = rootNode.get("latest_receipt_info");//有续订的情况下返回
        boolean multi = receiptInfoNode.has("in_app");
        if (multi) {
            return parseMulti(receiptInfoNode, latestReceiptInfoNode, receiptKey, sandbox);
        } else {
            JsonNode latestExpiredReceiptInfoNode = rootNode.get("latest_expired_receipt_info");//续订过期的情况下返回
            return parseSingle(receiptInfoNode, latestReceiptInfoNode, latestExpiredReceiptInfoNode, receiptKey,
                               sandbox);
        }
    }

    private MultiReceiptInfo parseMulti(JsonNode receiptInfoNode, JsonNode latestReceiptInfoNode, String receiptKey,
                                        boolean sandbox) {
        List<PurchaseInfo> currentReceiptInfos = new ArrayList<>();
        JsonNode inAppNode = receiptInfoNode.get("in_app");
        for (Iterator<JsonNode> it = inAppNode.iterator(); it.hasNext(); ) {
            currentReceiptInfos.add(PurchaseInfo.parse(it.next(), receiptKey, sandbox));
        }

        List<PurchaseInfo> latestReceiptInfos = new ArrayList<>();
        if (latestReceiptInfoNode != null) {
            for (Iterator<JsonNode> it = latestReceiptInfoNode.iterator(); it.hasNext(); ) {
                latestReceiptInfos.add(PurchaseInfo.parse(it.next(), receiptKey, sandbox));
            }
        }
        return new MultiReceiptInfo(currentReceiptInfos, latestReceiptInfos);
    }

    private SingleReceiptInfo parseSingle(JsonNode receiptInfoNode, JsonNode latestReceiptInfoNode,
                                          JsonNode latestExpiredReceiptInfoNode, String receiptKey, boolean sandbox) {
        PurchaseInfo currentReceiptInfo = PurchaseInfo.parse(receiptInfoNode, receiptKey, sandbox);
        PurchaseInfo latestReceiptInfo = null;
        if (latestReceiptInfoNode != null) {
            latestReceiptInfo = PurchaseInfo.parse(latestReceiptInfoNode, receiptKey, sandbox);
        }
        PurchaseInfo latestExpiredReceiptInfo = null;
        if (latestExpiredReceiptInfoNode != null) {
            latestExpiredReceiptInfo = PurchaseInfo.parse(latestExpiredReceiptInfoNode, receiptKey, sandbox);
        }
        return new SingleReceiptInfo(currentReceiptInfo, latestReceiptInfo, latestExpiredReceiptInfo);
    }

    public interface ReceiptInfo {
        boolean isSingle();
    }

    public static class SingleReceiptInfo implements Serializable, ReceiptInfo {
        private static final long serialVersionUID = 7756026098864677403L;

        private PurchaseInfo currentReceiptInfo;

        private PurchaseInfo latestReceiptInfo;

        private PurchaseInfo latestExpiredReceiptInfo;

        public SingleReceiptInfo(PurchaseInfo currentReceiptInfo, PurchaseInfo latestReceiptInfo,
                                 PurchaseInfo latestExpiredReceiptInfo) {
            this.currentReceiptInfo = currentReceiptInfo;
            this.latestReceiptInfo = latestReceiptInfo;
            this.latestExpiredReceiptInfo = latestExpiredReceiptInfo;
        }

        public PurchaseInfo getCurrentReceiptInfo() {
            return currentReceiptInfo;
        }

        public void setCurrentReceiptInfo(PurchaseInfo currentReceiptInfo) {
            this.currentReceiptInfo = currentReceiptInfo;
        }

        public PurchaseInfo getLatestReceiptInfo() {
            return latestReceiptInfo;
        }

        public void setLatestReceiptInfo(PurchaseInfo latestReceiptInfo) {
            this.latestReceiptInfo = latestReceiptInfo;
        }

        public PurchaseInfo getLatestExpiredReceiptInfo() {
            return latestExpiredReceiptInfo;
        }

        public void setLatestExpiredReceiptInfo(PurchaseInfo latestExpiredReceiptInfo) {
            this.latestExpiredReceiptInfo = latestExpiredReceiptInfo;
        }

        public boolean hasLatestInfo() {
            return latestReceiptInfo != null;
        }

        public boolean hasLatestExpiredInfo() {
            return latestExpiredReceiptInfo != null;
        }

        @Override
        public boolean isSingle() {
            return true;
        }
    }

    public static class MultiReceiptInfo implements Serializable, ReceiptInfo {
        private static final long serialVersionUID = 3387557138385322678L;

        private List<PurchaseInfo> currentReceiptInfos;

        private List<PurchaseInfo> latestReceiptInfos;

        public MultiReceiptInfo(List<PurchaseInfo> currentReceiptInfos, List<PurchaseInfo> latestReceiptInfos) {
            this.currentReceiptInfos = currentReceiptInfos;
            this.latestReceiptInfos = latestReceiptInfos;
        }

        public List<PurchaseInfo> getCurrentReceiptInfos() {
            return currentReceiptInfos;
        }

        public void setCurrentReceiptInfos(List<PurchaseInfo> currentReceiptInfos) {
            this.currentReceiptInfos = currentReceiptInfos;
        }

        public List<PurchaseInfo> getLatestReceiptInfos() {
            return latestReceiptInfos;
        }

        public void setLatestReceiptInfos(List<PurchaseInfo> latestReceiptInfos) {
            this.latestReceiptInfos = latestReceiptInfos;
        }

        public boolean hasLatestInfo() {
            return latestReceiptInfos != null && !latestReceiptInfos.isEmpty();
        }

        @Override
        public boolean isSingle() {
            return false;
        }
    }

    public static class PurchaseInfo implements Serializable {
        private static final long serialVersionUID = 2370146156904161951L;

        //会变，不可信
        private String transactionId;

        private String originalTransactionId;

        private String productId;

        private long payTime;

        //订阅类型的商品才会包含过期时间
        private long expireTime;

        private String receiptKey;

        private boolean sandbox;

        //试用订单标记，自动续订有效
        private boolean trialPeriod;

        //促销优惠订单标记，自动续订有效
        private boolean inIntroOfferPeriod;

        //苹果的transactionId会变，所以使用originalTransactionId+productId+payTime的组合的md5值做为支付记录的唯一标识
        private String uni;

        public PurchaseInfo(String transactionId, String originalTransactionId, String productId, long payTime,
                            long expireTime, String receiptKey, boolean sandbox, boolean trialPeriod,
                            boolean inIntroOfferPeriod) {
            this.transactionId = transactionId;
            this.originalTransactionId = originalTransactionId;
            this.productId = productId;
            this.payTime = payTime;
            this.expireTime = expireTime;
            this.receiptKey = receiptKey;
            this.sandbox = sandbox;
            this.trialPeriod = trialPeriod;
            this.inIntroOfferPeriod = inIntroOfferPeriod;

            StringBuilder builder = new StringBuilder();
            builder.append(getOriginalTransactionId()).append(getProductId()).append(getPayTime());
            this.uni = DigestUtils.md5Hex(builder.toString());
        }

        public String getTransactionId() {
            return transactionId;
        }

        public String getOriginalTransactionId() {
            return originalTransactionId;
        }

        public String getProductId() {
            return productId;
        }

        public long getPayTime() {
            return payTime;
        }

        public long getExpireTime() {
            return expireTime;
        }

        public String getReceiptKey() {
            return receiptKey;
        }

        public boolean isSandbox() {
            return sandbox;
        }

        public String getUni() {
            return uni;
        }

        public boolean isTrialPeriod() {
            return trialPeriod;
        }

        public boolean isInIntroOfferPeriod() {
            return inIntroOfferPeriod;
        }

        @JsonIgnore
        public boolean isRenewableTransaction() {
            return expireTime > 0;
        }

        @JsonIgnore
        public boolean isReadTimeTrade() {
            return productId != null && productId.contains("readtime_");
        }

        @JsonIgnore
        public boolean isRechargeTrade() {
            return productId != null && productId.contains("money_");
        }

        public String toJsonString() {
            return JacksonUtil.toString(this);
        }

        public static PurchaseInfo parse(JsonNode node, String receiptKey, boolean sandbox) {
            String transactionId = node.get("transaction_id").asText();
            String originalTransactionId = node.get("original_transaction_id").asText();
            String productId = node.get("product_id").asText();

            JsonNode purchaseNode = node.get("purchase_date");
            long payTime = DateUtil.parseDateTime(purchaseNode.asText(), "yyyy-MM-dd HH:mm:ss ZZZ").getMillis();

            long expireTime = 0;
            JsonNode expireNode = node.get("expires_date");
            if (expireNode != null) {
                String expireDate = expireNode.asText();
                if (expireDate.matches("\\d+")) {//凭证结果跟苹果文档有出入
                    expireTime = Long.parseLong(expireDate);
                } else {
                    expireTime = DateUtil.parseDateTime(expireDate, "yyyy-MM-dd HH:mm:ss ZZZ").getMillis();
                }
            }

            boolean trialPeriod = false;
            JsonNode trialPeriodNode = node.get("is_trial_period");
            if (trialPeriodNode != null) {
                trialPeriod = trialPeriodNode.asBoolean();
            }

            boolean inIntroOfferPeriod = false;
            JsonNode inIntroOfferPeriodNode = node.get("is_in_intro_offer_period");
            if (inIntroOfferPeriodNode != null) {
                inIntroOfferPeriod = inIntroOfferPeriodNode.asBoolean();
            }

            return new PurchaseInfo(transactionId, originalTransactionId, productId, payTime, expireTime, receiptKey,
                                    sandbox, trialPeriod, inIntroOfferPeriod);
        }
    }
}
