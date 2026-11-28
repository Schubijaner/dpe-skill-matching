package edu.thi.skillmatcher.webapp;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

// Basispfad des Web-App-Backends: http://localhost:8085/resources/...
@ApplicationPath("/resources")
public class RestApplication extends Application {
}
