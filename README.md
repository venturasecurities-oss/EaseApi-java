# 🚀 EaseAPI Java SDK

[![Maven Central](https://img.shields.io/maven-central/v/com.venturasecurities.easeapi/ventura-easeapi.svg?label=Maven%20Central)](https://search.maven.org/search?q=g:%22com.venturasecurities.easeapi%22%20AND%20a:%22ventura-easeapi%22)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

> The official Java client for communicating with [EaseAPI](https://easeapi.venturasecurities.com) - Your gateway to complete investment and trading solutions.

## ✨ Features

- 🔐 Secure authentication flow
- 📊 Real-time order execution
- 💼 Portfolio management
- 📈 Market data access
- 🔄 Order modification and cancellation
- 📱 User profile management

## 📦 Installation

> 🔜 Coming Soon! The EaseAPI SDK will be available on Maven Central shortly.
> 
> Once published, you'll be able to install it using:

### Gradle

```gradle
implementation 'com.venturasecurities.easeapi:ventura-easeapi:1.0.0'
```

### Maven

```xml
<dependency>
    <groupId>com.venturasecurities.easeapi</groupId>
    <artifactId>ventura-easeapi</artifactId>
    <version>1.0.0</version>
</dependency>
```

> ⭐️ Star this repository to get notified when we publish the SDK!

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
- [Sample Code](src/main/java/com/venturasecurities/RunApis.java)

## 🧪 Running Examples

### Unix-based systems

```bash
./gradlew run
```

### Windows systems

```bash
gradlew run
```

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

⭐️ If you find this SDK helpful, please consider giving it a star on GitHub!

_Built with ❤️ by Engineering at [Ventura Securities Ltd.](https://www.ventura1.com)_
