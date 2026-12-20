package com.example.hotel.controller;

import com.example.hotel.model.Booking;
import com.example.hotel.model.RoomStatus;
import com.example.hotel.model.ServiceType;
import com.example.hotel.service.BillingService;
import com.example.hotel.service.BookingService;
import com.example.hotel.service.GuestService;
import com.example.hotel.service.Invoice;
import com.example.hotel.service.RoomService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
public class BookingController {

    private final BookingService bookingService;
    private final GuestService guestService;
    private final RoomService roomService;
    private final BillingService billingService;

    public BookingController(
            BookingService bookingService,
            GuestService guestService,
            RoomService roomService,
            BillingService billingService) {
        this.bookingService = bookingService;
        this.guestService = guestService;
        this.roomService = roomService;
        this.billingService = billingService;
    }

    @GetMapping("/bookings")
    public String bookings(Model model) {
        model.addAttribute("bookings", bookingService.findAll());
        return "bookings";
    }

    @GetMapping("/bookings/new")
    public String newBooking(@ModelAttribute("bookingForm") BookingForm form, Model model) {
        populateBookingForm(model);
        return "booking-form";
    }

    @PostMapping("/bookings")
    public String createBooking(
            @ModelAttribute("bookingForm") BookingForm form,
            RedirectAttributes redirectAttributes) {
        Booking booking = bookingService.createBooking(
                form.getGuestId(), form.getRoomId(), form.getCheckInDate(), form.getCheckOutDate());
        redirectAttributes.addFlashAttribute(
                "successMessage", "Reservation #" + booking.getId() + " has been created.");
        return "redirect:/bookings";
    }

    @PostMapping("/bookings/{id}/check-in")
    public String checkIn(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        bookingService.checkIn(id);
        redirectAttributes.addFlashAttribute("successMessage", "Guest checked in successfully.");
        return "redirect:/bookings";
    }

    @PostMapping("/bookings/{id}/check-out")
    public String checkOut(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        bookingService.checkOut(id);
        redirectAttributes.addFlashAttribute("successMessage", "Guest checked out successfully.");
        return "redirect:/bookings";
    }

    @GetMapping("/bookings/{id}/invoice")
    public String invoice(@PathVariable Long id, Model model) {
        Booking booking = bookingService.findById(id);
        Invoice invoice = billingService.generateInvoice(booking);
        model.addAttribute("booking", booking);
        model.addAttribute("invoice", invoice);
        model.addAttribute("serviceTypes", ServiceType.values());
        return "invoice";
    }

    @PostMapping("/bookings/{id}/services")
    public String addService(
            @PathVariable Long id,
            @RequestParam ServiceType serviceType,
            @RequestParam BigDecimal unitPrice,
            @RequestParam int quantity,
            RedirectAttributes redirectAttributes) {
        bookingService.addService(id, serviceType, unitPrice, quantity);
        redirectAttributes.addFlashAttribute("successMessage", "Additional service added to invoice.");
        return "redirect:/bookings/" + id + "/invoice";
    }

    private void populateBookingForm(Model model) {
        model.addAttribute("guests", guestService.findAll());
        model.addAttribute("rooms", roomService.findAll().stream()
                .filter(room -> room.getStatus() != RoomStatus.MAINTENANCE)
                .toList());
    }
}
