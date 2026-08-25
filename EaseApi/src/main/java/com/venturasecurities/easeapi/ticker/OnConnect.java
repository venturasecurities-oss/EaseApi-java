package com.venturasecurities.easeapi.ticker;

import org.json.JSONObject;

/**
 * Callback to listen to EaseApiTicker WebSocket connected event.
 */
public interface OnConnect {
    void onConnect(EaseApiTicker ticker, JSONObject response);
}
