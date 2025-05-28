package com.venturasecurities.easeapi.http;

import com.venturasecurities.easeapi.EaseApiGateway;
import com.venturasecurities.easeapi.http.exception.AuthTokenException;
import com.venturasecurities.easeapi.http.exception.DataException;
import com.venturasecurities.easeapi.http.exception.EaseApiException;
import com.venturasecurities.easeapi.http.exception.GeneralException;
import okhttp3.Response;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

public class ResponseHandler {

    public JSONObject handle(Response response, String body) throws IOException, EaseApiException, JSONException {
        if (!body.isEmpty() && response.header("Content-Type").contains("json")) {
            JSONObject jsonObject = new JSONObject(body);
            if (jsonObject.has("session_expired") && Boolean.FALSE.equals(jsonObject.get("session_expired")) ||
                    jsonObject.has("status") && Boolean.FALSE.equals(jsonObject.get("status"))) {
                throw handleResponseException(jsonObject, response.code());
            }
            return jsonObject;
        } else {
            throw new DataException("Unexpected content type received from server: " + response.header("Content-Type") + " " + body, response.code());
        }
    }

    public String handle(Response response, String body, String type) throws IOException, EaseApiException, JSONException {
        if (response.header("Content-Type").contains("csv")) {
            return body;
        } else if (response.header("Content-Type").contains("json")) {
            throw handleResponseException(new JSONObject(body), response.code());
        } else {
            throw new DataException("Unexpected content type received from server: " + response.header("Content-Type") + " " + body, response.code());
        }
    }

    private EaseApiException handleResponseException(JSONObject jsonObject, int code) throws JSONException {
        if (jsonObject.has("session_expired") && Boolean.FALSE.equals(jsonObject.get("session_expired"))) {
            if (EaseApiGateway.sessionExpiryHook != null) {
                EaseApiGateway.sessionExpiryHook.sessionExpired();
            }
            return new AuthTokenException(jsonObject.getString("message"), code);
        } else if (jsonObject.has("status") && Boolean.FALSE.equals(jsonObject.get("status"))) {
            return new GeneralException(jsonObject.getString("message"), code);
        } else {
            return new EaseApiException(jsonObject.getString("message"), code);
        }
    }
}
