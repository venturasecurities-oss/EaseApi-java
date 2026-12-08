package com.venturasecurities.easeapi.ticker;

/**
 * Callback to listen to EaseApiTicker WebSocket error event.
 */
public interface OnError {
    void onError(EaseApiTicker ticker, Throwable error);
}
