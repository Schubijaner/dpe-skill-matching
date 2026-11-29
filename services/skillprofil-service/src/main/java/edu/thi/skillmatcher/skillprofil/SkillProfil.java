// Verantwortlich: TODO (Name eintragen)
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.skillprofil;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// JPA-Entity: wird von Hibernate als Tabelle "SkillProfil" angelegt.
// PanacheEntity liefert die id; öffentliche Felder statt Getter/Setter (wie im Kandidaten-Service).
//
// Dezentrales Datenmanagement (Vorlesung 06): Der Kandidat ist hier nur über seine kandidatId bekannt.
// Name, E-Mail und CV gehören dem Kandidaten-Service.
@Entity
public class SkillProfil extends PanacheEntity {

    public Long kandidatId;
    public Integer berufserfahrungJahre;

    // Aus der Berufserfahrung abgeleitet: JUNIOR, PROFESSIONAL oder SENIOR
    public String erfahrungsstufe;

    // EAGER: Die Skills werden immer zusammen mit dem Profil geladen und als JSON ausgeliefert
    @ElementCollection(fetch = FetchType.EAGER)
    public List<Skill> skills = new ArrayList<>();

    public LocalDateTime erstelltAm;
}
