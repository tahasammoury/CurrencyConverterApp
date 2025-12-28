package com.example.currencyconverterapp;

import com.google.firebase.Timestamp;

public class ConversionHistory {
    private String fromCurrency;
    private String toCurrency;
    private double inputAmount;
    private double resultAmount;
    private Timestamp timestamp;

    public ConversionHistory() { }

    public ConversionHistory(String fromCurrency, String toCurrency, double inputAmount, double resultAmount, Timestamp timestamp) {
        this.fromCurrency = fromCurrency;
        this.toCurrency = toCurrency;
        this.inputAmount = inputAmount;
        this.resultAmount = resultAmount;
        this.timestamp = timestamp;
    }

    public String getFromCurrency() { return fromCurrency; }
    public String getToCurrency() { return toCurrency; }
    public double getInputAmount() { return inputAmount; }
    public double getResultAmount() { return resultAmount; }
    public Timestamp getTimestamp() { return timestamp; }
}
