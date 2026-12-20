package com.example.hotel.controller;

import com.example.hotel.model.Guest;
import com.example.hotel.service.GuestService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class GuestController {

    private final GuestService guestService;

    public GuestController(GuestService guestService) {
        this.guestService = guestService;
    }

    @GetMapping("/guests")
    public String guests(Model model) {
        model.addAttribute("guests", guestService.findAll());
        model.addAttribute("guestForm", new Guest());
        return "guests";
    }

    @PostMapping("/guests")
    public String register(
            @Valid @ModelAttribute("guestForm") Guest guest,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("guests", guestService.findAll());
            return "guests";
        }

        guestService.register(guest);
        redirectAttributes.addFlashAttribute("successMessage", "Guest registered successfully.");
        return "redirect:/guests";
    }
}
