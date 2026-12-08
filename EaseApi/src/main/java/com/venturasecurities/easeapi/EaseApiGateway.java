package com.venturasecurities.easeapi;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.cert.CertificateException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import org.json.JSONException;
import org.json.JSONObject;
import org.supercsv.cellprocessor.ParseDate;
import org.supercsv.cellprocessor.ParseDouble;
import org.supercsv.cellprocessor.ParseInt;
import org.supercsv.cellprocessor.constraint.NotNull;
import org.supercsv.cellprocessor.ift.CellProcessor;
import org.supercsv.io.CsvBeanReader;
import org.supercsv.io.ICsvBeanReader;
import org.supercsv.prefs.CsvPreference;

import com.venturasecurities.easeapi.http.RequestHandler;
import com.venturasecurities.easeapi.http.SessionExpiryHook;
import com.venturasecurities.easeapi.http.exception.EaseApiException;
import com.venturasecurities.easeapi.models.Instrument;

import okhttp3.OkHttpClient;

public class EaseApiGateway {
    private final OkHttpClient client;

    private String appKey;
    private String clientId;
    private String authToken;
    private String refreshToken;
    public static boolean DISABLE_SSL = false;
    public static boolean ENABLE_LOGGING = false;
    public static SessionExpiryHook sessionExpiryHook = null;
    private Routes routes = new Routes();
    private RequestHandler requestHandler;

    private static final Logger logger = Logger.getLogger(EaseApiGateway.class.getName());

    /**
     * Initialize a new EaseApi Connect client instance.
     * 
     * @param appKey         - the key issued to you
     * @param enableDebugLog - if set to True, will serialize and print requests and
     *                       responses to stdout.
     * @param disableSSL     - `disable_ssl` disables the SSL verification while
     *                       making a request.
     *                       If set requests won't throw SSLError.
     */
    public EaseApiGateway(String appKey, boolean disableSSL, boolean enableDebugLog) {
        this(appKey, disableSSL, enableDebugLog, false);
    }

    /**
     * Initialize a new EaseApi Connect client instance.
     *
     * @param appKey         - the key issued to you
     * @param disableSSL     - `disable_ssl` disables the SSL verification while making a request.
     * @param enableDebugLog - if set to true, will serialize and print requests and responses to stdout.
     * @param enableIpv6     - allow IPv6 connections. Defaults to false, so the client
     *                       connects over IPv4 only. Set to true to let the operating
     *                       system pick IPv4 or IPv6 (dual stack).
     */
    public EaseApiGateway(String appKey, boolean disableSSL, boolean enableDebugLog, boolean enableIpv6) {
        this.appKey = appKey;
        DISABLE_SSL = disableSSL;
        ENABLE_LOGGING = enableDebugLog;
        requestHandler = new RequestHandler(enableIpv6);
        this.client = disableSSL ? getUnsafeOkHttpClient() : new OkHttpClient();
    }

    // Method to get an OkHttpClient instance that bypasses SSL certificate verification
    private OkHttpClient getUnsafeOkHttpClient() {
        try {
            // Create a trust manager that does not validate certificate chains
            final TrustManager[] trustAllCerts = new TrustManager[] {
                new X509TrustManager() {
                    @Override
                    public void checkClientTrusted(java.security.cert.X509Certificate[] chain, String authType) throws CertificateException {
                    }

                    @Override
                    public void checkServerTrusted(java.security.cert.X509Certificate[] chain, String authType) throws CertificateException {
                    }

                    @Override
                    public java.security.cert.X509Certificate[] getAcceptedIssuers() {
                        return new java.security.cert.X509Certificate[]{};
                    }
                }
            };

            // Install the all-trusting trust manager
            final SSLContext sslContext = SSLContext.getInstance("SSL");
            sslContext.init(null, trustAllCerts, new java.security.SecureRandom());
            // Create an ssl socket factory with our all-trusting manager
            final javax.net.ssl.SSLSocketFactory sslSocketFactory = sslContext.getSocketFactory();

            OkHttpClient.Builder builder = new OkHttpClient.Builder();
            builder.sslSocketFactory(sslSocketFactory, (X509TrustManager) trustAllCerts[0]);
            builder.hostnameVerifier(new HostnameVerifier() {
                @Override
                public boolean verify(String hostname, SSLSession session) {
                    return true;
                }
            });

            return builder.build();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // Getter and setter methods for appKey, clientId, authToken, and refreshToken
    public String getAppKey() {
        return appKey;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getAuthToken() {
        return authToken;
    }

    public void setAuthToken(String authToken) {
        this.authToken = authToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public void setSessionExpiryHook(SessionExpiryHook hook) {
        sessionExpiryHook = hook;
    }

    // Generates login URL for the API
    public String getSsoUrl(String state) throws NullPointerException {
        String baseUrl = routes.getLoginUrl();
        return baseUrl + "?app_key=" + appKey + "&state=" + state;
    }

    // Generate Auth token
    public JSONObject generateAuthToken(String request_token, String secret_key) throws NullPointerException {
        try {
            String url = routes.getWithRootUrl("generate_auth_token");
            JSONObject jsonObject = new JSONObject();

            String concatenatedKeys = appKey + secret_key;
            // Create a SHA-256 MessageDigest instance
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            // Compute the hash
            byte[] hashBytes = digest.digest(concatenatedKeys.getBytes(StandardCharsets.UTF_8));
            // Convert hash bytes to a lowercase hex string
            StringBuilder hashHex = new StringBuilder();
            for (byte b : hashBytes) {
                hashHex.append(String.format("%02x", b));
            }
            String hash_value = hashHex.toString().toLowerCase();

            jsonObject.put("request_token", request_token);
            jsonObject.put("data", hash_value);
            JSONObject response = requestHandler.postRequestJSON(url, jsonObject, null, appKey);
            return response;
        } catch (Exception e) {
            logger.severe(e.getMessage());
            return null;
        }
    }

    // Fetches the List of Instruments from the API
    public List<Instrument> getInstruments() throws EaseApiException, JSONException, IOException {
        String url = routes.getWithRootUrl("get_instruments");
        return readCSV(requestHandler.getCSVRequest(url, appKey, clientId, authToken));
    }

    // Fetches the User Profile
    public JSONObject getUserProfile() throws EaseApiException, JSONException, IOException {
        try {
            String url = routes.getWithRootUrl("get_user_profile");
            JSONObject response = requestHandler.getRequest(url, appKey, clientId, authToken);
            return response;
        } catch (EaseApiException e) {
            logger.severe(e.getMessage());
            return null;
        }
    }

    // Fetches the Fund Details
    public JSONObject getFundDetails() throws EaseApiException, JSONException, IOException {
        try {
            String url = routes.getWithRootUrl("get_fund_details");
            JSONObject response = requestHandler.getRequest(url, appKey, clientId, authToken);
            return response;
        } catch (EaseApiException e) {
            logger.severe(e.getMessage());
            return null;
        }
    }

    // Places a Delivery Order
    public JSONObject placeDeliveryOrder(JSONObject payload) throws EaseApiException, IOException, JSONException {
        try {
            String url = routes.getWithRootUrl("place_delivery_order");
            JSONObject response = requestHandler.postRequestJSON(url, payload, null, appKey, clientId, authToken);
            return response;
        } catch (EaseApiException e) {
            logger.severe(e.getMessage());
            return null;
        }
    }

    // Places an Intraday Order
    public JSONObject placeIntradayOrder(JSONObject payload)
            throws EaseApiException, IOException, JSONException {
        try {
            String url = routes.getWithRootUrl("place_intraday_order");
            JSONObject response = requestHandler.postRequestJSON(url, payload, null, appKey, clientId, authToken);
            return response;
        } catch (EaseApiException e) {
            logger.severe(e.getMessage());
            return null;
        }
    }

    // Modifies an Order
    public JSONObject modifyOrder(JSONObject payload) throws EaseApiException, IOException, JSONException {
        try {
            String url = routes.getWithRootUrl("modify_order");
            JSONObject response = requestHandler.postRequestJSON(url, payload, null, appKey, clientId, authToken);
            return response;
        } catch (EaseApiException e) {
            logger.severe(e.getMessage());
            return null;
        }
    }

    // Cancels an Order
    public JSONObject cancelOrder(JSONObject payload) throws EaseApiException, IOException, JSONException {
        try {
            String url = routes.getWithRootUrl("cancel_order");
            JSONObject response = requestHandler.postRequestJSON(url, payload, null, appKey, clientId, authToken);
            return response;
        } catch (EaseApiException e) {
            logger.severe(e.getMessage());
            return null;
        }
    }

    // Fetches the Order Book
    public JSONObject getOrderbook() throws EaseApiException, JSONException, IOException {
        try {
            String url = routes.getWithRootUrl("get_orderbook");
            JSONObject response = requestHandler.getRequest(url, appKey, clientId, authToken);
            logger.info(response.toString());
            return response;
        } catch (EaseApiException e) {
            logger.severe(e.getMessage());
            return null;
        }
    }

    // Fetches the Tradebook
    public JSONObject getTradebook() throws EaseApiException, JSONException, IOException {
        try {
            String url = routes.getWithRootUrl("get_tradebook");
            JSONObject response = requestHandler.getRequest(url, appKey, clientId, authToken);
            return response;
        } catch (EaseApiException e) {
            logger.severe(e.getMessage());
            return null;
        }
    }

    // Fetches the Holdings
    public JSONObject getHoldings() throws EaseApiException, IOException, JSONException {
        try {
            String url = routes.getWithRootUrl("holdings");
            JSONObject response = requestHandler.getRequest(url, appKey, clientId, authToken);
            return response;
        } catch (EaseApiException e) {
            logger.severe(e.getMessage());
            return null;
        }
    }

    // Fetches the Positions
    public JSONObject getPositions() throws EaseApiException, IOException, JSONException {
        try {
            String url = routes.getWithRootUrl("positions");
            JSONObject response = requestHandler.getRequest(url, appKey, clientId, authToken);
            return response;
        } catch (EaseApiException e) {
            logger.severe(e.getMessage());
            return null;
        }
    }

    // Logs out User
    public JSONObject logout() throws EaseApiException, JSONException, IOException {
        try {
            String url = routes.getWithRootUrl("logout");
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("refresh_token", refreshToken);
            JSONObject response = requestHandler.postRequestJSON(url, jsonObject, null, appKey, clientId, authToken);
            return response;
        } catch (EaseApiException e) {
            logger.severe(e.getMessage());
            return null;
        }
    }

    // Reads CSV data and converts it to a list of Instrument objects
    @SuppressWarnings("resource")
    private List<Instrument> readCSV(String input) throws IOException {
        ICsvBeanReader beanReader = null;
        File temp = File.createTempFile("tempfile", ".tmp");
        BufferedWriter bw = new BufferedWriter(new FileWriter(temp));
        bw.write(input);
        bw.close();

        beanReader = new CsvBeanReader(new FileReader(temp), CsvPreference.STANDARD_PREFERENCE);
        String[] fieldMapping = { "exchangeToken", "tradingSymbol", "name", "lastPrice", "expiry", "strike", "tickSize",
                "lotSize", "instrument", "segment", "exchange" };
        CellProcessor[] processors = getProcessors();

        // Read the header row to skip it
        beanReader.getHeader(true);

        Instrument instrument;
        List<Instrument> instruments = new ArrayList<>();
        while ((instrument = beanReader.read(Instrument.class, fieldMapping, processors)) != null) {
            instruments.add(instrument);
        }
        return instruments;
    }

    // Defines how to process CSV data
    private CellProcessor[] getProcessors() {
        CellProcessor[] processors = new CellProcessor[] {
                new NotNull(new ParseInt()), // exchange_token
                new NotNull(), // trading_symbol
                new org.supercsv.cellprocessor.Optional(), // name
                new org.supercsv.cellprocessor.Optional(new ParseDouble()), // last_price
                new org.supercsv.cellprocessor.Optional(new ParseDate("dd/MM/yyyy")), // expiry
                new org.supercsv.cellprocessor.Optional(), // strike
                new NotNull(new ParseDouble()), // tick_size
                new org.supercsv.cellprocessor.Optional(new ParseInt()), // lot_size
                new NotNull(), // instrument
                new NotNull(), // segment
                new NotNull(), // exchange
        };
        return processors;
    }
}