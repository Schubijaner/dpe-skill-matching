package edu.thi.skillmatcher.webapp;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.Map;
import org.eclipse.microprofile.rest.client.inject.RestClient;

// Backend des Formulars (index.html): http://localhost:8085/resources/anfrage
@Path("/anfrage")
@Produces(MediaType.APPLICATION_JSON)
public class AnfrageResource {

    @RestClient
    KandidatenServiceClient kandidatenService;

    @RestClient
    ProzessEngineClient engine;

    // Formular abgeschickt: Kandidat anlegen und Karriereplanungsprozess per Nachricht starten
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Map<String, Object> skillProfilAnfordern(Kandidat formular) {
        Kandidat kandidat = kandidatenService.anlegen(formular);
        String businessKey = "kandidat-" + kandidat.id();

        // Gleicher Aufbau wie beim Prozessstart per REST-API (Postman) aus der Vorlesung
        Map<String, Object> startnachricht = Map.of(
                "messageName", "SkillProfilerstellungAngefordert",
                "businessKey", businessKey,
                "processVariables", Map.of(
                        "kandidatId", Map.of("value", kandidat.id(), "type", "Long")));
        engine.nachrichtSenden(startnachricht);

        return Map.of("kandidatId", kandidat.id(), "businessKey", businessKey);
    }

    // Nachrichten, die der Prozess für den Kandidaten abgelegt hat (z.B. "skillabfrage")
    @GET
    @Path("/{kandidatId}/nachrichten")
    public String nachrichten(@PathParam("kandidatId") Long kandidatId) {
        return kandidatenService.nachrichtenLaden(kandidatId);
    }
}
