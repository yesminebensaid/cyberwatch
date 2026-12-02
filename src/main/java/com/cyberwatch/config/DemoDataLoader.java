package com.cyberwatch.config;

import com.cyberwatch.model.Incident;
import com.cyberwatch.model.Severity;
import com.cyberwatch.model.Status;
import com.cyberwatch.repository.IncidentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/** Charge quelques incidents de démonstration au démarrage (base en mémoire). */
@Component
public class DemoDataLoader implements CommandLineRunner {

    private final IncidentRepository repository;

    public DemoDataLoader(IncidentRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        List<Incident> demo = List.of(
                incident("Ransomware détecté sur un poste RH", "Chiffrement de fichiers en cours, poste isolé du réseau.",
                        "PC-RH-014", Severity.CRITICAL, Status.IN_PROGRESS, now.minusHours(2)),
                incident("Brute force SSH", "Plus de 3000 tentatives de connexion depuis une IP étrangère.",
                        "srv-web-01", Severity.HIGH, Status.OPEN, now.minusHours(5)),
                incident("Campagne de phishing", "E-mails imitant le service informatique, 4 clics signalés.",
                        "Messagerie", Severity.HIGH, Status.OPEN, now.minusDays(1)),
                incident("Certificat TLS expiré", "Le certificat de l'intranet expire dans 3 jours.",
                        "intranet.local", Severity.MEDIUM, Status.OPEN, now.minusDays(2)),
                incident("Port 3389 exposé", "Bureau à distance accessible depuis Internet, règle pare-feu corrigée.",
                        "srv-backup", Severity.HIGH, Status.RESOLVED, now.minusDays(3)),
                incident("Mot de passe faible détecté", "Compte de service avec mot de passe par défaut.",
                        "AD", Severity.LOW, Status.OPEN, now.minusDays(4))
        );
        repository.saveAll(demo);
    }

    private static Incident incident(String title, String description, String asset,
                                     Severity severity, Status status, LocalDateTime createdAt) {
        Incident i = new Incident(title, description, asset, severity, status);
        i.setCreatedAt(createdAt);
        return i;
    }
}
