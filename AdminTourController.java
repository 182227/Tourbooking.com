package com.tourbooking.controller;

import com.tourbooking.model.Tour;
import com.tourbooking.model.TourForm;
import com.tourbooking.service.AdminTourService;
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
@RequestMapping("/admin/tours")
public class AdminTourController {

    private final AdminTourService adminTourService;

    public AdminTourController(AdminTourService adminTourService) {
        this.adminTourService = adminTourService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("tours", adminTourService.getAllTours());
        return "admin-tours";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("form", new TourForm());
        prepareForm(model, "Add tour", "/admin/tours", null);
        return "admin-tour-form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") TourForm form,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                Tour tour = adminTourService.create(form);
                redirect.addFlashAttribute("success",
                        "Tour added. Now add its itinerary and inclusions, then add departure dates.");
                return "redirect:/admin/tours/" + tour.getId() + "/content";
            } catch (IllegalArgumentException e) {
                result.rejectValue("imageFile", "upload", e.getMessage());
            }
        }
        prepareForm(model, "Add tour", "/admin/tours", null);
        return "admin-tour-form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Integer id, Model model) {
        model.addAttribute("form", adminTourService.toForm(adminTourService.getTour(id)));
        prepareForm(model, "Edit tour", "/admin/tours/" + id, id);
        return "admin-tour-form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Integer id,
                         @Valid @ModelAttribute("form") TourForm form,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                adminTourService.update(id, form);
                redirect.addFlashAttribute("success", "Tour updated");
                return "redirect:/admin/tours";
            } catch (IllegalArgumentException e) {
                result.rejectValue("imageFile", "upload", e.getMessage());
            }
        }
        prepareForm(model, "Edit tour", "/admin/tours/" + id, id);
        return "admin-tour-form";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirect) {
        try {
            adminTourService.delete(id);
            redirect.addFlashAttribute("success", "Tour deleted");
        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/tours";
    }

    private void prepareForm(Model model, String pageTitle, String formAction, Integer tourId) {
        model.addAttribute("pageTitle", pageTitle);
        model.addAttribute("formAction", formAction);
        model.addAttribute("tourId", tourId);
        model.addAttribute("destinations", adminTourService.getDestinations());
    }
}