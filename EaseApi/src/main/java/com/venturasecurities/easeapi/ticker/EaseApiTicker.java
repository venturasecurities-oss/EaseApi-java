package com.venturasecurities.easeapi.ticker;

import okhttp3.*;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.venturasecurities.easeapi.http.Ipv4Dns;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * EaseAPI WebSocket client for subscribing to real-time market data and order status in Java.
 */
public class EaseApiTicker {

    private static final Logger logger = Logger.getLogger(EaseApiTicker.class.getName());

    public static final String BASE_WS_URL = "wss://easeapi-ws.venturasecurities.com";
    public static final String MARKET_DATA_PATH = "/v1/easeapi_mktdata";
    public static final String ORDER_STATUS_PATH = "/v1/easeapi_ob";

    public static final String EXCHANGE_NSE = "nse";
    public static final String EXCHANGE_BSE = "bse";
    public static final String EXCHANGE_FNO = "fno"; // NSE Futures & Options
    public static final String EXCHANGE_BFO = "bfo"; // BSE Futures & Options

    private final String appKey;
    private final String clientId;
    private final String authToken;

    private String marketDataUrl;
    private String orderStatusUrl;
    private String wsUrl;

    private OkHttpClient okHttpClient;
    private WebSocket webSocket;
    private boolean enableIpv6 = false;

    private boolean connected = false;
    private boolean connecting = false;

    private boolean autoReconnectEnabled = true;
    private int reconnectAttempts = 0;
    private int maxReconnectAttempts = 5;
    private long reconnectInterval = 1000; // 1 second in milliseconds

    private ScheduledExecutorService executorService;

    // Subscriptions: map of exchange -> set of tokens
    private final Map<String, Set<String>> subscriptions = new ConcurrentHashMap<>();

    // Listener Callbacks
    public OnConnect onConnect;
    public OnTicks onTicks;
    public OnClose onClose;
    public OnError onError;
    public OnReconnect onReconnect;
    public OnNoReconnect onNoReconnect;

    /**
     * Initialize EaseApiTicker using positional parameters.
     *
     * @param appKey    Application Key
     * @param clientId  Client ID
     * @param authToken Authorization Token
     */
    public EaseApiTicker(String appKey, String clientId, String authToken) {
        this(appKey, clientId, authToken, false);
    }

    /**
     * Initialize EaseApiTicker using positional parameters.
     *
     * @param appKey     Application Key
     * @param clientId   Client ID
     * @param authToken  Authorization Token
     * @param enableIpv6 Allow IPv6 connections. Defaults to false, so the client
     *                   connects over IPv4 only. Set to true to let the operating
     *                   system pick IPv4 or IPv6 (dual stack).
     */
    public EaseApiTicker(String appKey, String clientId, String authToken, boolean enableIpv6) {
        this.appKey = appKey != null ? appKey : "";
        this.clientId = clientId != null ? clientId : "";
        this.authToken = authToken != null ? authToken : "";
        this.enableIpv6 = enableIpv6;

        initClient();
    }

    /**
     * Initialize EaseApiTicker using a parameter map.
     *
     * @param params Map containing "app_key", "client_id", and "authorization" or "auth_token".
     *               An optional "enable_ipv6" entry allows IPv6 connections.
     */
    public EaseApiTicker(Map<String, String> params) {
        if (params != null) {
            this.appKey = params.getOrDefault("app_key", "");
            this.clientId = params.getOrDefault("client_id", "");
            String token = params.get("auth_token");
            if (token == null) {
                token = params.getOrDefault("authorization", "");
            }
            this.authToken = token;
            this.enableIpv6 = Boolean.parseBoolean(params.getOrDefault("enable_ipv6", "false"));
        } else {
            this.appKey = "";
            this.clientId = "";
            this.authToken = "";
        }

        initClient();
    }

    private void initClient() {
        OkHttpClient.Builder builder = new OkHttpClient.Builder()
                .pingInterval(30, TimeUnit.SECONDS);
        if (!enableIpv6) {
            builder.dns(new Ipv4Dns());
        }
        this.okHttpClient = builder.build();

        this.executorService = Executors.newSingleThreadScheduledExecutor();

        buildUrls();
    }

    private void buildUrls() {
        String httpMarketUrl = BASE_WS_URL.replace("wss://", "https://") + MARKET_DATA_PATH;
        HttpUrl marketUrl = HttpUrl.parse(httpMarketUrl);
        if (marketUrl != null) {
            String fullHttp = marketUrl.newBuilder()
                    .addQueryParameter("app_key", this.appKey)
                    .addQueryParameter("client_id", this.clientId)
                    .addQueryParameter("authorization", this.authToken)
                    .build()
                    .toString();
            this.marketDataUrl = fullHttp.replace("https://", "wss://");
        } else {
            this.marketDataUrl = BASE_WS_URL + MARKET_DATA_PATH;
        }

        String httpOrderUrl = BASE_WS_URL.replace("wss://", "https://") + ORDER_STATUS_PATH;
        HttpUrl orderUrl = HttpUrl.parse(httpOrderUrl);
        if (orderUrl != null) {
            String fullHttp = orderUrl.newBuilder()
                    .addQueryParameter("app_key", this.appKey)
                    .addQueryParameter("client_id", this.clientId)
                    .addQueryParameter("authorization", this.authToken)
                    .build()
                    .toString();
            this.orderStatusUrl = fullHttp.replace("https://", "wss://");
        } else {
            this.orderStatusUrl = BASE_WS_URL + ORDER_STATUS_PATH;
        }

        this.wsUrl = this.marketDataUrl;
    }

    /**
     * Configure auto-reconnect settings.
     *
     * @param enable       Enable or disable auto-reconnect
     * @param maxAttempts  Maximum reconnect attempts
     * @param intervalMs   Reconnect interval in milliseconds
     */
    public void setEnableAutoReconnect(boolean enable, int maxAttempts, long intervalMs) {
        this.autoReconnectEnabled = enable;
        this.maxReconnectAttempts = maxAttempts;
        this.reconnectInterval = intervalMs;
    }

    /**
     * Enable or disable auto-reconnect with default settings.
     *
     * @param enable Enable or disable auto-reconnect
     */
    public void setEnableAutoReconnect(boolean enable) {
        this.autoReconnectEnabled = enable;
    }

    /**
     * Establish WebSocket connection.
     */
    public void connect() {
        connect(false);
    }

    /**
     * Establish WebSocket connection.
     *
     * @param useOrderStatus If true, connect to order status endpoint, else market data endpoint.
     */
    public synchronized void connect(boolean useOrderStatus) {
        if (this.connecting || this.connected) {
            logger.fine("Already connected or connecting to WebSocket");
            return;
        }

        this.wsUrl = useOrderStatus ? this.orderStatusUrl : this.marketDataUrl;
        this.connecting = true;

        Request request = new Request.Builder()
                .url(this.wsUrl)
                .build();

        this.webSocket = this.okHttpClient.newWebSocket(request, new WebSocketListener() {
            @Override
            public void onOpen(WebSocket webSocket, Response response) {
                connecting = false;
                connected = true;
                reconnectAttempts = 0;

                resubscribe();

                if (onConnect != null) {
                    onConnect.onConnect(EaseApiTicker.this, new JSONObject());
                }
            }

            @Override
            public void onMessage(WebSocket webSocket, String text) {
                try {
                    JSONObject data = new JSONObject(text);
                    if (onTicks != null) {
                        onTicks.onTicks(EaseApiTicker.this, data);
                    }
                } catch (JSONException e) {
                    logger.warning("Received non-JSON WebSocket message: " + text);
                }
            }

            @Override
            public void onFailure(WebSocket webSocket, Throwable t, Response response) {
                connecting = false;
                connected = false;

                if (onError != null) {
                    onError.onError(EaseApiTicker.this, t);
                }

                if (autoReconnectEnabled) {
                    handleReconnect();
                }
            }

            @Override
            public void onClosing(WebSocket webSocket, int code, String reason) {
                webSocket.close(code, reason);
            }

            @Override
            public void onClosed(WebSocket webSocket, int code, String reason) {
                connecting = false;
                connected = false;

                if (onClose != null) {
                    onClose.onClose(EaseApiTicker.this, code, reason);
                }

                if (autoReconnectEnabled) {
                    handleReconnect();
                }
            }
        });
    }

    private synchronized void handleReconnect() {
        if (!this.autoReconnectEnabled) {
            return;
        }

        if (this.reconnectAttempts >= this.maxReconnectAttempts) {
            if (this.onNoReconnect != null) {
                this.onNoReconnect.onNoReconnect(this);
            }
            return;
        }

        this.reconnectAttempts++;

        if (this.onReconnect != null) {
            this.onReconnect.onReconnect(this, this.reconnectAttempts);
        }

        if (this.executorService.isShutdown()) {
            this.executorService = Executors.newSingleThreadScheduledExecutor();
        }

        this.executorService.schedule(() -> {
            boolean useOrderStatus = (wsUrl != null && wsUrl.equals(orderStatusUrl));
            connect(useOrderStatus);
        }, this.reconnectInterval, TimeUnit.MILLISECONDS);
    }

    private void resubscribe() {
        if (this.subscriptions.isEmpty()) {
            return;
        }

        for (Map.Entry<String, Set<String>> entry : this.subscriptions.entrySet()) {
            String exchange = entry.getKey();
            Set<String> tokens = entry.getValue();
            if (tokens != null && !tokens.isEmpty()) {
                subscribe(new ArrayList<>(tokens), exchange, true);
            }
        }
    }

    private String getActionKey(String exchange) {
        if (exchange == null || !isValidExchange(exchange)) {
            exchange = EXCHANGE_NSE;
        }
        return exchange + ":ltp";
    }

    private boolean isValidExchange(String exchange) {
        return EXCHANGE_NSE.equalsIgnoreCase(exchange) ||
               EXCHANGE_BSE.equalsIgnoreCase(exchange) ||
               EXCHANGE_FNO.equalsIgnoreCase(exchange) ||
               EXCHANGE_BFO.equalsIgnoreCase(exchange);
    }

    public boolean subscribe(String token, String exchange) {
        return subscribe(Collections.singletonList(token), exchange, false);
    }

    public boolean subscribe(List<String> tokens, String exchange) {
        return subscribe(tokens, exchange, false);
    }

    public synchronized boolean subscribe(List<String> tokens, String exchange, boolean skipAdd) {
        if (!this.connected || this.webSocket == null) {
            logger.warning("Cannot subscribe, WebSocket not connected");
            return false;
        }

        if (exchange == null || !isValidExchange(exchange)) {
            exchange = EXCHANGE_NSE;
        }

        List<String> tokenList = new ArrayList<>();
        for (String t : tokens) {
            if (t != null) {
                tokenList.add(t);
            }
        }

        String actionKey = getActionKey(exchange);

        if (!skipAdd) {
            subscriptions.computeIfAbsent(exchange.toLowerCase(), k -> ConcurrentHashMap.newKeySet()).addAll(tokenList);
        }

        try {
            JSONObject msg = new JSONObject();
            msg.put("actions", new JSONArray(Collections.singletonList(actionKey)));
            msg.put("token", new JSONArray(tokenList));
            msg.put("mode", "sub");

            return send(msg.toString());
        } catch (JSONException e) {
            logger.log(Level.SEVERE, "Error creating subscribe JSON", e);
            return false;
        }
    }

    public boolean unsubscribe(String token, String exchange) {
        return unsubscribe(Collections.singletonList(token), exchange);
    }

    public synchronized boolean unsubscribe(List<String> tokens, String exchange) {
        if (!this.connected || this.webSocket == null) {
            logger.warning("Cannot unsubscribe, WebSocket not connected");
            return false;
        }

        if (exchange == null || !isValidExchange(exchange)) {
            exchange = EXCHANGE_NSE;
        }

        List<String> tokenList = new ArrayList<>();
        for (String t : tokens) {
            if (t != null) {
                tokenList.add(t);
            }
        }

        String actionKey = getActionKey(exchange);

        Set<String> tokenSet = subscriptions.get(exchange.toLowerCase());
        if (tokenSet != null) {
            tokenSet.removeAll(tokenList);
            if (tokenSet.isEmpty()) {
                subscriptions.remove(exchange.toLowerCase());
            }
        }

        try {
            JSONObject msg = new JSONObject();
            msg.put("actions", new JSONArray(Collections.singletonList(actionKey)));
            msg.put("token", new JSONArray(tokenList));
            msg.put("mode", "unsub");

            return send(msg.toString());
        } catch (JSONException e) {
            logger.log(Level.SEVERE, "Error creating unsubscribe JSON", e);
            return false;
        }
    }

    public boolean send(JSONObject data) {
        return data != null && send(data.toString());
    }

    public boolean send(String data) {
        if (!this.connected || this.webSocket == null) {
            logger.warning("Cannot send message, WebSocket not connected");
            return false;
        }
        try {
            return this.webSocket.send(data);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error sending WebSocket message", e);
            return false;
        }
    }

    public synchronized void close() {
        if (this.executorService != null) {
            this.executorService.shutdownNow();
        }

        if (this.webSocket != null) {
            this.webSocket.close(1000, "Client closed connection");
        }

        this.connected = false;
        this.connecting = false;
    }

    public boolean isConnected() {
        return this.connected;
    }

    public void setOnConnectListener(OnConnect listener) {
        this.onConnect = listener;
    }

    public void setOnTicksListener(OnTicks listener) {
        this.onTicks = listener;
    }

    public void setOnCloseListener(OnClose listener) {
        this.onClose = listener;
    }

    public void setOnErrorListener(OnError listener) {
        this.onError = listener;
    }

    public void setOnReconnectListener(OnReconnect listener) {
        this.onReconnect = listener;
    }

    public void setOnNoReconnectListener(OnNoReconnect listener) {
        this.onNoReconnect = listener;
    }

    public String getMarketDataUrl() {
        return marketDataUrl;
    }

    public String getOrderStatusUrl() {
        return orderStatusUrl;
    }
}
