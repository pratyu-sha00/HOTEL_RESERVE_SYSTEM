package com.example.hotel.controller;

import com.example.hotel.model.RoomStatus;
import com.example.hotel.repository.BookingRepository;
import com.example.hotel.repository.RoomRepository;
import com.example.hotel.service.BookingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;
    private final BookingService bookingService;

    public DashboardController(
            RoomRepository roomRepository,
            BookingRepository bookingRepository,
            BookingService bookingService) {
        this.roomRepository = roomRepository;
        this.bookingRepository = bookingRepository;
        this.bookingService = bookingService;
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("totalRooms", roomRepository.count());
        model.addAttribute("availableRooms", roomRepository.countByStatus(RoomStatus.AVAILABLE));
        model.addAttribute("occupiedRooms", roomRepository.countByStatus(RoomStatus.OCCUPIED));
        model.addAttribute("totalBookings", bookingRepository.count());
        model.addAttribute("recentBookings", bookingService.findAll().stream().limit(5).toList());
        return "dashboard";
    }
}
