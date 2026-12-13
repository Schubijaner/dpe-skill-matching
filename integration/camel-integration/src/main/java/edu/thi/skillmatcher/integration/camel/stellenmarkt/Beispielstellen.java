// Verantwortlich: Vanessa
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.integration.camel.stellenmarkt;

import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;
import org.jboss.logging.Logger;

// Füllt den Stellenmarkt beim ersten Start mit Beispielstellen (nur wenn die Tabelle noch leer ist).
// Unternehmen und Stellen sind frei erfunden.
@ApplicationScoped
public class Beispielstellen {

    private static final Logger LOG = Logger.getLogger(Beispielstellen.class);

    @Inject
    StelleRepository stelleRepository;

    @Transactional
    void anlegen(@Observes StartupEvent event) {
        if (stelleRepository.count() > 0) {
            return;
        }
        List<Stelle> stellen = List.of(
                new Stelle("Backend-Entwickler/in Java", "Nordlicht Software GmbH", "Ingolstadt", "IT",
                        List.of("Java", "SQL", "Docker", "Git", "REST")),
                new Stelle("Full-Stack-Entwickler/in", "Webwerk AG", "München", "IT",
                        List.of("JavaScript", "TypeScript", "React", "SQL", "Git")),
                new Stelle("Data Scientist", "Datenfluss GmbH", "Nürnberg", "IT",
                        List.of("Python", "Machine Learning", "SQL", "Power BI")),
                new Stelle("Cloud Engineer", "Wolkenbau GmbH", "Remote", "IT",
                        List.of("AWS", "Docker", "Kubernetes", "CI/CD", "Git")),
                new Stelle("IT-Prozessberater/in", "Prozesswerk Consulting", "Ingolstadt", "IT",
                        List.of("BPMN", "Java", "SQL", "Projektmanagement", "Englisch")),
                new Stelle("Junior Softwareentwickler/in", "Starthilfe IT GmbH", "Regensburg", "IT",
                        List.of("Java", "Git", "SQL")),
                new Stelle("Online-Marketing-Manager/in", "Markenstark GmbH", "München", "Marketing",
                        List.of("SEO", "Google Analytics", "Content Marketing", "Englisch")),
                new Stelle("Social-Media-Redakteur/in", "Klickreich Media", "Berlin", "Marketing",
                        List.of("Social Media", "Content Marketing", "Deutsch", "Englisch")),
                new Stelle("Controller/in", "Zahlenwerk AG", "Ingolstadt", "Finanzen",
                        List.of("Excel", "Power BI", "SQL", "Controlling")),
                new Stelle("Finanzbuchhalter/in", "Bilanzpartner GmbH", "Augsburg", "Finanzen",
                        List.of("Buchhaltung", "DATEV", "Excel", "Deutsch")),
                new Stelle("Account Manager/in", "Vertriebswerk GmbH", "Stuttgart", "Vertrieb",
                        List.of("Vertrieb", "CRM", "Englisch", "Verhandlungsführung")),
                new Stelle("HR-Generalist/in", "Menschenwerk GmbH", "Ingolstadt", "Personal",
                        List.of("Personalmanagement", "Arbeitsrecht", "Excel", "Deutsch")),
                new Stelle("Recruiter/in", "Talentbrücke GmbH", "München", "Personal",
                        List.of("Recruiting", "Active Sourcing", "Englisch", "Projektmanagement")));
        stelleRepository.persist(stellen);
        LOG.infof("%d Beispielstellen angelegt", stellen.size());
    }
}
