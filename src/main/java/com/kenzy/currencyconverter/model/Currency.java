package com.kenzy.currencyconverter.model;

public class Currency {
    private String code;        // Contoh: "USD"
    private String name;        // Contoh: "US Dollar"
    private String symbol;      // Contoh: "$"
    private String flagPath;    // Contoh: "/images/flags/USD.png"

    public Currency(String code, String name, String symbol, String flagPath) {
        this.code = code;
        this.name = name;
        this.symbol = symbol;
        this.flagPath = flagPath;
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public String getSymbol() { return symbol; }
    public String getFlagPath() { return flagPath; }

    @Override
    public String toString() {
        return symbol + " " + code;
    }
}