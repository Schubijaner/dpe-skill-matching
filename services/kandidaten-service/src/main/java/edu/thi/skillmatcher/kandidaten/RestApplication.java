package edu.thi.skillmatcher.kandidaten;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

// Setzt den Basispfad aller REST-Ressourcen: http://localhost:8081/resources/...
@ApplicationPath("/resources")
public class RestApplication extends Application {
}
