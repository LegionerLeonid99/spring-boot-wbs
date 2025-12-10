package org.example.team6wbs.hospitals.controller;

import jakarta.servlet.http.HttpSession;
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
     * Checks if the current user has ADMIN role.
     *
     * @param session The HTTP session.
     * @return true if user is admin, false otherwise.
     */
    private boolean isAdmin(HttpSession session) {
        String userRole = (String) session.getAttribute("userRole");
        return "ADMIN".equals(userRole);
    }

    /**
     * Checks if the user is logged in.
     *
     * @param session The HTTP session.
     * @return true if user is logged in, false otherwise.
     */
    private boolean isLoggedIn(HttpSession session) {
        return session.getAttribute("loggedInUser") != null;
    }

    /**
     * Displays the hospital administration page with a list of all hospitals.
     *
     * @param session The HTTP session.
     * @param model The model to pass data to the view.
     * @return The name of the Thymeleaf template to render.
     */
    @GetMapping
    public String showHospitalAdminPage(HttpSession session, Model model) {
        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }
        if (!isAdmin(session)) {
            return "redirect:/staffDashboard";
        }
        model.addAttribute("hospitals", hospitalService.getAllHospitals());
        return "admin/hospitals/hospitalAdmin";
    }

    /**
     * Adds a new hospital to the system.
     *
     * @param session The HTTP session.
     * @param name The name of the hospital.
     * @param location The location of the hospital.
     * @param contactInfo The contact information of the hospital.
     * @param redirectAttributes Attributes for flash messages.
     * @return Redirect to the hospital admin page.
     */
    @PostMapping("/add")
    public String addHospital(HttpSession session,
                              @RequestParam String name,
                              @RequestParam String location,
                              @RequestParam String contactInfo,
                              RedirectAttributes redirectAttributes) {
        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }
        if (!isAdmin(session)) {
            return "redirect:/staffDashboard";
        }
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
     * @param session The HTTP session.
     * @param id The ID of the hospital to update.
     * @param name The new name of the hospital.
     * @param location The new location of the hospital.
     * @param contactInfo The new contact information of the hospital.
     * @param redirectAttributes Attributes for flash messages.
     * @return Redirect to the hospital admin page.
     */
    @PostMapping("/edit/{id}")
    public String updateHospital(HttpSession session,
                                 @PathVariable Long id,
                                 @RequestParam String name,
                                 @RequestParam String location,
                                 @RequestParam String contactInfo,
                                 RedirectAttributes redirectAttributes) {
        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }
        if (!isAdmin(session)) {
            return "redirect:/staffDashboard";
        }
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
     * @param session The HTTP session.
     * @param id The ID of the hospital to deactivate.
     * @param redirectAttributes Attributes for flash messages.
     * @return Redirect to the hospital admin page.
     */
    @PostMapping("/deactivate/{id}")
    public String deactivateHospital(HttpSession session,
                                     @PathVariable Long id,
                                     RedirectAttributes redirectAttributes) {
        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }
        if (!isAdmin(session)) {
            return "redirect:/staffDashboard";
        }
        try {
            hospitalService.deactivateHospital(id);
            redirectAttributes.addFlashAttribute("successMessage", "Hospital deactivated successfully!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/hospitals";
    }
}

