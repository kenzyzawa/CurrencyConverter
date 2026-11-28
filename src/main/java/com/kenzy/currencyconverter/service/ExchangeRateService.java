package com.kenzy.currencyconverter.service;

import java.util.HashMap;
import java.util.Map;

public class ExchangeRateService {

    private final Map<String, Double> usdExchangeRates = new HashMap<>();
    private final Map<String, Double> defaultRates = new HashMap<>();
    
    // Map tambahan untuk persentase harian
    private final Map<String, String> dailyChanges = new HashMap<>();

    public ExchangeRateService() {
        // Base Rates against 1 USD
        defaultRates.put("USD", 1.0);
        defaultRates.put("IDR", 18116.0);
        defaultRates.put("EUR", 0.92);
        defaultRates.put("GBP", 0.79);
        defaultRates.put("JPY", 157.0);
        defaultRates.put("MYR", 4.08);
        defaultRates.put("SGD", 1.34);
        defaultRates.put("SAR", 3.75);
        defaultRates.put("AUD", 1.51);
        defaultRates.put("CNY", 6.68);

        // Data Persentase Perubahan Harian (26 Oktober)
        dailyChanges.put("IDR", "+0,09%");
        dailyChanges.put("EUR", "-0,05%");
        dailyChanges.put("GBP", "+0,12%");
        dailyChanges.put("JPY", "+0,08%");
        dailyChanges.put("MYR", "+0,01%");
        dailyChanges.put("SGD", "-0,03%");
        dailyChanges.put("SAR", "+0,00%");
        dailyChanges.put("AUD", "-0,15%");
        dailyChanges.put("CNY", "+0,04%");

        usdExchangeRates.putAll(defaultRates);
    }

    public double getRate(String fromCode, String toCode) {
        double fromRate = usdExchangeRates.getOrDefault(fromCode, 1.0);
        double toRate = usdExchangeRates.getOrDefault(toCode, 1.0);
        return toRate / fromRate;
    }

    public double getRateAgainstUSD(String currencyCode) {
        return usdExchangeRates.getOrDefault(currencyCode, 1.0);
    }

    public void setRateAgainstUSD(String currencyCode, double newRate) {
        usdExchangeRates.put(currencyCode, newRate);
    }

    public void resetRateToDefault(String currencyCode) {
        if (defaultRates.containsKey(currencyCode)) {
            usdExchangeRates.put(currencyCode, defaultRates.get(currencyCode));
        }
    }

    // Getter untuk mendapatkan persentase harian
    public String getDailyChange(String currencyCode) {
        return dailyChanges.getOrDefault(currencyCode, "+0,00%");
    }
}