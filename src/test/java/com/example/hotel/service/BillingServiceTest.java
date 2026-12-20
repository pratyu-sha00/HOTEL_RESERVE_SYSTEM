package com.example.hotel.service;

import com.example.hotel.model.AdditionalService;
import com.example.hotel.model.Guest;
import com.example.hotel.model.Booking;
import com.example.hotel.model.ServiceType;
import com.example.hotel.model.StandardRoom;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BillingServiceTest {

    private final BillingService billingService = new BillingService();

    @Test
    void invoiceIncludesRoomServicesAndTenPercentTax() {
        Guest guest = new Guest("Asha Patel", "555-0101", "asha@example.com");
        StandardRoom room = new StandardRoom("101", new BigDecimal("150.00"));
        Booking booking = new Booking(
                guest, room, LocalDate.of(2026, 12, 21), LocalDate.of(2026, 12, 23));
        booking.addAdditionalService(new AdditionalService(
                ServiceType.FOOD, new BigDecimal("25.00"), 2));
        booking.addAdditionalService(new AdditionalService(
                ServiceType.LAUNDRY, new BigDecimal("10.00"), 1));

        Invoice invoice = billingService.generateInvoice(booking);

        assertEquals(2, invoice.nights());
        assertEquals(new BigDecimal("300.00"), invoice.roomCharges());
        assertEquals(new BigDecimal("60.00"), invoice.serviceCharges());
        assertEquals(new BigDecimal("36.00"), invoice.taxAmount());
        assertEquals(new BigDecimal("396.00"), invoice.total());
    }
}
