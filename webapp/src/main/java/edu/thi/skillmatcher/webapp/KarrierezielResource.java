// Verantwortlich: Vanessa
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.webapp;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.eclipse.microprofile.rest.client.inject.RestClient;

// Backend für die Auswahl des Karriereziels: http://localhost:8085/resources/karriereziel/{kandidatId}
//
// Setzt die Empfangsaufgabe "Karriereziel empfangen" in 01 fort (Nachricht "Karriereziel", siehe
// servicevertrag.md). Bei BEWERBEN startet 01 danach die Aufrufaktivität 03 Stellen-Matching, die den
// Wunschbereich an den Stellenmarkt weitergibt.
@Path("/karriereziel")
@Produces(MediaType.APPLICATION_JSON)
public class KarrierezielResource {

    static final String BEWERBEN = "BEWERBEN";
    static final String WEITERENTWICKELN = "WEITERENTWICKELN";

    @RestClient
    ProzessEngineClient engine;

    @POST
    @Path("/{kandidatId}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Map<String, Object> karrierezielSenden(@PathParam("kandidatId") Long kandidatId, Karriereziel eingabe) {
        if (eingabe == null || !Set.of(BEWERBEN, WEITERENTWICKELN).contains(eingabe.karriereziel())) {
            throw new BadRequestException("karriereziel muss BEWERBEN oder WEITERENTWICKELN sein");
        }
        boolean bewerben = BEWERBEN.equals(eingabe.karriereziel());
        if (bewerben && (eingabe.wunschbereich() == null || eingabe.wunschbereich().isBlank())) {
            throw new BadRequestException("Zum Bewerben bitte einen Wunschbereich angeben");
        }

        Map<String, Object> variablen = new HashMap<>();
        variablen.put("karriereziel", Map.of("value", eingabe.karriereziel(), "type", "String"));
        // Der Wunschbereich gehört nur zum Bewerben (Gateway "Karriereziel?" in 01)
        if (bewerben) {
            variablen.put("wunschbereich", Map.of("value", eingabe.wunschbereich().trim(), "type", "String"));
        }
        nachrichtAnProzess(kandidatId, variablen);
        return Map.of("gesendet", "Karriereziel");
    }

    // Korrelation über den Business Key "kandidat-<id>", wie bei den übrigen Nachrichten der Web-App.
    // Wartet die Instanz (noch) nicht an "Karriereziel empfangen", lehnt die Engine ab. Das kommt vor, wenn der
    // Kandidat schneller wählt, als 02 das Skill-Profil berechnet und gespeichert hat. Wir melden das als 409,
    // die Oberfläche versucht es dann kurz darauf erneut.
    private void nachrichtAnProzess(Long kandidatId, Map<String, Object> processVariables) {
        Map<String, Object> nachricht = Map.of(
                "messageName", "Karriereziel",
                "businessKey", "kandidat-" + kandidatId,
                "processVariables", processVariables);
        try {
            engine.nachrichtSenden(nachricht);
        } catch (WebApplicationException e) {
            throw new WebApplicationException(Response.status(Response.Status.CONFLICT)
                    .entity(Map.of("fehler", "Der Prozess wartet gerade nicht auf das Karriereziel"))
                    .type(MediaType.APPLICATION_JSON)
                    .build());
        }
    }

    public record Karriereziel(String karriereziel, String wunschbereich) {
    }
}
