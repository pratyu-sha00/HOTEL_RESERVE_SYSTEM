package com.example.hotel.service;

import java.math.BigDecimal;

public record Invoice(
        long nights,
        BigDecimal roomCharges,
        BigDecimal serviceCharges,
        BigDecimal taxableAmount,
        BigDecimal taxRate,
        BigDecimal taxAmount,
        BigDecimal total) {
}
