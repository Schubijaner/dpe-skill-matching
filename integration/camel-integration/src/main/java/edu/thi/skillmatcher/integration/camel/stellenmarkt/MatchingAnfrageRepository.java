// Verantwortlich: Vanessa
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.integration.camel.stellenmarkt;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

// Zugriff auf die Anfrage-Tabelle "matching_anfrage"
@ApplicationScoped
public class MatchingAnfrageRepository implements PanacheRepository<MatchingAnfrage> {

    // Noch nicht beantwortete Anfragen, älteste zuerst
    public List<MatchingAnfrage> findNeue() {
        return list("status = ?1 order by id", MatchingAnfrage.STATUS_NEU);
    }
}
