package com.venturasecurities.easeapi;

import com.venturasecurities.easeapi.ticker.EaseApiTicker;
import org.junit.Assert;
import org.junit.Test;

public class EaseApiTickerTest {

    @Test
    public void testUrlEncoding() {
        String appKey = "key_123";
        String clientId = "client_456";
        String authToken = "token+with/special=chars";

        EaseApiTicker ticker = new EaseApiTicker(appKey, clientId, authToken);

        String marketUrl = ticker.getMarketDataUrl();
        String orderUrl = ticker.getOrderStatusUrl();

        Assert.assertTrue(marketUrl.startsWith("wss://easeapi-ws.venturasecurities.com/v1/easeapi_mktdata?"));
        Assert.assertTrue(marketUrl.contains("app_key=key_123"));
        Assert.assertTrue(marketUrl.contains("client_id=client_456"));
        Assert.assertTrue(marketUrl.contains("authorization=token%2Bwith%2Fspecial%3Dchars"));

        Assert.assertTrue(orderUrl.startsWith("wss://easeapi-ws.venturasecurities.com/v1/easeapi_ob?"));
        Assert.assertTrue(orderUrl.contains("authorization=token%2Bwith%2Fspecial%3Dchars"));
    }
}
