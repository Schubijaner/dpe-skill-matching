package edu.thi.skillmatcher.webapp;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.io.IOException;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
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

    @Inject
    ObjectMapper objectMapper;

    // Formular abgeschickt (multipart, weil optional eine Datei dabei ist):
    // 1. Kandidat anlegen, 2. CV hochladen (falls gewählt), 3. Karriereplanungsprozess per Nachricht starten.
    // Der CV wird vor dem Start gespeichert, damit "Kandidatendaten laden" ihn bereits sieht.
    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public Map<String, Object> skillProfilAnfordern(@RestForm String name,
                                                    @RestForm String email,
                                                    // Beginn KI-generiert (Claude, Anthropic)
                                                    @RestForm String beruf,
                                                    // Ende KI-generiert
                                                    @RestForm Integer berufserfahrungJahre,
                                                    @RestForm FileUpload cv) throws IOException {
        // Beginn KI-generiert (Claude, Anthropic): beruf ergänzt
        if (beruf == null || beruf.isBlank()) {
            throw new BadRequestException("Bitte einen Beruf angeben");
        }
        Kandidat kandidat = kandidatenService.anlegen(
                new Kandidat(null, name, email, beruf.trim(), berufserfahrungJahre));
        // Ende KI-generiert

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

    // Antwort auf die Nachricht "skillabfrage": Der Kandidat gibt seine Skills selbst ein.
    // Setzt die Empfangsaufgabe "Skills empfangen" in 02 fort (Nachricht "Skills", siehe servicevertrag.md).
    // Die Skills gehen wie bei der CV-Analyse als JSON-String in die Prozessvariable "skills".
    @POST
    @Path("/{kandidatId}/skills")
    @Consumes(MediaType.APPLICATION_JSON)
    public Map<String, Object> skillsSenden(@PathParam("kandidatId") Long kandidatId, SkillEingabe eingabe) {
        if (eingabe == null || eingabe.skills() == null || eingabe.skills().stream().allMatch(s -> s == null || s.isBlank())) {
            throw new BadRequestException("Bitte mindestens einen Skill angeben");
        }
        nachrichtAnProzess(kandidatId, "Skills",
                Map.of("skills", Map.of("value", alsJson(eingabe.skills()), "type", "String")));
        return Map.of("gesendet", "Skills");
    }

    // Antwort auf die Nachricht "skillprofil": Der Kandidat bestätigt die Skills oder lehnt sie ab.
    // Setzt die Empfangsaufgabe in 02 fort (Nachricht "Profilbestaetigung").
    // Bei Ablehnung fragt der Prozess die Skills anschließend beim Kandidaten ab.
    @POST
    @Path("/{kandidatId}/profilbestaetigung")
    @Consumes(MediaType.APPLICATION_JSON)
    public Map<String, Object> profilBestaetigen(@PathParam("kandidatId") Long kandidatId, Profilbestaetigung eingabe) {
        if (eingabe == null || eingabe.profilBestaetigt() == null) {
            throw new BadRequestException("profilBestaetigt fehlt");
        }
        // Beginn KI-generiert (Claude, Anthropic): Selbsteinschätzung der Skills (1–10) mitsenden.
        // Die Web-App reicht die Bewertungen nur als JSON-String an den Prozess weiter (Prozessvariable
        // "skillBewertungen"). Geprüft werden sie im Skill-Profil-Service (Geschäftslogik, Vorlesung 07).
        Map<String, Object> variablen = new HashMap<>();
        variablen.put("profilBestaetigt", Map.of("value", eingabe.profilBestaetigt(), "type", "Boolean"));
        if (eingabe.profilBestaetigt()) {
            if (eingabe.skillBewertungen() == null) {
                throw new BadRequestException("skillBewertungen fehlt");
            }
            variablen.put("skillBewertungen", Map.of("value", alsJson(eingabe.skillBewertungen()), "type", "String"));
        }
        nachrichtAnProzess(kandidatId, "Profilbestaetigung", variablen);
        // Ende KI-generiert
        return Map.of("gesendet", "Profilbestaetigung");
    }

    // Nachricht an die wartende Prozessinstanz des Kandidaten, korreliert über den Business Key "kandidat-<id>".
    // Wartet gerade keine Instanz auf diese Nachricht (z.B. doppelt abgeschickt), lehnt die Engine sie ab
    // (MismatchingMessageCorrelationException). Das melden wir als 409 an die Oberfläche zurück.
    private void nachrichtAnProzess(Long kandidatId, String messageName, Map<String, Object> processVariables) {
        Map<String, Object> nachricht = Map.of(
                "messageName", messageName,
                "businessKey", "kandidat-" + kandidatId,
                "processVariables", processVariables);
        try {
            engine.nachrichtSenden(nachricht);
        } catch (WebApplicationException e) {
            throw new WebApplicationException(Response.status(Response.Status.CONFLICT)
                    .entity(Map.of("fehler", "Der Prozess wartet gerade nicht auf die Nachricht " + messageName))
                    .type(MediaType.APPLICATION_JSON)
                    .build());
        }
    }

    // KI-generiert (Claude, Anthropic): Parameter von List<String> auf Object verallgemeinert,
    // damit auch skillBewertungen serialisiert werden können
    private String alsJson(Object wert) {
        try {
            return objectMapper.writeValueAsString(wert);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }

    public record SkillEingabe(List<String> skills) {
    }

    // Beginn KI-generiert (Claude, Anthropic): skillBewertungen [{name, level}], nur bei Bestätigung nötig
    public record Profilbestaetigung(Boolean profilBestaetigt, List<Map<String, Object>> skillBewertungen) {
    }
    // Ende KI-generiert
}
