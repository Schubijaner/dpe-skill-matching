// Verantwortlich: TODO (Name eintragen)
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.integration.camel.cvanalyse;

import java.util.List;

// Strukturierte Antwort von OpenAI: langchain4j leitet daraus ein JSON-Schema ab,
// an das sich das Modell halten muss, und wandelt die Antwort wieder in dieses Objekt um.
public record SkillListe(List<String> skills) {
}
