// Verantwortlich: Vanessa
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.integration.camel.stellenmarkt;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

// Basispfad der REST-Schnittstelle (nur Stellenmarkt): http://localhost:8090/resources/...
@ApplicationPath("/resources")
public class RestApplication extends Application {
}
