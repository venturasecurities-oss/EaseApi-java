package com.venturasecurities;

import com.venturasecurities.easeapi.ticker.EaseApiTicker;
import org.json.JSONObject;

import java.util.Arrays;
import java.util.logging.Logger;

public class RunWebSocket {

    private static final Logger logger = Logger.getLogger(RunWebSocket.class.getName());

    public static void main(String[] args) {
        String appKey = "YOUR_APP_KEY";
        String clientId = "YOUR_CLIENT_ID";
        String authToken = "YOUR_AUTH_TOKEN";

        System.out.println("🚀 Initializing EaseApiTicker WebSocket Client...");
        EaseApiTicker ticker = new EaseApiTicker(appKey, clientId, authToken);

        // Set callbacks
        ticker.setOnConnectListener((client, response) -> {
            System.out.println("✅ Connected to EaseAPI WebSocket!");
            System.out.println("Subscribing to NSE tokens...");
            ticker.subscribe(Arrays.asList("2885", "15"), EaseApiTicker.EXCHANGE_NSE);

            System.out.println("Subscribing to BSE token...");
            ticker.subscribe("500570", EaseApiTicker.EXCHANGE_BSE);
        });

        ticker.setOnTicksListener((client, ticks) -> {
            System.out.println("📈 Received Tick Data: " + ticks.toString(2));
        });

        ticker.setOnErrorListener((client, error) -> {
            System.err.println("❌ WebSocket Error: " + error.getMessage());
        });

        ticker.setOnCloseListener((client, code, reason) -> {
            System.out.println("🔒 WebSocket Connection Closed (" + code + "): " + reason);
        });

        ticker.setOnReconnectListener((client, attempt) -> {
            System.out.println("🔄 Reconnecting (Attempt " + attempt + ")...");
        });

        ticker.setOnNoReconnectListener((client) -> {
            System.err.println("⚠️ Max reconnection attempts reached.");
        });

        // Connect to Market Data endpoint
        ticker.connect();

        // Keep main thread alive for demonstration
        try {
            Thread.sleep(60000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        ticker.close();
    }
}
