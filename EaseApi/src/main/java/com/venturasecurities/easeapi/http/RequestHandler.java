package com.venturasecurities.easeapi.http;

import java.io.IOException;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import org.json.JSONException;
import org.json.JSONObject;

import com.venturasecurities.easeapi.EaseApiGateway;
import com.venturasecurities.easeapi.http.exception.EaseApiException;
import com.venturasecurities.easeapi.http.exception.ParametersException;
import com.venturasecurities.easeapi.utils.Utils;

import okhttp3.FormBody;
import okhttp3.HttpUrl;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;

public class RequestHandler {

    private OkHttpClient client;
    private final boolean enableIpv6;
    private String USER_AGENT = "EaseApi-java/1.1.0";

    // Declare the headers map to store key-value pairs for headers
    private Map<String, String> headers = new HashMap<>();

    public RequestHandler() {
        this(false);
    }

    /**
     * @param enableIpv6 - when false (default) requests are made over IPv4 only.
     */
    public RequestHandler(boolean enableIpv6) {
        this.enableIpv6 = enableIpv6;

        OkHttpClient.Builder builder = new OkHttpClient.Builder();
        builder.connectTimeout(10000, TimeUnit.MILLISECONDS);
        if (!enableIpv6) {
            builder.dns(new Ipv4Dns());
        }

        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);
        
        if (EaseApiGateway.DISABLE_SSL) {
            this.client = getUnsafeOkHttpClient();
        } else if (EaseApiGateway.ENABLE_LOGGING) {
            client = builder.addInterceptor(logging).build();
        } else {
            client = builder.build();
        }
    }

    // Method to create an unsafe OkHttpClient that bypasses SSL verification
    private OkHttpClient getUnsafeOkHttpClient() {
        try {
            // Create a trust manager that does not validate certificate chains
            final TrustManager[] trustAllCerts = new TrustManager[]{
                new X509TrustManager() {
                    @Override
                    public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {}

                    @Override
                    public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {}

                    @Override
                    public X509Certificate[] getAcceptedIssuers() {
                        return new X509Certificate[]{};
                    }
                }
            };

            // Install the all-trusting trust manager
            final SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, trustAllCerts, new java.security.SecureRandom());

            // Create an SSL socket factory with our all-trusting manager
            final SSLSocketFactory sslSocketFactory = sslContext.getSocketFactory();

            OkHttpClient.Builder builder = new OkHttpClient.Builder();
            builder.sslSocketFactory(sslSocketFactory, (X509TrustManager) trustAllCerts[0]);
            builder.hostnameVerifier((hostname, session) -> true); // Bypass hostname verification

            builder.connectTimeout(10000, TimeUnit.MILLISECONDS);
            if (!enableIpv6) {
                builder.dns(new Ipv4Dns());
            }

            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            if (EaseApiGateway.ENABLE_LOGGING) {
                builder.addInterceptor(logging);
            }

            return builder.build();
        } catch (NoSuchAlgorithmException | KeyManagementException e) {
            throw new RuntimeException("Failed to create a trust-all SSL client", e);
        }
    }

    // Method to add headers dynamically
    public void addHeader(String key, String value) {
        headers.put(key, value);
    }

    public JSONObject getRequest(String url, String appKey, String clientId, String authToken)
            throws IOException, EaseApiException, JSONException {
        Request request = createGetRequest(url, appKey, clientId, authToken);
        Response response = client.newCall(request).execute();
        String body = response.body().string();
        JSONObject json = new ResponseHandler().handle(response, body);
        response.close();
        return json;
    }

    public JSONObject getRequest(String url, Map<String, Object> params, String appKey, String clientId,
            String authToken) throws IOException, EaseApiException, JSONException {
        Request request = createGetRequest(url, params, appKey, clientId, authToken);
        Response response = client.newCall(request).execute();
        String body = response.body().string();
        JSONObject json = new ResponseHandler().handle(response, body);
        response.close();
        return json;
    }

    public JSONObject postRequest(String url, Map<String, Object> params, String appKey, String clientId,
            String authToken) throws IOException, EaseApiException, JSONException {
        Request request = createPostRequest(url, params, appKey, clientId, authToken);
        Response response = client.newCall(request).execute();
        String body = response.body().string();
        JSONObject json = new ResponseHandler().handle(response, body);
        response.close();
        return json;
    }

    public JSONObject postRequestJSON(String url, JSONObject jsonObject, Map<String, Object> queryParams, String appKey)
            throws IOException, EaseApiException, JSONException {
        Request request = createJsonPostRequest(url, jsonObject, queryParams, appKey);
        Response response = client.newCall(request).execute();
        String body = response.body().string();
        JSONObject json = new ResponseHandler().handle(response, body);
        response.close();
        return json;
    }

    public JSONObject postRequestJSON(String url, JSONObject jsonObject, Map<String, Object> queryParams, String appKey,
            String clientId, String authToken) throws IOException, EaseApiException, JSONException {
        Request request = createJsonPostRequest(url, jsonObject, queryParams, appKey, clientId, authToken);
        Response response = client.newCall(request).execute();
        String body = response.body().string();
        JSONObject json = new ResponseHandler().handle(response, body);
        response.close();
        return json;
    }

    public JSONObject getRequest(String url, String commonKey, String[] values, String appKey, String clientId,
            String authToken) throws IOException, EaseApiException, JSONException {
        Request request = createGetRequest(url, commonKey, values, appKey, clientId, authToken);
        Response response = client.newCall(request).execute();
        String body = response.body().string();
        JSONObject json = new ResponseHandler().handle(response, body);
        response.close();
        return json;
    }

    public String getCSVRequest(String url, String appKey, String clientId, String authToken)
            throws IOException, EaseApiException, JSONException {
        if (Utils.isNullOrEmpty(appKey) || Utils.isNullOrEmpty(clientId) || Utils.isNullOrEmpty(authToken)) {
            throw new ParametersException("Request parameters are missing");
        }
        Request request = new Request.Builder().url(url)
                .header("User-Agent", USER_AGENT)
                .header("X-EaseApi-Version", "1")
                .header("x-app-key", appKey)
                .header("x-client-id", clientId)
                .header("Authorization", "Bearer " + authToken)
                .build();
        Response response = client.newCall(request).execute();
        String body = response.body().string();
        String data = new ResponseHandler().handle(response, body, "csv");
        response.close();
        return data;
    }

    public Request createGetRequest(String url, String appKey, String clientId, String authToken)
            throws EaseApiException {
        if (Utils.isNullOrEmpty(appKey) || Utils.isNullOrEmpty(clientId) || Utils.isNullOrEmpty(authToken)) {
            throw new ParametersException("Request parameters are missing");
        }
        HttpUrl.Builder httpBuilder = HttpUrl.parse(url).newBuilder();
        return new Request.Builder().url(httpBuilder.build())
                .header("User-Agent", USER_AGENT)
                .header("X-EaseApi-Version", "1")
                .header("x-app-key", appKey)
                .header("x-client-id", clientId)
                .header("Authorization", "Bearer " + authToken)
                .build();
    }

    public Request createGetRequest(String url, Map<String, Object> params, String appKey, String clientId,
            String authToken) throws EaseApiException {
        if (Utils.isNullOrEmpty(appKey) || Utils.isNullOrEmpty(clientId) || Utils.isNullOrEmpty(authToken)) {
            throw new ParametersException("Request parameters are missing");
        }
        HttpUrl.Builder httpBuilder = HttpUrl.parse(url).newBuilder();
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            httpBuilder.addQueryParameter(entry.getKey(), entry.getValue().toString());
        }

        return new Request.Builder().url(httpBuilder.build())
                .header("User-Agent", USER_AGENT)
                .header("X-EaseApi-Version", "1")
                .header("x-app-key", appKey)
                .header("x-client-id", clientId)
                .header("Authorization", "Bearer " + authToken)
                .build();
    }

    public Request createGetRequest(String url, String commonKey, String[] values, String appKey, String clientId,
            String authToken) throws EaseApiException {
        if (Utils.isNullOrEmpty(appKey) || Utils.isNullOrEmpty(clientId) || Utils.isNullOrEmpty(authToken)) {
            throw new ParametersException("Request parameters are missing");
        }
        HttpUrl.Builder httpBuilder = HttpUrl.parse(url).newBuilder();
        for (String value : values) {
            httpBuilder.addQueryParameter(commonKey, value);
        }
        return new Request.Builder().url(httpBuilder.build())
                .header("User-Agent", USER_AGENT)
                .header("X-EaseApi-Version", "1")
                .header("x-app-key", appKey)
                .header("x-client-id", clientId)
                .header("Authorization", "Bearer " + authToken)
                .build();
    }

    public Request createPostRequest(String url, Map<String, Object> params, String appKey, String clientId,
            String authToken) throws EaseApiException {
        if (Utils.isNullOrEmpty(appKey) || Utils.isNullOrEmpty(clientId) || Utils.isNullOrEmpty(authToken)) {
            throw new ParametersException("Request parameters are missing");
        }
        FormBody.Builder builder = new FormBody.Builder();
        if (params != null && !params.isEmpty()) {
            for (Map.Entry<String, Object> entry : params.entrySet()) {
                builder.add(entry.getKey(), entry.getValue().toString());
            }
        }

        RequestBody requestBody = builder.build();
        Request request = new Request.Builder().url(url).post(requestBody)
                .header("User-Agent", USER_AGENT)
                .header("X-EaseApi-Version", "1")
                .header("x-app-key", appKey)
                .header("x-client-id", clientId)
                .header("Authorization", "Bearer " + authToken)
                .build();
        return request;
    }

    public Request createJsonPostRequest(String url, JSONObject jsonObject, Map<String, Object> queryParams,
            String appKey, String clientId, String authToken) throws EaseApiException {
        if (Utils.isNullOrEmpty(appKey) || Utils.isNullOrEmpty(clientId) || Utils.isNullOrEmpty(authToken)) {
            throw new ParametersException("Request parameters are missing");
        }
        MediaType JSON = MediaType.parse("application/json; charset=utf-8");

        HttpUrl.Builder httpBuilder = HttpUrl.parse(url).newBuilder();
        if (queryParams != null && !queryParams.isEmpty()) {
            for (Map.Entry<String, Object> entry : queryParams.entrySet()) {
                httpBuilder.addQueryParameter(entry.getKey(), entry.getValue().toString());
            }
        }

        RequestBody body = RequestBody.create(jsonObject.toString(), JSON);
        Request request;
        request = queryParams != null && !queryParams.isEmpty() ? new Request.Builder()
                .url(httpBuilder.build())
                .header("User-Agent", USER_AGENT)
                .header("X-EaseApi-Version", "1")
                .header("x-app-key", appKey)
                .header("x-client-id", clientId)
                .header("Authorization", "Bearer " + authToken)
                .post(body)
                .build()
                : new Request.Builder()
                        .url(url)
                        .header("User-Agent", USER_AGENT)
                        .header("X-EaseApi-Version", "1")
                        .header("x-app-key", appKey)
                        .header("x-client-id", clientId)
                        .header("Authorization", "Bearer " + authToken)
                        .post(body)
                        .build();
        return request;
    }

    public Request createJsonPostRequest(String url, JSONObject jsonObject, Map<String, Object> queryParams,
            String appKey) throws EaseApiException {
        if (Utils.isNullOrEmpty(appKey)) {
            throw new ParametersException("Request parameters are missing");
        }
        MediaType JSON = MediaType.parse("application/json; charset=utf-8");

        HttpUrl.Builder httpBuilder = HttpUrl.parse(url).newBuilder();
        if (queryParams != null && !queryParams.isEmpty()) {
            for (Map.Entry<String, Object> entry : queryParams.entrySet()) {
                httpBuilder.addQueryParameter(entry.getKey(), entry.getValue().toString());
            }
        }

        RequestBody body = RequestBody.create(jsonObject.toString(), JSON);
        Request request;
        request = queryParams != null && !queryParams.isEmpty() ? new Request.Builder()
                .url(httpBuilder.build())
                .header("User-Agent", USER_AGENT)
                .header("X-EaseApi-Version", "1")
                .header("x-app-key", appKey)
                .post(body)
                .build()
                : new Request.Builder()
                        .url(url)
                        .header("User-Agent", USER_AGENT)
                        .header("X-EaseApi-Version", "1")
                        .header("x-app-key", appKey)
                        .post(body)
                        .build();
        return request;
    }
}