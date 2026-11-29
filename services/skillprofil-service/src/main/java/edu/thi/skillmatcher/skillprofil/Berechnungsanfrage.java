// Verantwortlich: TODO (Name eintragen)
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.skillprofil;

import java.util.List;

// Eingang von POST /skillprofile/berechnung (Service-Aufgabe "Skill-Profil berechnen" in 02)
public record Berechnungsanfrage(Integer berufserfahrungJahre, List<String> skills) {
}
