package edu.thi.skillmatcher.webapp;

// Sicht der Web-App auf einen Kandidaten (Formularfelder + vom Kandidaten-Service vergebene id)
// Feld beruf: KI-generiert (Claude, Anthropic)
public record Kandidat(Long id, String name, String email, String beruf, Integer berufserfahrungJahre) {
}
