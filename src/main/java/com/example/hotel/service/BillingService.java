package com.example.hotel.service;

import com.example.hotel.model.AdditionalService;
import com.example.hotel.model.Booking;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;

@Service
public class BillingService {

    private static final BigDecimal TAX_RATE = new BigDecimal("0.10");

    @Transactional(readOnly = true)
    public Invoice generateInvoice(Booking booking) {
        long nights = ChronoUnit.DAYS.between(booking.getCheckInDate(), booking.getCheckOutDate());
        BigDecimal roomCharges = booking.getRoom().getPricePerNight()
                .multiply(BigDecimal.valueOf(nights));
        BigDecimal serviceCharges = booking.getAdditionalServices().stream()
                .map(AdditionalService::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal taxableAmount = roomCharges.add(serviceCharges);
        BigDecimal taxAmount = taxableAmount.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);

        return new Invoice(
                nights,
                roomCharges,
                serviceCharges,
                taxableAmount,
                TAX_RATE,
                taxAmount,
                taxableAmount.add(taxAmount));
    }
}
