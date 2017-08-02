package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.netease.snailreader.common.component.http.HttpClientService;
import com.netease.snailreader.common.component.http.httpclient.CachedHttpResponse;
import com.netease.snailreader.common.component.http.httpclient.PrepareRequest;
import com.netease.snailreader.common.component.nos.NosService;
import com.netease.snailreader.common.component.nos.PutObject;
import com.netease.snailreader.service.readtime.impl.entity.IAP;
import com.netease.snailreader.service.readtime.impl.util.JacksonUtil;

/**
 * @author baizhichao
 */
@Service
public class ItunesService {
    private static final Logger logger = LoggerFactory.getLogger(ItunesService.class);

    private static final String URL_RECEIPT_VERIFY = "https://buy.itunes.apple.com/verifyReceipt";

    private static final String URL_RECEIPT_VERIFY_SANDBOX = "https://sandbox.itunes.apple.com/verifyReceipt";

    @Autowired
    @Qualifier("httpClientReadService")
    private HttpClientService httpClientService;

    @Autowired
    @Qualifier("publicNosService")
    private NosService nosService;

    public List<IAP> verifyReceipt(String receipt, boolean sandbox) throws Exception {
        String url = sandbox ? URL_RECEIPT_VERIFY_SANDBOX : URL_RECEIPT_VERIFY;
        PrepareRequest request = httpClientService.preparePost(url);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("receipt-data", receipt);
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
        } else if (status != 0) {
            return null;
        }

        PutObject putObject = PutObject.create().uuidKey().input(receipt, "UTF-8").build();
        nosService.putObject(putObject);

        return IAP.parse(rootNode, putObject.getKey(), sandbox);
    }
}
