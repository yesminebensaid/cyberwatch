package com.cyberwatch.repository;

import com.cyberwatch.model.Incident;
import com.cyberwatch.model.Severity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IncidentRepository extends JpaRepository<Incident, Long> {

    List<Incident> findAllByOrderByCreatedAtDesc();

    List<Incident> findBySeverityOrderByCreatedAtDesc(Severity severity);
}
