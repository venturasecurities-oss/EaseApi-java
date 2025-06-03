package com.venturasecurities;

import java.io.IOException;
import java.util.List;
import java.util.logging.Logger;
import java.util.Arrays;
import java.util.stream.Collectors;

import com.venturasecurities.easeapi.models.Instrument;
import org.json.JSONObject;
import org.json.JSONException;
import com.venturasecurities.easeapi.EaseApiGateway;
import com.venturasecurities.easeapi.http.exception.EaseApiException;

public class RunApis {

    private static final Logger logger = Logger.getLogger(RunApis.class.getName());

    public static void main(String[] args) {
        try {
            // Welcome Message
            System.out.println("\n🚀 Welcome to EaseAPI Demo!");
            System.out.println("Let's explore the power of automated trading...\n");

            // Initialize Trading Environment
            System.out.println("🔧 Setting up trading environment...");
            EaseApiGateway easeapi = new EaseApiGateway("CVnSgBwRhGhOCt6mjmUo", true, false);

            // Begin Trading Journey
            System.out.println("\n🔑 Starting Authentication Process");
            System.out.println("=================================");

            // Generate login URL
            String ssoUrl = easeapi.getSsoUrl("abcd12345");
            System.out.println("📱 Login URL Generated: " + ssoUrl);

        //     // Authenticate User
        //     System.out.println("\n🔐 Authenticating User...");
        //     JSONObject authResponse = easeapi.generateAuthToken("9XEloERcQJ", "5KzWbIZFQn");

        //     // Print authentication details in a copy-friendly format
        //     System.out.println("\n========== Authentication Response ==========");
        //     System.out.println("\n🆔 Client ID");
        //     System.out.println("----------------");
        //     System.out.println(authResponse.getString("client_id"));
        //     System.out.println("\n🔑 Auth Token");
        //     System.out.println("----------------");
        //     System.out.println(authResponse.getString("auth_token"));
        //     System.out.println("\n🔄 Refresh Token");
        //     System.out.println("----------------");
        //     System.out.println(authResponse.getString("refresh_token"));
        //     System.out.println("\n===========================================\n");

        //     // Set up Trading Session
        //     System.out.println("✨ Setting up your trading session...");
        //     easeapi.setClientId(authResponse.getString("client_id"));
        //     easeapi.setAuthToken(authResponse.getString("auth_token"));
        //     easeapi.setRefreshToken(authResponse.getString("refresh_token"));

            // Set up Trading Session (development mode with hardcoded credentials)
            System.out.println("\n✨ Setting up your trading session (development mode)...");
            easeapi.setClientId("AA0605");
            easeapi.setAuthToken("eyJraWQiOiJmWTdRYVhEYlR6TGtwYXlzMWR1Qk1kTHViSzFHcWlhZnlGd1RQWFQ1...");
            easeapi.setRefreshToken("eyJjdHkiOiJKV1QiLCJlbmMiOiJBMjU2R0NNIiwiYWxnIjoiUlNBLU9BRVAifQ.XMl...");

            // Market Overview
            System.out.println("\n📊 Fetching Market Overview");
            System.out.println("=========================");

            // Get User Profile
            System.out.println("\nFetching User Profile...");
            JSONObject profile = easeapi.getUserProfile();
            System.out.println("User Profile: " + (profile != null ? profile.toString(2) : "null"));

            // Get Fund Details
            System.out.println("\nFetching Fund Details...");
        //     JSONObject funds = easeapi.getFundDetails();
        //     System.out.println("Available Funds: " + (funds != null ? funds.toString(2) : "null"));

            // Get Instruments
            System.out.println("\nFetching Instruments...");
            List<Instrument> instruments = easeapi.getInstruments();
            System.out.println("Total Instruments: " + instruments.size());

            List<JSONObject> demoInstruments = getDemoInstruments(instruments);
            System.out.println("\n🎉 Selected Instruments for Demo: "+ demoInstruments.size());

            // Trading Operations
            System.out.println("\n💹 Trading Operations");
            System.out.println("===================");

            // Place Order (Cash Segment)
            System.out.println("\n💵💵💵 Placing Cash Order...");
            JSONObject deliveryOrder = easeapi.placeDeliveryOrder(new JSONObject()
                    .put("instrument_id", demoInstruments.get(0).getInt("Instrument ID"))
                    .put("exchange", "NSE")
                    .put("segment", "E")
                    .put("transaction_type", "B")
                    .put("order_type", "MKT")
                    .put("quantity", 1)
                    .put("price", 0.0)
                    .put("trigger_price", 0.0)
                    .put("product", "C")
                    .put("validity", "DAY")
                    .put("disclosed_quantity", 0)
                    .put("off_market_flag", 0));
            System.out.println("Delivery Order Response: " + (deliveryOrder != null ? deliveryOrder.toString(2) : "null"));

            // Place NSE FUT Order (NSE F&O Segment)
            System.out.println("\n💵💵💵 Placing NSE FUT Order...");
            JSONObject nseDerivativeOrder = easeapi.placeDeliveryOrder(new JSONObject()
                    .put("instrument_id", demoInstruments.get(2).getInt("Instrument ID"))
                    .put("exchange", "NSE")
                    .put("segment", "D")
                    .put("transaction_type", "B")
                    .put("order_type", "MKT")
                    .put("quantity", demoInstruments.get(2).getInt("Lot Size"))
                    .put("price", 0.0)
                    .put("trigger_price", 0.0)
                    .put("product", "M")
                    .put("validity", "DAY")
                    .put("disclosed_quantity", 0)
                    .put("off_market_flag", 0));
            System.out.println("Delivery NSE FUT Order Response: " + (nseDerivativeOrder != null ? nseDerivativeOrder.toString(2) : "null"));

            // Place NSE Call Option Order (NSE F&O Segment)
            System.out.println("\n💵💵💵 Placing NSE Call Option Order...");
            JSONObject nseCEDerivativeOrder = easeapi.placeDeliveryOrder(new JSONObject()
                    .put("instrument_id", demoInstruments.get(3).getInt("Instrument ID"))
                    .put("exchange", "NSE")
                    .put("segment", "D")
                    .put("transaction_type", "B")
                    .put("order_type", "MKT")
                    .put("quantity", demoInstruments.get(3).getInt("Lot Size"))
                    .put("price", 0.0)
                    .put("trigger_price", 0.0)
                    .put("product", "M")
                    .put("validity", "DAY")
                    .put("disclosed_quantity", 0)
                    .put("off_market_flag", 0));
            System.out.println("Delivery NSE Call Option Order Response: " + (nseCEDerivativeOrder != null ? nseCEDerivativeOrder.toString(2) : "null"));

            // Place NSE Put Option Order (NSE F&O Segment)
            System.out.println("\n💵💵💵 Placing NSE Put Option Order...");
            JSONObject nsePEDerivativeOrder = easeapi.placeDeliveryOrder(new JSONObject()
                    .put("instrument_id", demoInstruments.get(4).getInt("Instrument ID"))
                    .put("exchange", "NSE")
                    .put("segment", "D")
                    .put("transaction_type", "B")
                    .put("order_type", "MKT")
                    .put("quantity", demoInstruments.get(4).getInt("Lot Size"))
                    .put("price", 0.0)
                    .put("trigger_price", 0.0)
                    .put("product", "M")
                    .put("validity", "DAY")
                    .put("disclosed_quantity", 0)
                    .put("off_market_flag", 0));
            System.out.println("Delivery NSE Put Option Order Response: " + (nsePEDerivativeOrder != null ? nsePEDerivativeOrder.toString(2) : "null"));

            // Place Intraday Order (Cash Segment)
            System.out.println("\n💵💵💵 Placing Intraday Equity Order...");
            JSONObject intradayOrder = easeapi.placeIntradayOrder(new JSONObject()
                    .put("instrument_id", demoInstruments.get(0).getInt("Instrument ID"))
                    .put("exchange", "NSE")
                    .put("segment", "E")
                    .put("transaction_type", "B")
                    .put("order_type", "LMT")
                    .put("quantity", 1)
                    .put("price", demoInstruments.get(0).getDouble("Last Price"))
                    .put("trigger_price", 0.0)
                    .put("product", "I")
                    .put("validity", "DAY")
                    .put("disclosed_quantity", 0)
                    .put("off_market_flag", 0));
            System.out.println("Intraday Order Response: " + (intradayOrder != null ? intradayOrder.toString(2) : "null"));

            // Modify Existing Order
            System.out.println("\nModifying Order...");
            JSONObject modifyOrder = easeapi.modifyOrder(new JSONObject()
                    .put("order_type", "LMT")
                    .put("quantity", 1)
                    .put("price", demoInstruments.get(0).getDouble("Last Price"))
                    .put("trigger_price", 0.0)
                    .put("disc_quantity", 0)
                    .put("order_no", intradayOrder.getString("order_no"))
                    .put("validity", "DAY"));
            System.out.println("Modify Order Response: " + (modifyOrder != null ? modifyOrder.toString(2) : "null"));

            // Cancel Existing Order
            System.out.println("\nCancelling Order...");
            JSONObject cancelOrder = easeapi.cancelOrder(new JSONObject()
                    .put("order_no", intradayOrder.getString("order_no")));
            System.out.println("Cancel Order Response: " + (cancelOrder != null ? cancelOrder.toString(2) : "null"));

            // Portfolio Management
            System.out.println("\n📈 Portfolio Management");
            System.out.println("=====================");

            // Get Trade Book
            System.out.println("\nFetching Trade Book...");
            JSONObject tradeBook = easeapi.getTradebook();
            System.out.println("Trade Book: " + (tradeBook != null ? tradeBook.toString(2) : "null"));

            // Get Positions
            System.out.println("\nFetching Positions...");
            JSONObject positions = easeapi.getPositions();
            System.out.println("Positions: " + (positions != null ? positions.toString(2) : "null"));

            // Get Order Book
            System.out.println("\nFetching Order Book...");
            JSONObject orderBook = easeapi.getOrderbook();
            System.out.println("Order Book: " + (orderBook != null ? orderBook.toString(2) : "null"));

            // Get Holdings
            System.out.println("\nFetching Holdings...");
            JSONObject holdings = easeapi.getHoldings();
            System.out.println("Holdings: " + (holdings != null ? holdings.toString(2) : "null"));

            // Cleanup and Logout
            System.out.println("\n👋 Wrapping Up Session");
            System.out.println("===================");
            JSONObject logoutResponse = easeapi.logout();
            System.out.println("✅ Successfully logged out. Thank you for using EaseAPI!");

        } catch (EaseApiException e) {
            logger.severe(e.getMessage());
        } catch (JSONException | IOException e) {
            logger.severe(e.getMessage());
        }
    }

    private static List<JSONObject> getDemoInstruments(List<Instrument> instruments) {
        List<Instrument> relianceInstruments = instruments.stream()
                .filter(inst -> (inst.getName() != null && inst.getName().trim().equals("RELIANCE"))
                        || (inst.getTradingSymbol() != null && inst.getTradingSymbol().trim().contains("RELIANCE")))
                .collect(Collectors.toList());

        Instrument relianceNseEq = relianceInstruments.stream()
                .filter(inst -> inst.getExchange() != null && inst.getExchange().trim().equals("NSE"))
                .findFirst()
                .orElse(null);

        Instrument relianceBseEq = relianceInstruments.stream()
                .filter(inst -> inst.getExchange() != null && inst.getExchange().trim().equals("BSE"))
                .findFirst()
                .orElse(null);

        Instrument relianceFut = relianceInstruments.stream()
                .filter(inst -> inst.getInstrument() != null && inst.getInstrument().trim().equals("FUT")
                        && inst.getLastPrice() != 0)
                .findFirst()
                .orElse(null);

        Instrument relianceCe = relianceInstruments.stream()
                .filter(inst -> inst.getInstrument() != null && inst.getInstrument().trim().equals("CE")
                        && inst.getLastPrice() != 0)
                .findFirst()
                .orElse(null);

        Instrument reliancePe = relianceInstruments.stream()
                .filter(inst -> inst.getInstrument() != null && inst.getInstrument().trim().equals("PE")
                        && inst.getLastPrice() != 0)
                .findFirst()
                .orElse(null);

        return Arrays.asList(
                new JSONObject()
                        .put("Type", "RELIANCE NSE EQ")
                        .put("Trading Symbol", relianceNseEq != null ? relianceNseEq.getTradingSymbol() : null)
                        .put("Instrument ID", relianceNseEq != null ? relianceNseEq.getExchangeToken() : null)
                        .put("Last Price", relianceNseEq != null ? relianceNseEq.getLastPrice() : 0)
                        .put("Lot Size", relianceNseEq != null ? relianceNseEq.getLotSize() : 0),
                new JSONObject()
                        .put("Type", "RELIANCE BSE EQ")
                        .put("Trading Symbol", relianceBseEq != null ? relianceBseEq.getTradingSymbol() : null)
                        .put("Instrument ID", relianceBseEq != null ? relianceBseEq.getExchangeToken() : null)
                        .put("Last Price", relianceBseEq != null ? relianceBseEq.getLastPrice() : 0)
                        .put("Lot Size", relianceBseEq != null ? relianceBseEq.getLotSize() : 0),
                new JSONObject()
                        .put("Type", "RELIANCE FUT")
                        .put("Trading Symbol", relianceFut != null ? relianceFut.getTradingSymbol() : null)
                        .put("Instrument ID", relianceFut != null ? relianceFut.getExchangeToken() : null)
                        .put("Last Price", relianceFut != null ? relianceFut.getLastPrice() : 0)
                        .put("Lot Size", relianceFut != null ? relianceFut.getLotSize() : 0),
                new JSONObject()
                        .put("Type", "RELIANCE CE")
                        .put("Trading Symbol", relianceCe != null ? relianceCe.getTradingSymbol() : null)
                        .put("Instrument ID", relianceCe != null ? relianceCe.getExchangeToken() : null)
                        .put("Last Price", relianceCe != null ? relianceCe.getLastPrice() : 0)
                        .put("Lot Size", relianceCe != null ? relianceCe.getLotSize() : 0),
                new JSONObject()
                        .put("Type", "RELIANCE PE")
                        .put("Trading Symbol", reliancePe != null ? reliancePe.getTradingSymbol() : null)
                        .put("Instrument ID", reliancePe != null ? reliancePe.getExchangeToken() : null)
                        .put("Last Price", reliancePe != null ? reliancePe.getLastPrice() : 0)
                        .put("Lot Size", reliancePe != null ? reliancePe.getLotSize() : 0)
        );
    }
}
