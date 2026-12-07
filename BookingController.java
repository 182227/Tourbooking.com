package com.tourbooking.controller;

import com.tourbooking.model.Booking;
import com.tourbooking.service.BookingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

@Controller
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/bookings/new")
    public String bookingForm(@RequestParam Integer departureId, Model model) {
        model.addAttribute("departure", bookingService.getBookableDeparture(departureId));
        model.addAttribute("numSeats", 1);
        return "booking-form";
    }

    @PostMapping("/bookings")
    public String createBooking(@RequestParam Integer departureId,
                                @RequestParam Integer numSeats,
                                Principal principal,
                                Model model) {
        try {
            Booking booking = bookingService.createBooking(principal.getName(), departureId, numSeats);
            return "redirect:/bookings/" + booking.getBookingRef() + "/pay";
        } catch (IllegalArgumentException e) {
            model.addAttribute("departure", bookingService.getBookableDeparture(departureId));
            model.addAttribute("numSeats", numSeats);
            model.addAttribute("error", e.getMessage());
            return "booking-form";
        }
    }

    @GetMapping("/bookings/{ref}")
    public String confirmation(@PathVariable String ref, Principal principal, Model model) {
        model.addAttribute("booking", bookingService.getMyBooking(ref, principal.getName()));
        return "booking-confirmation";
    }
}
