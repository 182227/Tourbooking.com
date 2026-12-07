package com.tourbooking.controller;

import com.tourbooking.service.AdminTourContentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminTourContentController {

    private final AdminTourContentService contentService;

    public AdminTourContentController(AdminTourContentService contentService) {
        this.contentService = contentService;
    }

    @GetMapping("/admin/tours/{tourId}/content")
    public String page(@PathVariable Integer tourId, Model model) {
        model.addAttribute("tour", contentService.getTour(tourId));
        return "admin-tour-content";
    }

    // ---------- itinerary ----------

    @PostMapping("/admin/tours/{tourId}/itinerary")
    public String addDay(@PathVariable Integer tourId,
                         @RequestParam(required = false) Integer dayNo,
                         @RequestParam(required = false) String title,
                         @RequestParam(required = false) String details,
                         RedirectAttributes redirect) {
        try {
            contentService.addDay(tourId, dayNo, title, details);
            redirect.addFlashAttribute("success", "Day added");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return back(tourId);
    }

    @PostMapping("/admin/itinerary/{id}")
    public String updateDay(@PathVariable Integer id,
                            @RequestParam(required = false) Integer dayNo,
                            @RequestParam(required = false) String title,
                            @RequestParam(required = false) String details,
                            RedirectAttributes redirect) {
        Integer tourId = contentService.getDay(id).getTour().getId();
        try {
            contentService.updateDay(id, dayNo, title, details);
            redirect.addFlashAttribute("success", "Day updated");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return back(tourId);
    }

    @PostMapping("/admin/itinerary/{id}/delete")
    public String deleteDay(@PathVariable Integer id, RedirectAttributes redirect) {
        Integer tourId = contentService.getDay(id).getTour().getId();
        contentService.deleteDay(id);
        redirect.addFlashAttribute("success", "Day deleted");
        return back(tourId);
    }

    // ---------- inclusions ----------

    @PostMapping("/admin/tours/{tourId}/inclusions")
    public String addInclusion(@PathVariable Integer tourId,
                               @RequestParam(required = false) String item,
                               @RequestParam(defaultValue = "false") boolean included,
                               RedirectAttributes redirect) {
        try {
            contentService.addInclusion(tourId, item, included);
            redirect.addFlashAttribute("success", "Inclusion added");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return back(tourId);
    }

    @PostMapping("/admin/inclusions/{id}")
    public String updateInclusion(@PathVariable Integer id,
                                  @RequestParam(required = false) String item,
                                  @RequestParam(defaultValue = "false") boolean included,
                                  RedirectAttributes redirect) {
        Integer tourId = contentService.getInclusion(id).getTour().getId();
        try {
            contentService.updateInclusion(id, item, included);
            redirect.addFlashAttribute("success", "Inclusion updated");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return back(tourId);
    }

    @PostMapping("/admin/inclusions/{id}/delete")
    public String deleteInclusion(@PathVariable Integer id, RedirectAttributes redirect) {
        Integer tourId = contentService.getInclusion(id).getTour().getId();
        contentService.deleteInclusion(id);
        redirect.addFlashAttribute("success", "Inclusion deleted");
        return back(tourId);
    }

    private String back(Integer tourId) {
        return "redirect:/admin/tours/" + tourId + "/content";
    }
}
