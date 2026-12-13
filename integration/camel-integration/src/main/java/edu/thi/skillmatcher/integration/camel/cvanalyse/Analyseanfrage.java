// Verantwortlich: TODO (Name eintragen)
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.integration.camel.cvanalyse;

// Inhalt der Queue-Nachricht aus der Sende-Aufgabe "Analyseanfrage senden" (02 Skill-Profilerstellung)
public record Analyseanfrage(String processInstanceId, String cvDokumentUrl) {
}
