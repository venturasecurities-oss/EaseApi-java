package com.venturasecurities.easeapi.ticker;

/**
 * Callback to listen to EaseApiTicker WebSocket reconnection attempt event.
 */
public interface OnReconnect {
    void onReconnect(EaseApiTicker ticker, int attempt);
}
