package com.venturasecurities.easeapi.ticker;

import org.json.JSONObject;

/**
 * Callback to listen to EaseApiTicker WebSocket tick data event.
 */
public interface OnTicks {
    void onTicks(EaseApiTicker ticker, JSONObject ticks);
}
