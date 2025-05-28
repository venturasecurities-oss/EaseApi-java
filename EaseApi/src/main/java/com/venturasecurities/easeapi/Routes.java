package com.venturasecurities.easeapi;

import java.util.HashMap;
import java.util.Map;

public class Routes {

    public Map<String, String> routes;
    private static String _rootUrl = "https://easeapi.venturasecurities.com";
    private static String _loginUrl = "/auth/v1/login";

    public Routes() {
        routes = new HashMap<String, String>() {
            {
                put("generate_auth_token", "/login/v1/authorization/token");
                put("get_instruments", "/instrument/v1/instruments");
                put("get_fund_details", "/user/v1/fund_details");
                put("get_user_profile", "/user/v1/profile");
                put("place_delivery_order", "/trade/v1/delivery");
                put("place_intraday_order", "/trade/v1/intraday/regular");
                put("modify_order", "/trade/v1/modify");
                put("cancel_order", "/trade/v1/cancel");
                put("get_orderbook", "/trade/v1/orders");
                put("get_tradebook", "/trade/v1/trades");
                put("holdings", "/portfolio/v1/holdings");
                put("positions", "/portfolio/v1/positions");
                put("logout", "/user/v1/logout");
            }
        };
    }

    public String get(String key) {
        return routes.get(key);
    }

    public String getWithRootUrl(String key) {
        return _rootUrl + routes.get(key);
    }

    public String getLoginUrl() {
        return( _rootUrl + _loginUrl);
    }
}
