package edu.thi.skillmatcher.webapp;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Map;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

// Backend des Formulars (index.html): http://localhost:8085/resources/anfrage
@Path("/anfrage")
@Produces(MediaType.APPLICATION_JSON)
public class AnfrageResource {

    @RestClient
    KandidatenServiceClient kandidatenService;

    @RestClient
    ProzessEngineClient engine;

    // Formular abgeschickt (multipart, weil optional eine Datei dabei ist):
    // 1. Kandidat anlegen, 2. CV hochladen (falls gewählt), 3. Karriereplanungsprozess per Nachricht starten.
    // Der CV wird vor dem Start gespeichert, damit "Kandidatendaten laden" ihn bereits sieht.
    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public Map<String, Object> skillProfilAnfordern(@RestForm String name,
                                                    @RestForm String email,
                                                    @RestForm Integer berufserfahrungJahre,
                                                    @RestForm FileUpload cv) throws IOException {
        Kandidat kandidat = kandidatenService.anlegen(new Kandidat(null, name, email, berufserfahrungJahre));

        boolean cvVorhanden = cv != null && cv.size() > 0;
        if (cvVorhanden) {
            kandidatenService.cvHochladen(kandidat.id(), Files.readAllBytes(cv.uploadedFile()));
        }

        String businessKey = "kandidat-" + kandidat.id();

        // Gleicher Aufbau wie beim Prozessstart per REST-API (Postman) aus der Vorlesung
        Map<String, Object> startnachricht = Map.of(
                "messageName", "SkillProfilerstellungAngefordert",
                "businessKey", businessKey,
                "processVariables", Map.of(
                        "kandidatId", Map.of("value", kandidat.id(), "type", "Long")));
        engine.nachrichtSenden(startnachricht);

        return Map.of("kandidatId", kandidat.id(), "businessKey", businessKey, "cvHochgeladen", cvVorhanden);
    }

    // Nachrichten, die der Prozess für den Kandidaten abgelegt hat (z.B. "skillabfrage")
    @GET
    @Path("/{kandidatId}/nachrichten")
    public String nachrichten(@PathParam("kandidatId") Long kandidatId) {
        return kandidatenService.nachrichtenLaden(kandidatId);
    }
}
