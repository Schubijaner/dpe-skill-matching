package edu.thi.skillmatcher.webapp;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

// REST-Client für den Kandidaten-Service. Quarkus erzeugt die Implementierung,
// die Basis-URL steht in application.properties (configKey "kandidaten-service").
@RegisterRestClient(configKey = "kandidaten-service")
@Path("/kandidaten")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface KandidatenServiceClient {

    @POST
    Kandidat anlegen(Kandidat kandidat);

    @POST
    @Path("/{id}/cv")
    @Consumes("application/pdf")
    void cvHochladen(@PathParam("id") Long id, byte[] pdf);

    @GET
    @Path("/{id}/nachrichten")
    String nachrichtenLaden(@PathParam("id") Long id);
}
