package edu.thi.skillmatcher.webapp;

// Sicht der Web-App auf einen Kandidaten (Formularfelder + vom Kandidaten-Service vergebene id)
public record Kandidat(Long id, String name, String email, Integer berufserfahrungJahre) {
}
