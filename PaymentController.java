package com.tourbooking.controller;

import com.tourbooking.model.Booking;
import com.tourbooking.model.Payment;
import com.tourbooking.service.BookingService;
import com.tourbooking.service.PaymentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

@Controller
public class PaymentController {

    private final BookingService bookingService;
    private final PaymentService paymentService;

    public PaymentController(BookingService bookingService, PaymentService paymentService) {
        this.bookingService = bookingService;
        this.paymentService = paymentService;
    }

    @GetMapping("/bookings/{ref}/pay")
    public String payForm(@PathVariable String ref, Principal principal, Model model) {
        Booking booking = bookingService.getMyBooking(ref, principal.getName());
        if ("CONFIRMED".equals(booking.getStatus())) {
            return "redirect:/bookings/" + ref;
        }
        model.addAttribute("booking", booking);
        return "payment";
    }

    @PostMapping("/bookings/{ref}/pay")
    public String pay(@PathVariable String ref,
                      @RequestParam(required = false) String method,
                      @RequestParam(defaultValue = "success") String outcome,
                      Principal principal,
                      Model model) {
        try {
            Payment payment = paymentService.pay(ref, principal.getName(), method, "fail".equals(outcome));
            if ("PAID".equals(payment.getStatus())) {
                return "redirect:/bookings/" + ref;
            }
            model.addAttribute("error",
                    "Payment failed. Your seats are still held, so you can try again before the time runs out.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
        }
        model.addAttribute("booking", bookingService.getMyBooking(ref, principal.getName()));
        return "payment";
    }
}
