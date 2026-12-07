package com.cyberwatch.config;

import com.cyberwatch.service.IncidentService;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Configuration;

/**
 * Métriques métier exposées à Prometheus (/actuator/prometheus) et affichées dans Grafana.
 * Les valeurs sont recalculées à chaque collecte de Prometheus.
 */
@Configuration
public class IncidentMetrics {

    public IncidentMetrics(MeterRegistry registry, IncidentService service) {
        Gauge.builder("cyberwatch.incidents.active", service, IncidentService::countActive)
                .description("Nombre d'incidents non résolus")
                .register(registry);

        Gauge.builder("cyberwatch.incidents.active.critical", service, IncidentService::countActiveCritical)
                .description("Nombre d'incidents critiques non résolus")
                .register(registry);

        Gauge.builder("cyberwatch.risk.score", service, IncidentService::riskScore)
                .description("Score de risque global (somme des poids des incidents non résolus)")
                .register(registry);
    }
}
