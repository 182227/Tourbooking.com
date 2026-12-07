package com.tourbooking.controller;

import com.tourbooking.service.AdminBookingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminBookingController {

    private final AdminBookingService adminBookingService;

    public AdminBookingController(AdminBookingService adminBookingService) {
        this.adminBookingService = adminBookingService;
    }

    @GetMapping("/admin/bookings")
    public String list(@RequestParam(required = false) String status, Model model) {
        String filter = (status != null && AdminBookingService.STATUSES.contains(status)) ? status : null;
        model.addAttribute("bookings", adminBookingService.getBookings(filter));
        model.addAttribute("status", filter);
        return "admin-bookings";
    }

    @PostMapping("/admin/bookings/{id}/status")
    public String changeStatus(@PathVariable Integer id,
                               @RequestParam String status,
                               RedirectAttributes redirect) {
        try {
            adminBookingService.changeStatus(id, status);
            redirect.addFlashAttribute("success", "Booking " + status.toLowerCase());
        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/bookings";
    }
}
