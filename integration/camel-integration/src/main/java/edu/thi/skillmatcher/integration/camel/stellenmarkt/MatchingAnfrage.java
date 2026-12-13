// Verantwortlich: Vanessa
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.integration.camel.stellenmarkt;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

// Eingang 2 des Stellenmarkts: die Tabelle "matching_anfrage". Camel schreibt hier per SQL-Insert alle Anfragen
// hinein, deren Wunschbereich nicht IT ist (Content-Based Router, Route "matching-anfrage").
//
// Tabellen- und Spaltennamen sind fest vorgegeben, weil Camel sie im SQL-Insert direkt verwendet. Sie sind damit
// die Schnittstelle zwischen Integrationsschicht und Stellenmarkt (siehe docs/servicevertrag.md).
@Entity
@Table(name = "matching_anfrage")
public class MatchingAnfrage extends PanacheEntityBase {

    public static final String STATUS_NEU = "NEU";
    public static final String STATUS_BEANTWORTET = "BEANTWORTET";

    // IDENTITY = AUTO_INCREMENT in MySQL. Anders als bei PanacheEntity (Hibernate-Sequenz) vergibt so die
    // Datenbank selbst die id, auch wenn Camel die Zeile ohne Hibernate per SQL einfügt.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(name = "process_instance_id")
    public String processInstanceId;

    @Column(name = "kandidat_id")
    public Long kandidatId;

    @Column(name = "skill_profil_id")
    public Long skillProfilId;

    @Column(name = "wunschbereich")
    public String wunschbereich;

    // Skills des Kandidaten als JSON-Array, z.B. ["Excel","Englisch"]
    @Column(name = "skills", length = 4000)
    public String skills;

    // NEU (von Camel eingefügt) → BEANTWORTET (Antwort in die Queue gelegt)
    @Column(name = "status")
    public String status;

    @Column(name = "eingegangen_am")
    public LocalDateTime eingegangenAm;
}
