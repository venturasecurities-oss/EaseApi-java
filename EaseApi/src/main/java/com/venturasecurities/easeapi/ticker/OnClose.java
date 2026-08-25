package com.venturasecurities.easeapi.ticker;

/**
 * Callback to listen to EaseApiTicker WebSocket connection closed event.
 */
public interface OnClose {
    void onClose(EaseApiTicker ticker, int code, String reason);
}
