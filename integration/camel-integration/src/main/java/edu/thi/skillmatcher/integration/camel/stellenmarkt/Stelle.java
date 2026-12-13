// Verantwortlich: Vanessa
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.integration.camel.stellenmarkt;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import java.util.ArrayList;
import java.util.List;

// Eine offene Stelle im Stellenmarkt mit ihrem Soll-Skill-Profil (Text-Annotation am Pool "Stellenmarkt-System"
// in 03: "DB welche Stellen mit entsprechenden Soll-Skill Profilen enthält").
// Die Skill-Namen sind so geschrieben, wie der Skill-Profil-Service sie normalisiert ("JavaScript", "SQL", ...),
// sonst würden gleiche Skills beim Vergleich nicht erkannt.
@Entity
public class Stelle extends PanacheEntity {

    public String titel;
    public String unternehmen;
    public String ort;

    // Fachbereich, z.B. "IT" oder "Marketing". Entspricht dem Wunschbereich des Kandidaten.
    public String bereich;

    @ElementCollection(fetch = FetchType.EAGER)
    public List<String> sollSkills = new ArrayList<>();

    public Stelle() {
    }

    public Stelle(String titel, String unternehmen, String ort, String bereich, List<String> sollSkills) {
        this.titel = titel;
        this.unternehmen = unternehmen;
        this.ort = ort;
        this.bereich = bereich;
        this.sollSkills = new ArrayList<>(sollSkills);
    }
}
