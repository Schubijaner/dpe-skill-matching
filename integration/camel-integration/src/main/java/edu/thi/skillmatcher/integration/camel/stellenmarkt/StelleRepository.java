// Verantwortlich: Vanessa
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.integration.camel.stellenmarkt;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

// Zugriff auf die Tabelle der Stellen (Panache im Repository Style, Vorlesung 05a)
@ApplicationScoped
public class StelleRepository implements PanacheRepository<Stelle> {

    // Groß-/Kleinschreibung egal, damit "it" und "IT" dieselben Stellen liefern
    public List<Stelle> findByBereich(String bereich) {
        return list("lower(bereich) = lower(?1)", bereich);
    }
}
