package edu.thi.skillmatcher.integration.ki;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

// Basispfad des KI-Adapters: http://localhost:8090/resources/...
@ApplicationPath("/resources")
public class RestApplication extends Application {
}
