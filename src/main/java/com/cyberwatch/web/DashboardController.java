package com.cyberwatch.web;

import com.cyberwatch.model.Incident;
import com.cyberwatch.model.Severity;
import com.cyberwatch.model.Status;
import com.cyberwatch.service.IncidentService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Interface web (tableau de bord). */
@Controller
public class DashboardController {

    private final IncidentService service;

    public DashboardController(IncidentService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String dashboard(@RequestParam(required = false) Severity severity, Model model) {
        if (!model.containsAttribute("newIncident")) {
            model.addAttribute("newIncident", new Incident());
        }
        fillDashboard(model, severity);
        return "index";
    }

    @PostMapping("/incidents")
    public String create(@Valid @ModelAttribute("newIncident") Incident incident,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirect) {
        if (result.hasErrors()) {
            fillDashboard(model, null);
            return "index";
        }
        service.create(incident);
        redirect.addFlashAttribute("message", "Incident « " + incident.getTitle() + " » déclaré.");
        return "redirect:/";
    }

    @PostMapping("/incidents/{id}/status")
    public String updateStatus(@PathVariable Long id, @RequestParam Status status, RedirectAttributes redirect) {
        service.updateStatus(id, status);
        redirect.addFlashAttribute("message", "Statut mis à jour : " + status.getLabel());
        return "redirect:/";
    }

    @PostMapping("/incidents/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        service.delete(id);
        redirect.addFlashAttribute("message", "Incident supprimé.");
        return "redirect:/";
    }

    private void fillDashboard(Model model, Severity selected) {
        model.addAttribute("incidents", service.findAll(selected));
        model.addAttribute("selected", selected);
        model.addAttribute("stats", service.countBySeverity());
        model.addAttribute("total", service.countBySeverity().values().stream().mapToLong(Long::longValue).sum());
        model.addAttribute("activeCount", service.countActive());
        model.addAttribute("criticalActive", service.countActiveCritical());
        model.addAttribute("riskScore", service.riskScore());
        model.addAttribute("severities", Severity.values());
        model.addAttribute("statuses", Status.values());
    }
}
