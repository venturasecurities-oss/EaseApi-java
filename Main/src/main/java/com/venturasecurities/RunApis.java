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
            easeapi.setAuthToken("eyJraWQiOiJmWTdRYVhEYlR6TGtwYXlzMWR1Qk1kTHViSzFHcWlhZnlGd1RQWFQ1V1dZPSIsImFsZyI6IlJTMjU2In0.eyJzdWIiOiI5NTg4MTg4Yy0yZWYxLTQ1MzktYWM0NC1kZmU1NzY4OGQyNTAiLCJpc3MiOiJodHRwczpcL1wvY29nbml0by1pZHAuYXAtc291dGgtMS5hbWF6b25hd3MuY29tXC9hcC1zb3V0aC0xX3Njc1VQdFM1QiIsImNsaWVudF9pZCI6IjUwdWVjOXJwN241cGVjaDliaDIxcTU3N3RjIiwib3JpZ2luX2p0aSI6ImU5NDRmYjFmLTg2MzctNDdmZC04ODgzLTYzNjdkYTI3MzgzOCIsImV2ZW50X2lkIjoiYjgyMmE2ZmEtYTY1Yi00ZmM3LTg2NzgtYmZiMzViMGJhZjU0IiwidG9rZW5fdXNlIjoiYWNjZXNzIiwic2NvcGUiOiJhd3MuY29nbml0by5zaWduaW4udXNlci5hZG1pbiIsImF1dGhfdGltZSI6MTc0MDQ3ODY3MCwiZXhwIjoxNzQwNTY1MDcwLCJpYXQiOjE3NDA0Nzg2NzAsImp0aSI6IjM3OGVhZDA0LWY0YmUtNGIxMi05N2ExLTYyZWU5NjBiZDJjMSIsInVzZXJuYW1lIjoiYWEwNjA1In0.CxGeSIvSbyoUXeILJsgkrtYb91S6-0Znge-J11B5XdGuWomu0aZ78fNAIuFwBQyP_NsQL5ktSlG53asJEzGnyadUrjKOLpZJlAj2YEl7D0jNzLHzAcgZrS7pLEkldvnZ5DyCS3NJ7oqdOqOu72wgo9ZSegEwND1peAYcOvVBP5gKJkr802romT5FhobaY22FfbdnZJUCt0wXtszBFSd11jydVTizwXL5OkweT2R-e5xyjXu99tO3nn0FKLzigaL3x00F3A6cJ_Nw56J9lDmRFQB1G6P_aNVd3PiQ_qKD4k1_XGMpwsGDIG7pjeQPuvN3llPVhvcvWRBxvt4Gldub0Q");
            easeapi.setRefreshToken("eyJjdHkiOiJKV1QiLCJlbmMiOiJBMjU2R0NNIiwiYWxnIjoiUlNBLU9BRVAifQ.XMlcuheqIHRViH31V2CAagAxLHO0XWFNmo6SM2WhmZlw9zQfKpdhk7dpGzle3jYg8dodhahPyE3_PA5ucLYFi5uWxe6lzsRAfJWGk5NHrI4h-rN0C8WsEW-l_Q0vllEumHhB7EWTEEZj9-zHP4LoH40m3KGbW9gUfRsfCLU1JPyWhVsDWySG_vJsi3t3NBWlCw1HgvkWW9oGf_Lx_13pllxzVQ5t-ktsNo0DOxXz0IXOeJYOnpgFEeOjMw9sBsH7WIhmOZy6Wv3iIIkw2Ctyek685krwcO4qFjWT10_4zMZwsO7raIhT2o8AwnoCbEabN9AM8brcCJJRPW39FazvJA.7Sj9mImJ2alQ34kr.KDYkKkof7xqeLac4VYLGoI1SP7WkrGhbA_s0nxJeA3cERjfpZiBRtKI_n1S7EjCUtP3DmzTKIUlzIPUVESY5cLc4LFV9f1nygFFksU9UzupDcsbZe-y_C_ZhSEkLnsF_UlULP9Nxw1ZMel5oGbjSwQPAJam0JtW-g-tZf0OmHQudFI22i6mrlUkPhNLWOcXOQV6icN_HOtPD9TkLdiXpqJT8el6W6pshtUUgNX0Y3SpFi--_LwMRewjxzgF_36dGp5MuUuf3oPUl38SSFJkv8FpWqYwPh9RDb5AcVrDMv2IzUnC-yBIRA2mBNzwtzXoGAVRLT4UPO-VwhGrO_x2eiZJdhhRIXWhL8W5BxkJ4i2gTo3a3yXC_fpyfmmZiplSkzFmsuy3Hbonwh0Gm01WG2dq5CgihsAeKNYpmITB2fjrFmIbUmJFkO3CdM4aq_PJutJIT3NXqdbn85PiMK2z4V024BRjx36ZrIYXOgzBqNVYiHWJYmMvwGeXZuZD25HCU7ovAwyEaBQUWCMRAN0SsNQhmRJ1aNLVjY9Ta5X6sZHeUbxTu8ufYbvtoLc6huaThwew5joM33glkf1tLMyA707vJDVIFrs1m4phsC36phxbDAxMGHc457N3WPqphkD7c_W2gGHz4H5ETdKv6LX6SnXGHpaCSa7LO0-0W-2lsvdnZYmFqTAn2NvmVEGIkHwYFiZfBisAU_xgS52R-mlHlwb11PCNMtkaKqi_c4kK3u8YSnZtPdfKAmXsKDAiwpnwlr6FVDLtZaiGB6rkdFvHimkA1LupZ4xu7XNAyNja3JIrOR8RWO2WXS5XeER1vW97kswFxZneD1GgfBxFXTBY6c4pv7xYfFetlJ5OH8bn3sNUZGIdMISvumP4T5hTPcAmTmSR2gk2QIWtlZB3PNnipIiN3Dnrv8v2lpXwuw2ipxvx7gvH9DxEzNz12SuaG6xbp8iosEAnWoUv_YK99LdfOlYeMC6llvID4v-2nnl3Pyhdkv2YGlqKtq1OCmdSW4VMXS8RaYen1J2JnM4ZBA3A4WSyvd8X-ocfHLZikvgsw2EcmkVrXhwWImlCzqHmgcA2sOukJlgQeeeu134o_m2xrOi5Ebbsh9r7UA2Sh85NTwMxoqSGAeTUpiwCstSEZYfqmIqgwjZ9ZF7HmTbqrlENZX8NDoybEckV3K-dVDYotHgWJFxWsHC9gxlD1Lmlhm1zAhJYvrQJOdNq1uSjRh1T5lmxt_Btmpn1Bc1zC0p16GSqHrZ8GPhhXvJkU2gTJG3Msr73-5utGVw.YLmQMTUChd6jGOe_Xi4MMQ");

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
