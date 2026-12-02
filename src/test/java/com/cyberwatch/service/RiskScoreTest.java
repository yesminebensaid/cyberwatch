package com.cyberwatch.service;

import com.cyberwatch.model.Incident;
import com.cyberwatch.model.Severity;
import com.cyberwatch.model.Status;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RiskScoreTest {

    @Test
    void resolvedIncidentsDoNotCount() {
        List<Incident> incidents = List.of(
                new Incident("a", null, "x", Severity.CRITICAL, Status.OPEN),        // 10
                new Incident("b", null, "x", Severity.HIGH, Status.IN_PROGRESS),     // 5
                new Incident("c", null, "x", Severity.LOW, Status.OPEN),             // 1
                new Incident("d", null, "x", Severity.CRITICAL, Status.RESOLVED)     // 0
        );
        assertEquals(16, IncidentService.riskScore(incidents));
    }

    @Test
    void emptyListGivesZero() {
        assertEquals(0, IncidentService.riskScore(List.of()));
    }
}
