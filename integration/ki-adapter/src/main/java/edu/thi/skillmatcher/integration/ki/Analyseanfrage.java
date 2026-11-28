package edu.thi.skillmatcher.integration.ki;

// Anfrage aus dem Prozess ("Analyseanfrage senden" in 02 Skill-Profilerstellung)
public record Analyseanfrage(String processInstanceId, String cvDokumentUrl) {
}
