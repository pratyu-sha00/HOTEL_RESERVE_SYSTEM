package com.example.hotel.controller;

import com.example.hotel.model.Room;
import com.example.hotel.model.RoomStatus;
import com.example.hotel.model.RoomType;
import com.example.hotel.service.RoomService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @GetMapping("/rooms")
    public String rooms(Model model) {
        model.addAttribute("rooms", roomService.findAll());
        model.addAttribute("roomForm", new RoomForm());
        model.addAttribute("roomTypes", RoomType.values());
        return "rooms";
    }

    @PostMapping("/rooms")
    public String addRoom(
            @Valid @ModelAttribute("roomForm") RoomForm roomForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("rooms", roomService.findAll());
            model.addAttribute("roomTypes", RoomType.values());
            return "rooms";
        }

        Room room = roomService.addRoom(
                roomForm.getRoomNumber(), roomForm.getRoomType(), roomForm.getPricePerNight());
        redirectAttributes.addFlashAttribute(
                "successMessage", "Room " + room.getRoomNumber() + " has been added.");
        return "redirect:/rooms";
    }
}
