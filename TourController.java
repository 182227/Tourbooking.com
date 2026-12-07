package com.tourbooking.controller;

import com.tourbooking.model.Tour;
import com.tourbooking.service.TourService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
public class TourController {

    private final TourService tourService;

    public TourController(TourService tourService) {
        this.tourService = tourService;
    }

    @GetMapping("/")
    public String home(Model model) {
        List<Tour> tours = tourService.getActiveTours();
        int departureCount = tours.stream().mapToInt(t -> t.getDepartures().size()).sum();
        Tour heroTour = tours.stream().filter(t -> t.getImageUrl() != null).findFirst().orElse(null);

        model.addAttribute("featured", tours.stream().limit(3).toList());
        model.addAttribute("tourCount", tours.size());
        model.addAttribute("destinationCount", tourService.getDestinations().size());
        model.addAttribute("departureCount", departureCount);
        model.addAttribute("heroTour", heroTour);
        return "home";
    }

    @GetMapping("/tours")
    public String listTours(
            @RequestParam(required = false) Integer destinationId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) BigDecimal maxPrice,
            Model model) {

        model.addAttribute("tours", tourService.searchTours(destinationId, date, maxPrice));
        model.addAttribute("destinations", tourService.getDestinations());
        model.addAttribute("destinationId", destinationId);
        model.addAttribute("date", date);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("filtered", destinationId != null || date != null || maxPrice != null);
        return "tours";
    }

    @GetMapping("/tours/{id}")
    public String tourDetail(@PathVariable Integer id, Model model) {
        model.addAttribute("tour", tourService.getActiveTour(id));
        return "tour-detail";
    }
}
