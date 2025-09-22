package com.lakshman.salary_tracker.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

@Service
public class CurrencyConversionService {
    
    // Mock exchange rates - In production, this would fetch from a real API
    private static final Map<String, BigDecimal> EXCHANGE_RATES = new HashMap<>();
    
    static {
        // Base currency is USD
        EXCHANGE_RATES.put("USD", BigDecimal.ONE);
        EXCHANGE_RATES.put("EUR", new BigDecimal("0.85"));
        EXCHANGE_RATES.put("GBP", new BigDecimal("0.73"));
        EXCHANGE_RATES.put("INR", new BigDecimal("83.0"));
        EXCHANGE_RATES.put("AED", new BigDecimal("3.67"));
        EXCHANGE_RATES.put("CAD", new BigDecimal("1.35"));
        EXCHANGE_RATES.put("AUD", new BigDecimal("1.50"));
        EXCHANGE_RATES.put("JPY", new BigDecimal("150.0"));
        EXCHANGE_RATES.put("SGD", new BigDecimal("1.35"));
        EXCHANGE_RATES.put("CHF", new BigDecimal("0.88"));
    }
    
    /**
     * Convert amount from source currency to target currency
     */
    public BigDecimal convertCurrency(BigDecimal amount, String fromCurrency, String toCurrency) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        
        if (fromCurrency.equals(toCurrency)) {
            return amount;
        }
        
        BigDecimal fromRate = EXCHANGE_RATES.get(fromCurrency.toUpperCase());
        BigDecimal toRate = EXCHANGE_RATES.get(toCurrency.toUpperCase());
        
        if (fromRate == null || toRate == null) {
            throw new IllegalArgumentException("Unsupported currency: " + fromCurrency + " or " + toCurrency);
        }
        
        // Convert to USD first, then to target currency
        BigDecimal usdAmount = amount.divide(fromRate, 6, RoundingMode.HALF_UP);
        return usdAmount.multiply(toRate).setScale(2, RoundingMode.HALF_UP);
    }
    
    /**
     * Get exchange rate between two currencies
     */
    public BigDecimal getExchangeRate(String fromCurrency, String toCurrency) {
        if (fromCurrency.equals(toCurrency)) {
            return BigDecimal.ONE;
        }
        
        BigDecimal fromRate = EXCHANGE_RATES.get(fromCurrency.toUpperCase());
        BigDecimal toRate = EXCHANGE_RATES.get(toCurrency.toUpperCase());
        
        if (fromRate == null || toRate == null) {
            throw new IllegalArgumentException("Unsupported currency: " + fromCurrency + " or " + toCurrency);
        }
        
        return toRate.divide(fromRate, 6, RoundingMode.HALF_UP);
    }
    
    /**
     * Check if currency is supported
     */
    public boolean isCurrencySupported(String currency) {
        return EXCHANGE_RATES.containsKey(currency.toUpperCase());
    }
    
    /**
     * Get all supported currencies
     */
    public Map<String, BigDecimal> getAllExchangeRates() {
        return new HashMap<>(EXCHANGE_RATES);
    }
}
