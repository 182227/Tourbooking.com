package com.tourbooking.controller;

import com.tourbooking.model.Departure;
import com.tourbooking.model.DepartureForm;
import com.tourbooking.service.AdminDepartureService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminDepartureController {

    private final AdminDepartureService departureService;

    public AdminDepartureController(AdminDepartureService departureService) {
        this.departureService = departureService;
    }

    @GetMapping("/tours/{tourId}/departures")
    public String list(@PathVariable Integer tourId, Model model) {
        model.addAttribute("tour", departureService.getTour(tourId));
        model.addAttribute("form", new DepartureForm());
        return "admin-departures";
    }

    @PostMapping("/tours/{tourId}/departures")
    public String create(@PathVariable Integer tourId,
                         @Valid @ModelAttribute("form") DepartureForm form,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("tour", departureService.getTour(tourId));
            return "admin-departures";
        }
        departureService.create(tourId, form);
        redirect.addFlashAttribute("success", "Departure added");
        return "redirect:/admin/tours/" + tourId + "/departures";
    }

    @GetMapping("/departures/{id}/edit")
    public String editForm(@PathVariable Integer id, Model model) {
        Departure departure = departureService.getDeparture(id);
        model.addAttribute("departure", departure);
        model.addAttribute("form", departureService.toForm(departure));
        return "admin-departure-edit";
    }

    @PostMapping("/departures/{id}")
    public String update(@PathVariable Integer id,
                         @Valid @ModelAttribute("form") DepartureForm form,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        Departure departure = departureService.getDeparture(id);
        if (!result.hasErrors()) {
            try {
                departureService.update(id, form);
                redirect.addFlashAttribute("success", "Departure updated");
                return "redirect:/admin/tours/" + departure.getTour().getId() + "/departures";
            } catch (IllegalArgumentException e) {
                result.rejectValue("totalSeats", "capacity", e.getMessage());
            }
        }
        model.addAttribute("departure", departure);
        return "admin-departure-edit";
    }

    @PostMapping("/departures/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirect) {
        Integer tourId = departureService.getDeparture(id).getTour().getId();
        try {
            departureService.delete(id);
            redirect.addFlashAttribute("success", "Departure deleted");
        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/tours/" + tourId + "/departures";
    }
}
