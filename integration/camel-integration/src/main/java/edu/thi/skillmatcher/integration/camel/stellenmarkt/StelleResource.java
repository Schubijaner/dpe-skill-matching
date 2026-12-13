// Verantwortlich: Vanessa
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
package edu.thi.skillmatcher.integration.camel.stellenmarkt;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import java.util.List;

// Nur zum Nachsehen (Browser/Postman), welche Stellen der Stellenmarkt kennt: http://localhost:8090/resources/stellen
// Der Prozess ruft diese Schnittstelle nicht auf. Er erreicht den Stellenmarkt nur über Queue und Camel.
@Path("/stellen")
@Produces(MediaType.APPLICATION_JSON)
public class StelleResource {

    @Inject
    StelleRepository stelleRepository;

    // Optional gefiltert: GET /stellen?bereich=IT
    @GET
    public List<Stelle> stellen(@QueryParam("bereich") String bereich) {
        return bereich == null ? stelleRepository.listAll() : stelleRepository.findByBereich(bereich);
    }
}
