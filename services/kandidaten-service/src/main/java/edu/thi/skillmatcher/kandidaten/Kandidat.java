package edu.thi.skillmatcher.kandidaten;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;

// JPA-Entity: wird von Hibernate als Tabelle "Kandidat" angelegt.
// PanacheEntity liefert die id; öffentliche Felder statt Getter/Setter.
@Entity
public class Kandidat extends PanacheEntity {

    public String name;
    public String email;
    // Beginn KI-generiert (Claude, Anthropic)
    // Aktueller Beruf, z.B. "Softwareentwickler". Suchbegriff für die Jobsuche der Bundesagentur für Arbeit (03).
    public String beruf;
    // Ende KI-generiert
    public Integer berufserfahrungJahre;

    // Adresse, unter der der CV abgerufen werden kann (null = kein CV hochgeladen)
    public String cvDokumentUrl;

    // Der CV selbst (PDF). @JsonIgnore: wird nie als JSON ausgeliefert, nur über GET /kandidaten/{id}/cv
    @JsonIgnore
    @Column(columnDefinition = "LONGBLOB")
    public byte[] cv;
}
