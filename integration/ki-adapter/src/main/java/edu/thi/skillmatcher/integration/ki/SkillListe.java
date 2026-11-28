package edu.thi.skillmatcher.integration.ki;

import java.util.List;

// Strukturierte Antwort von OpenAI: langchain4j leitet daraus ein JSON-Schema ab,
// an das sich das Modell halten muss, und wandelt die Antwort wieder in dieses Objekt um.
public record SkillListe(List<String> skills) {
}
