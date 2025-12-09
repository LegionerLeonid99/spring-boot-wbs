package org.example.team6wbs.hospitals.controller;

import org.example.team6wbs.hospitals.dto.HospitalRequest;
import org.example.team6wbs.hospitals.service.HospitalService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * View controller for rendering the Hospital Admin management page.
 */
@Controller
@RequestMapping("/admin/hospitals")
public class HospitalViewController {

    private final HospitalService hospitalService;

    /**
     * Constructor for HospitalViewController.
     *
     * @param hospitalService The service used for hospital operations.
     */
    public HospitalViewController(HospitalService hospitalService) {
        this.hospitalService = hospitalService;
    }

    /**
     * Displays the hospital administration page with a list of all hospitals.
     *
     * @param model The model to pass data to the view.
     * @return The name of the Thymeleaf template to render.
     */
    @GetMapping
    public String showHospitalAdminPage(Model model) {
        model.addAttribute("hospitals", hospitalService.getAllHospitals());
        return "admin/hospitals/hospitalAdmin";
    }

    /**
     * Adds a new hospital to the system.
     *
     * @param name The name of the hospital.
     * @param location The location of the hospital.
     * @param contactInfo The contact information of the hospital.
     * @param redirectAttributes Attributes for flash messages.
     * @return Redirect to the hospital admin page.
     */
    @PostMapping("/add")
    public String addHospital(@RequestParam String name,
                              @RequestParam String location,
                              @RequestParam String contactInfo,
                              RedirectAttributes redirectAttributes) {
        try {
            hospitalService.createHospital(new HospitalRequest(name, location, contactInfo));
            redirectAttributes.addFlashAttribute("successMessage", "Hospital added successfully!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/hospitals";
    }

    /**
     * Updates an existing hospital.
     *
     * @param id The ID of the hospital to update.
     * @param name The new name of the hospital.
     * @param location The new location of the hospital.
     * @param contactInfo The new contact information of the hospital.
     * @param redirectAttributes Attributes for flash messages.
     * @return Redirect to the hospital admin page.
     */
    @PostMapping("/edit/{id}")
    public String updateHospital(@PathVariable Long id,
                                 @RequestParam String name,
                                 @RequestParam String location,
                                 @RequestParam String contactInfo,
                                 RedirectAttributes redirectAttributes) {
        try {
            hospitalService.updateHospital(id, new HospitalRequest(name, location, contactInfo));
            redirectAttributes.addFlashAttribute("successMessage", "Hospital updated successfully!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/hospitals";
    }

    /**
     * Deactivates a hospital.
     *
     * @param id The ID of the hospital to deactivate.
     * @param redirectAttributes Attributes for flash messages.
     * @return Redirect to the hospital admin page.
     */
    @PostMapping("/deactivate/{id}")
    public String deactivateHospital(@PathVariable Long id,
                                     RedirectAttributes redirectAttributes) {
        try {
            hospitalService.deactivateHospital(id);
            redirectAttributes.addFlashAttribute("successMessage", "Hospital deactivated successfully!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/hospitals";
    }
}

