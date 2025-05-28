package com.venturasecurities.easeapi.models;


import java.util.Date;

public class Instrument {

    public int exchangeToken;
    public String tradingSymbol;
    public String name;
    public double lastPrice;
    public Date expiry;
    public String strike;
    public double tickSize;
    public int lotSize;
    public String instrument;
    public String segment;
    public String exchange;

    public int getExchangeToken() {
        return exchangeToken;
    }

    public void setExchangeToken(int exchangeToken) {
        this.exchangeToken = exchangeToken;
    }

    public String getTradingSymbol() {
        return tradingSymbol;
    }

    public void setTradingSymbol(String tradingSymbol) {
        this.tradingSymbol = tradingSymbol;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getLastPrice() {
        return lastPrice;
    }

    public void setLastPrice(double lastPrice) {
        this.lastPrice = lastPrice;
    }

    public Date getExpiry() {
        return expiry;
    }

    public void setExpiry(Date expiry) {
        this.expiry = expiry;
    }

    public String getStrike() {
        return strike;
    }

    public void setStrike(String strike) {
        this.strike = strike;
    }

    public double getTickSize() {
        return tickSize;
    }

    public void setTickSize(double tickSize) {
        this.tickSize = tickSize;
    }

    public int getLotSize() {
        return lotSize;
    }

    public void setLotSize(int lotSize) {
        this.lotSize = lotSize;
    }

    public String getInstrument() {
        return instrument;
    }

    public void setInstrument(String instrument) {
        this.instrument = instrument;
    }

    public String getSegment() {
        return segment;
    }

    public void setSegment(String segment) {
        this.segment = segment;
    }

    public String getExchange() {
        return exchange;
    }

    public void setExchange(String exchange) {
        this.exchange = exchange;
    }

    @Override
    public String toString() {
        return "Instrument{" +
                "exchangeToken='" + exchangeToken + '\'' +
                ", tradingSymbol='" + tradingSymbol + '\'' +
                ", name='" + name + '\'' +
                ", lastPrice='" + lastPrice + '\'' +
                ", expiry='" + expiry + '\'' +
                ", strike='" + strike + '\'' +
                ", tickSize='" + tickSize + '\'' +
                ", lotSize='" + lotSize + '\'' +
                ", instrument='" + instrument + '\'' +
                ", segment='" + segment + '\'' +
                ", exchange='" + exchange + '\'' +
                '}';
    }
}
