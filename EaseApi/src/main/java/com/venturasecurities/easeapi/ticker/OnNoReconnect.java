package com.venturasecurities.easeapi.ticker;

/**
 * Callback to listen when EaseApiTicker WebSocket exceeds maximum reconnection attempts.
 */
public interface OnNoReconnect {
    void onNoReconnect(EaseApiTicker ticker);
}
