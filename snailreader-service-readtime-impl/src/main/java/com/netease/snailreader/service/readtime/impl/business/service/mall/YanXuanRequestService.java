package com.netease.snailreader.service.readtime.impl.business.service.mall;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.client.HttpClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.netease.snailreader.common.component.http.HttpClientService;
import com.netease.snailreader.common.component.http.httpclient.CachedHttpResponse;
import com.netease.snailreader.common.component.http.httpclient.HttpClientUtil;
import com.netease.snailreader.common.component.http.httpclient.PrepareRequest;
import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.BaseYanXuanResponse;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.BaseYanXuanStringResponse;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanExpressResponse;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderCancelResponse;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderRequest;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderResponse;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanRefundRequest;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanRefundResponse;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanSku;
import lombok.Data;

/**
 * @author baizhichao
 */
@Service
public class YanXuanRequestService {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Value("${yanxuan.api.host}")
    private String yanXuanApiHost;

    @Value("${yanxuan.api.appKey}")
    private String appKey;

    @Value("${yanxuan.api.appSecret}")
    private String appSecret;

    private HttpClientService httpClientService;

    public YanXuanRequestService() {
        HttpClient httpClient = HttpClientUtil
                .makeHttpClient(null, null, null, null, null, null, 100, 5, 10, 3, true, true, true);
        httpClientService = new HttpClientService();
        httpClientService.setHttpClient(httpClient);
    }

    public static class CommonResponse extends BaseYanXuanResponse {

        private static final long serialVersionUID = 5891327331930801432L;

        private JsonNode result;

        public JsonNode getResult() {
            return result;
        }

        public void setResult(JsonNode result) {
            this.result = result;
        }
    }

    public YanXuanSku getSkuInfo(String skuId) throws IOException {
        Map<String, String> params = Maps.newHashMap();
        params.put("skuId", skuId);
        CommonResponse response = request("yanxuan.item.sku.get", params, CommonResponse.class);
        if (!response.isSuccess()) {
            return null;
        }

        JsonNode result = response.getResult();
        JsonNode skuList = result.get("skuList");
        if (skuList != null) {
            YanXuanSku[] skus = JacksonUtil.treeToValue(skuList, YanXuanSku[].class);
            for (YanXuanSku sku : skus) {
                if (StringUtils.equals(sku.getId(), skuId)) {
                    return sku;
                }
            }
        }
        return null;
    }

    public int getInventory(String skuId) throws IOException {
        Map<String, String> params = Maps.newHashMap();
        params.put("skuIds", JacksonUtil.toString(Lists.newArrayList(skuId)));
        CommonResponse response = request("yanxuan.inventory.count.get", params, CommonResponse.class);
        if (response.isSuccess()) {
            JsonNode result = response.getResult();
            for (Inventory node : JacksonUtil.readValue(result.asText(), Inventory[].class)) {
                if (StringUtils.equals(node.getSkuId(), skuId)) {
                    return node.getInventory();
                }
            }
        }
        return -1;
    }

    @Data
    static class Inventory implements Serializable {
        private static final long serialVersionUID = 813834564392787294L;

        private String skuId;

        private int inventory;
    }

    public YanXuanOrderResponse preCreateOrder(YanXuanOrderRequest request) throws IOException {
        Map<String, String> params = Maps.newHashMap();
        params.put("order", JacksonUtil.toString(request));
        return request("yanxuan.order.pre.create", params, YanXuanOrderResponse.class);
    }

    public YanXuanOrderResponse preCreateOrderPaid(String orderId) throws IOException {
        Map<String, String> params = Maps.newHashMap();
        params.put("orderId", orderId);
        return request("yanxuan.order.pre.paid.create", params, YanXuanOrderResponse.class);
    }

    public YanXuanOrderResponse createOrder(YanXuanOrderRequest request) throws IOException {
        Map<String, String> params = Maps.newHashMap();
        params.put("order", JacksonUtil.toString(request));
        return request("yanxuan.order.paid.create", params, YanXuanOrderResponse.class);
    }

    public YanXuanOrderCancelResponse cancelOrder(String orderId) throws IOException {
        Map<String, String> params = Maps.newHashMap();
        params.put("orderId", orderId);
        return request("yanxuan.order.paid.cancel", params, YanXuanOrderCancelResponse.class);
    }

    public BaseYanXuanResponse confirmReceived(String orderId, String packageId) throws IOException {
        Map<String, String> params = Maps.newHashMap();
        params.put("orderId", orderId);
        params.put("packageId", packageId);
        params.put("confirmTime", DateUtil.formatTime(System.currentTimeMillis(), "yyyy-MM-dd HH:mm:ss"));
        return request("yanxuan.order.received.confirm", params, BaseYanXuanResponse.class);
    }

    public YanXuanExpressResponse getExpress(String orderId, String packageId, String expressCom,
                                             String expressNo) throws IOException {
        Map<String, String> params = Maps.newHashMap();
        params.put("orderId", orderId);
        params.put("packageId", packageId);
        params.put("expressCom", expressCom);
        params.put("expressNo", expressNo);
        return request("yanxuan.order.express.get", params, YanXuanExpressResponse.class);
    }

    public YanXuanRefundResponse applyRefund(YanXuanRefundRequest request) throws IOException {
        Map<String, String> params = Maps.newHashMap();
        params.put("applyInfo", JacksonUtil.toString(request));
        logger.info("yanxuan refund request : {}", JacksonUtil.toString(params));
        return request("yanxuan.order.refund.apply", params, YanXuanRefundResponse.class);
    }

    public BaseYanXuanResponse cancelRefund(String applyId) throws IOException {
        Map<String, String> params = Maps.newHashMap();
        params.put("applyId", applyId);
        return request("yanxuan.order.refund.cancel", params, BaseYanXuanResponse.class);
    }

    public BaseYanXuanResponse bindRefundExpress(String applyId, String trackingCompany,
                                                 String trackingNum) throws IOException {
        Map<String, String> params = Maps.newHashMap();
        params.put("applyId", applyId);
        List<Map<String, String>> expressInfo = Lists.newArrayList();
        Map<String, String> map = Maps.newHashMap();
        map.put("trackingCompany", trackingCompany);
        map.put("trackingNum", trackingNum);
        expressInfo.add(map);
        params.put("expressInfo", JacksonUtil.toString(expressInfo));
        return request("yanxuan.order.refund.offer.express", params, BaseYanXuanResponse.class);
    }

    public CommonResponse registerCallbackMethods(String... methods) throws IOException {
        Map<String, String> params = Maps.newHashMap();
        params.put("methods", StringUtils.join(methods, ","));
        return request("yanxuan.callback.method.register", params, CommonResponse.class);
    }

    public CommonResponse getCallbackMethods() throws IOException {
        return request("yanxuan.callback.method.list", null, CommonResponse.class);
    }

    public CommonResponse registerItemChangeFields(String... fields) throws IOException {
        Map<String, String> params = Maps.newHashMap();
        params.put("fields", StringUtils.join(fields, ","));
        return request("yanxuan.callback.itemChange.register", params, CommonResponse.class);
    }

    public CommonResponse getItemChangeFields() throws IOException {
        return request("yanxuan.itemChange.field.list", null, CommonResponse.class);
    }

    /**
     * 严选有ip白名单限制，扩容需要申请ip白名单
     */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public <T extends BaseYanXuanResponse> T request(String method, Map<String, String> params,
                                                     Class<T> responseType) throws IOException {
        if (params == null) {
            params = Maps.newHashMap();
        }
        params.put("method", method);
        params.put("appKey", appKey);
        params.put("timestamp", DateUtil.formatTime(System.currentTimeMillis(), "yyyy-MM-dd HH:mm:ss"));
        params.put("sign", getSign(params));
        PrepareRequest request = httpClientService.preparePost(yanXuanApiHost + "/channel/api.json");
        request.parameters(params);
        CachedHttpResponse response = request.send();
        String msg = String.format("yanxuan service error, statusCode:%s, responseText:%s", response.getStatusCode(),
                                   response.getResponseText());
        if (response.isStatusCodeOK()) {
            T t = JacksonUtil.readValue(response.getResponseText(), responseType);
            if (!t.isSuccess()) {
                logger.error(msg);
            }
            if (t.isSuccess() && t instanceof BaseYanXuanStringResponse &&
                ((BaseYanXuanStringResponse) t).getResultClass() != null) {
                String result = ((BaseYanXuanStringResponse) t).getResult();
                ((BaseYanXuanStringResponse) t).setParsedResult(
                        JacksonUtil.readValue(result, ((BaseYanXuanStringResponse) t).getResultClass()));
            }
            return t;
        }
        logger.error(msg);
        throw new RuntimeException(msg);
    }

    public BaseYanXuanResponse mockRequest(String method, Map<String, String> params) throws IOException {
        if (params == null) {
            params = Maps.newHashMap();
        }
        params.put("method", method);
        params.put("appKey", appKey);
        params.put("timestamp", DateUtil.formatTime(System.currentTimeMillis(), "yyyy-MM-dd HH:mm:ss"));
        params.put("sign", getSign(params));
        PrepareRequest request = httpClientService.preparePost(yanXuanApiHost + "/mock/api/v1" + method);
        request.parameters(params);
        CachedHttpResponse response = request.send();
        return JacksonUtil.readValue(response.getResponseText(), BaseYanXuanResponse.class);
    }

    public String getSign(Map<String, String> map) {
        List<String> list = new ArrayList<String>();
        for (Map.Entry<String, String> entry : map.entrySet()) {
            String value = entry.getValue();
            if (!"".equals(value)) {
                list.add(entry.getKey() + "=" + value);
            }
        }
        String[] arrayToSort = list.toArray(new String[0]);
        Arrays.sort(arrayToSort, String.CASE_INSENSITIVE_ORDER);

        StringBuilder builder = new StringBuilder();
        builder.append(appSecret);
        builder.append(StringUtils.join(arrayToSort, ""));
        builder.append(appSecret);
        return DigestUtils.md5Hex(builder.toString()).toUpperCase();
    }

    public static void main(String[] args) throws IOException {
        YanXuanRequestService service = new YanXuanRequestService();
        service.yanXuanApiHost = "http://openapi-test.you.163.com";
        service.appKey = "5e487f5a99c3402db20b335751b08927";
        service.appSecret = "e7d67de9530a44cc86ccf1300c8e1f0e";

        // String method = "/callbackDeliveryOrder";
        // String method = "/callbackCancelOrder";
        // Map<String, String> params = new HashMap<>();
        // params.put("orderId", "890");
        // BaseYanXuanResponse response = service.mockRequest(method, params);
        // System.out.println(JacksonUtil.toPrettyString(response));
        // YanXuanExpressResponse response1 = service.getExpress("890", "5001465319", "EMS", "849816");
        // System.out.println(JacksonUtil.toPrettyString(response1));
        BaseYanXuanResponse response = service.confirmReceived("8999", "500146531912");
        System.out.println(JacksonUtil.toPrettyString(response));
        /*
        service.registerCallbackMethods("yanxuan.callback.order.cancel", "yanxuan.notification.order.delivered",
                                        "yanxuan.notification.order.exceptional",
                                        "yanxuan.notification.inventory.count.check",
                                        "yanxuan.notification.order.refund.address",
                                        "yanxuan.notification.order.refund.reject",
                                        "yanxuan.notification.order.refund.express.confirm",
                                        "yanxuan.notification.order.refund.system.cancel",
                                        "yanxuan.notification.order.refund.result", "yanxuan.callback.item.change");
        CommonResponse response = service.getCallbackMethods();

        service.registerItemChangeFields("item.skuList.channelSkuDetail.status",
                                         "item.skuList.channelSkuDetail.channelPrice");
        response = service.getItemChangeFields();

        System.out.println(response);
        */
    }
}
