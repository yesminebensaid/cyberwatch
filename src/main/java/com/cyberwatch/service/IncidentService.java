package com.cyberwatch.service;

import com.cyberwatch.model.Incident;
import com.cyberwatch.model.Severity;
import com.cyberwatch.model.Status;
import com.cyberwatch.repository.IncidentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class IncidentService {

    private final IncidentRepository repository;

    public IncidentService(IncidentRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Incident> findAll(Severity severity) {
        if (severity == null) {
            return repository.findAllByOrderByCreatedAtDesc();
        }
        return repository.findBySeverityOrderByCreatedAtDesc(severity);
    }

    @Transactional(readOnly = true)
    public Incident findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new IncidentNotFoundException(id));
    }

    /**
     * Crée un incident. L'identifiant, la date et le statut sont toujours fixés côté serveur :
     * un client ne peut pas les imposer (protection contre le "mass assignment").
     */
    @Transactional
    public Incident create(Incident incident) {
        incident.setId(null);
        incident.setCreatedAt(null);
        incident.setStatus(Status.OPEN);
        return repository.save(incident);
    }

    @Transactional
    public Incident updateStatus(Long id, Status status) {
        Incident incident = findById(id);
        incident.setStatus(status);
        return incident;
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(findById(id));
    }

    /** Nombre d'incidents par sévérité (toutes les sévérités sont présentes, même à 0). */
    @Transactional(readOnly = true)
    public Map<Severity, Long> countBySeverity() {
        Map<Severity, Long> stats = new EnumMap<>(Severity.class);
        for (Severity s : Severity.values()) {
            stats.put(s, 0L);
        }
        for (Incident i : repository.findAll()) {
            stats.merge(i.getSeverity(), 1L, Long::sum);
        }
        return stats;
    }

    @Transactional(readOnly = true)
    public long countActive() {
        return repository.findAll().stream().filter(IncidentService::isActive).count();
    }

    @Transactional(readOnly = true)
    public long countActiveCritical() {
        return repository.findAll().stream()
                .filter(IncidentService::isActive)
                .filter(i -> i.getSeverity() == Severity.CRITICAL)
                .count();
    }

    /** Score de risque = somme des poids des incidents non résolus. */
    @Transactional(readOnly = true)
    public int riskScore() {
        return riskScore(repository.findAll());
    }

    public static int riskScore(List<Incident> incidents) {
        return incidents.stream()
                .filter(IncidentService::isActive)
                .mapToInt(i -> i.getSeverity().getWeight())
                .sum();
    }

    private static boolean isActive(Incident incident) {
        return incident.getStatus() != Status.RESOLVED;
    }
}
