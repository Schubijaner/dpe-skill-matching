package edu.thi.skillmatcher.integration.ki;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.MediaType;
import java.util.Map;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

// REST-Client für die REST-API von CIB seven (configKey "engine" in application.properties)
@RegisterRestClient(configKey = "engine")
public interface ProzessEngineClient {

    // Nachricht an die Engine senden: setzt die wartende Empfangsaufgabe fort
    @POST
    @Path("/message")
    @Consumes(MediaType.APPLICATION_JSON)
    void nachrichtSenden(Map<String, Object> nachricht);
}
