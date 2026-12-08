# 🚀 EaseAPI Java SDK

[![Maven Central](https://img.shields.io/maven-central/v/com.venturasecurities.easeapi/ventura-easeapi.svg?label=Maven%20Central)](https://search.maven.org/search?q=g:%22com.venturasecurities.easeapi%22%20AND%20a:%22ventura-easeapi%22)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

> The official Java client for communicating with [EaseAPI](https://easeapi.venturasecurities.com) - Your gateway to complete investment and trading solutions.

## ✨ Features

- 🔐 Secure authentication flow
- 📊 Real-time order execution
- 💼 Portfolio management
- 📈 Market data access
- ⚡ WebSocket client for real-time market data & order status updates
- 🔄 Order modification and cancellation
- 📱 User profile management

## 📦 Installation

### Gradle

```gradle
implementation 'com.venturasecurities.easeapi:ventura-easeapi:1.1.0'
```

### Maven

```xml
<dependency>
    <groupId>com.venturasecurities.easeapi</groupId>
    <artifactId>ventura-easeapi</artifactId>
    <version>1.1.0</version>
</dependency>
```

## 🌐 IPv4 / IPv6 Connections

Connections are **IPv4 only by default**, so the SDK behaves the same on
dual-stack and IPv4-only machines. To let the operating system pick IPv4 or
IPv6 (dual stack), pass `enableIpv6 = true`:

```java
// HTTP APIs (default: IPv4 only)
EaseApiGateway easeapi = new EaseApiGateway("YOUR_APP_KEY", false, false, true);

// WebSocket / ticker (default: IPv4 only)
EaseApiTicker ticker = new EaseApiTicker(APP_KEY, CLIENT_ID, AUTH_TOKEN, true);

// or, with a parameter map
Map<String, String> params = new HashMap<>();
params.put("app_key", APP_KEY);
params.put("client_id", CLIENT_ID);
params.put("authorization", AUTH_TOKEN);
params.put("enable_ipv6", "true");
EaseApiTicker tickerFromMap = new EaseApiTicker(params);
```

You only need this if your machine or network reaches the API over IPv6 (for
example an IPv6-only/NAT64 network, or DNS that returns only AAAA records).

## 🚀 Quick Start

1. **Register for API Keys**
   - Visit [EaseAPI Portal](https://easeapi.venturasecurities.com/portal)
   - Create an account and obtain your `app_key` and `secret_key`

2. **Initialize the SDK**

```java
import com.venturasecurities.easeapi.EaseApiGateway;

public class Main {
    public static void main(String[] args) {
        EaseApiGateway easeapi = new EaseApiGateway("YOUR_APP_KEY", false, false);
    }
}
```

## 🔑 Authentication Flow

```java
// Step 1: Generate SSO URL
String ssoUrl = easeapi.getSsoUrl("STATE_VARIABLE");

// Step 2: Generate auth token
JSONObject authResponse = easeapi.generateAuthToken("YOUR_REQUEST_TOKEN", "YOUR_SECRET_KEY");

// Step 3: Set credentials
easeapi.setClientId(authResponse.getString("client_id"));
easeapi.setAuthToken(authResponse.getString("auth_token"));
easeapi.setRefreshToken(authResponse.getString("refresh_token"));
```

## ⚡ WebSocket Ticker Usage

Subscribe to real-time market data ticks and order status updates via `EaseApiTicker`.

```java
import com.venturasecurities.easeapi.ticker.EaseApiTicker;
import java.util.Arrays;

public class TickerExample {
    public static void main(String[] args) {
        EaseApiTicker ticker = new EaseApiTicker("YOUR_APP_KEY", "YOUR_CLIENT_ID", "YOUR_AUTH_TOKEN");

        ticker.setOnConnectListener((client, response) -> {
            System.out.println("WebSocket Connected!");
            ticker.subscribe(Arrays.asList("2885", "15"), EaseApiTicker.EXCHANGE_NSE);
        });

        ticker.setOnTicksListener((client, ticks) -> {
            System.out.println("Tick data: " + ticks.toString(2));
        });

        ticker.setOnErrorListener((client, error) -> {
            System.err.println("Error: " + error.getMessage());
        });

        // Connect to Market Data WebSocket endpoint
        ticker.connect();
    }
}
```

## 💡 Usage Examples

### 👤 Get User Profile

```java
JSONObject profile = easeapi.getUserProfile();
System.out.println(profile.toString(2));
```

### 📈 Place Delivery Order

```java
JSONObject orderResponse = easeapi.placeDeliveryOrder(new JSONObject()
    .put("instrument_id", 2885)
    .put("exchange", "NSE")
    .put("segment", "E")
    .put("transaction_type", "B")
    .put("order_type", "MKT")
    .put("quantity", 1)
    .put("price", 1224.0)
    .put("product", "C")
    .put("validity", "DAY"));
System.out.println(orderResponse.toString(2));
```

## 📚 Documentation

For detailed API documentation and more examples:
- [EaseAPI Documentation](https://easeapi.venturasecurities.com/docs)
- [Sample Code](Main/src/main/java/com/venturasecurities/RunApis.java)
- [WebSocket Sample Code](Main/src/main/java/com/venturasecurities/RunWebSocket.java)

## 🧪 Running Examples

```bash
./gradlew run
```

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

⭐️ If you find this SDK helpful, please consider giving it a star on GitHub!

_Built with ❤️ by Engineering at [Ventura Securities Ltd.](https://www.ventura1.com)_
