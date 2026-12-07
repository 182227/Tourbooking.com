package com.tourbooking.controller;

import com.tourbooking.service.AdminDestinationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminDestinationController {

    private final AdminDestinationService destinationService;

    public AdminDestinationController(AdminDestinationService destinationService) {
        this.destinationService = destinationService;
    }

    @GetMapping("/admin/destinations")
    public String list(Model model) {
        model.addAttribute("destinations", destinationService.getAll());
        return "admin-destinations";
    }

    @PostMapping("/admin/destinations")
    public String add(@RequestParam(required = false) String name,
                      @RequestParam(required = false) String country,
                      RedirectAttributes redirect) {
        try {
            destinationService.add(name, country);
            redirect.addFlashAttribute("success", "Destination added");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/destinations";
    }

    @PostMapping("/admin/destinations/{id}")
    public String update(@PathVariable Integer id,
                         @RequestParam(required = false) String name,
                         @RequestParam(required = false) String country,
                         RedirectAttributes redirect) {
        try {
            destinationService.update(id, name, country);
            redirect.addFlashAttribute("success", "Destination updated");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/destinations";
    }

    @PostMapping("/admin/destinations/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirect) {
        try {
            destinationService.delete(id);
            redirect.addFlashAttribute("success", "Destination deleted");
        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/destinations";
    }
}
