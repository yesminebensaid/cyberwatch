package com.cyberwatch.web;

import com.cyberwatch.model.Incident;
import com.cyberwatch.model.Severity;
import com.cyberwatch.model.Status;
import com.cyberwatch.service.IncidentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** API REST de CyberWatch : /api/incidents et /api/stats. */
@RestController
@RequestMapping("/api")
public class IncidentApiController {

    private final IncidentService service;

    public IncidentApiController(IncidentService service) {
        this.service = service;
    }

    @GetMapping("/incidents")
    public List<Incident> list(@RequestParam(required = false) Severity severity) {
        return service.findAll(severity);
    }

    @GetMapping("/incidents/{id}")
    public Incident get(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping("/incidents")
    @ResponseStatus(HttpStatus.CREATED)
    public Incident create(@Valid @RequestBody Incident incident) {
        return service.create(incident);
    }

    @PatchMapping("/incidents/{id}/status")
    public Incident updateStatus(@PathVariable Long id, @RequestParam Status status) {
        return service.updateStatus(id, status);
    }

    @DeleteMapping("/incidents/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @GetMapping("/stats")
    public Map<String, Object> stats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("bySeverity", service.countBySeverity());
        stats.put("active", service.countActive());
        stats.put("activeCritical", service.countActiveCritical());
        stats.put("riskScore", service.riskScore());
        return stats;
    }
}
